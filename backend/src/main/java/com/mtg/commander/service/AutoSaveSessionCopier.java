package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedCaseInsensitiveMap;

import java.sql.Clob;
import java.sql.PreparedStatement;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Copies every database row of a game session into its auto-save slot.
 * Unlike the manual save flows it validates nothing and locks nothing in the source,
 * so pending dialogs, decisions, actions and leases never block it.
 */
@Component
public class AutoSaveSessionCopier {
    private static final String SUFFIX = "-auto";
    static final String SLOT_PREFIX = "auto-";
    private static final String PLAY_PREFIX = "play-";
    private static final String RESUMED = " (resumed)";
    private static final String PLAYERS = "SELECT id FROM player_game_states WHERE game_session_id = ?";
    private static final String CARDS = "SELECT id FROM game_card_instances WHERE owner_state_id IN (" + PLAYERS + ")";
    private static final List<String> ZONES = List.of("player_deck", "player_hand", "player_graveyard",
            "player_battlefield", "player_exile", "player_lands", "player_command_zone");
    private static final Set<String> CARD_ID_KEYS = Set.of("cardInstanceId", "sourceCardInstanceId", "cardIds",
            "targetPermanentId", "library", "primary", "fallback", "libraryIds", "handIds", "keepOnTop",
            "toGraveyard", "newHandIds", "newLibraryIds", "keep", "other");

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public AutoSaveSessionCopier(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public record Copy(long sourceId, String sourceSlot, long sourceVersion, long sourceRevision,
            long targetId, String targetSlot, long targetVersion, Map<Long, Long> cardIds) {}

    /**
     * Writes the game into its auto-save slot. A working copy restored from an auto save writes back into that slot.
     * Must run inside one transaction so the old auto save survives any failure.
     */
    public Copy copy(long sourceId) {
        Map<String, Object> source = session(sourceId);
        String sourceSlot = (String) source.get("slot_key");
        boolean resumed = sourceSlot.startsWith(PLAY_PREFIX);
        String targetSlot = SLOT_PREFIX + (resumed ? sourceSlot.substring(PLAY_PREFIX.length()) : sourceId);
        lock(targetSlot);
        String title = null;
        if (resumed) {
            title = rows("SELECT session_title FROM game_sessions WHERE slot_key = ?", targetSlot).stream()
                    .map(row -> (String) row.get("session_title")).findFirst().orElse(null);
        }
        if (title == null) {
            title = title((String) source.get("session_title"), sourceSlot);
        }
        // Loading the auto save extends pending leases by the time passed since this moment.
        return write(source, targetSlot, title, Timestamp.from(Instant.now()));
    }

    /**
     * Restores an auto save into a playable working copy, so that the auto-save slot is never the running game.
     * Returns the slot to load: the working copy, or the requested slot if it is not an auto save.
     */
    @Transactional
    public String restore(String slot) {
        if (!slot.startsWith(SLOT_PREFIX) || !lock(slot)) {
            return slot;
        }
        Map<String, Object> source = rows("SELECT * FROM game_sessions WHERE slot_key = ?", slot).get(0);
        String playSlot = PLAY_PREFIX + slot.substring(SLOT_PREFIX.length());
        String title = base((String) source.get("session_title"), slot);
        if (!rows("SELECT id FROM game_sessions WHERE session_title = ? AND slot_key <> ?", title, playSlot)
                .isEmpty()) {
            title = title.substring(0, Math.min(title.length(), 255 - RESUMED.length())) + RESUMED;
        }
        write(source, playSlot, title, source.get("inactive_since"));
        return playSlot;
    }

    /** Removes a session together with every row that belongs to it. */
    public void delete(long sessionId) {
        clear(sessionId);
        jdbc.update("DELETE FROM game_sessions WHERE id = ?", sessionId);
    }

    /**
     * Serialises auto saves and restores of one slot. The dummy update also makes a repeatable-read
     * auto save give up if a restore used the slot after the auto save started.
     */
    private boolean lock(String slot) {
        return jdbc.update("UPDATE game_sessions SET updated_at = updated_at WHERE slot_key = ?", slot) > 0;
    }

    private Map<String, Object> session(long id) {
        return rows("SELECT * FROM game_sessions WHERE id = ?", id).get(0);
    }

    private Copy write(Map<String, Object> source, String targetSlot, String title, Object inactiveSince) {
        long sourceId = number(source.get("id"));
        String sourceSlot = (String) source.get("slot_key");
        long sourceVersion = number(source.get("version"));
        long sourceRevision = number(source.get("interaction_revision"));
        List<Map<String, Object>> existing = rows("SELECT id, version FROM game_sessions WHERE slot_key = ?",
                targetSlot);
        long targetVersion = existing.isEmpty() ? 0 : number(existing.get(0).get("version")) + 1;
        Long currentPlayer = id(source.get("current_player_state_id"));

        Map<String, Object> session = new LinkedCaseInsensitiveMap<>();
        session.putAll(source);
        session.remove("id");
        session.put("slot_key", targetSlot);
        session.put("session_title", title);
        session.put("active_game", false);
        session.put("default_template", false);
        session.put("version", targetVersion);
        session.put("current_player_state_id", null);
        Timestamp now = Timestamp.from(Instant.now());
        session.put("inactive_since", inactiveSince);
        session.put("updated_at", now);
        long targetId;
        if (existing.isEmpty()) {
            session.put("created_at", now);
            targetId = insert("game_sessions", session);
        } else {
            targetId = number(existing.get(0).get("id"));
            clear(targetId);
            session.remove("created_at");
            update("game_sessions", session, targetId);
        }

        Map<Long, Long> players = copyWithIds("player_game_states",
                "SELECT * FROM player_game_states WHERE game_session_id = ?", sourceId, row -> {
                    row.put("game_session_id", targetId);
                    row.put("commander_instance_id", null);
                });
        Map<Long, Long> cards = copyWithIds("game_card_instances",
                "SELECT * FROM game_card_instances WHERE owner_state_id IN (" + PLAYERS + ")", sourceId,
                row -> remap(row, "owner_state_id", players));
        copyCardState(sourceId, players, cards);
        for (Map<String, Object> player : rows(
                "SELECT id, commander_instance_id FROM player_game_states WHERE game_session_id = ?", sourceId)) {
            jdbc.update("UPDATE player_game_states SET commander_instance_id = ? WHERE id = ?",
                    cards.get(id(player.get("commander_instance_id"))), players.get(id(player.get("id"))));
        }
        jdbc.update("UPDATE game_sessions SET current_player_state_id = ? WHERE id = ?",
                players.get(currentPlayer), targetId);

        copyCommunication(sourceId, sourceVersion, targetId, targetSlot, targetVersion, cards);
        return new Copy(sourceId, sourceSlot, sourceVersion, sourceRevision, targetId, targetSlot,
                targetVersion, cards);
    }

    private void copyCardState(long sourceId, Map<Long, Long> players, Map<Long, Long> cards) {
        copyAll("game_card_counters", "SELECT * FROM game_card_counters WHERE card_instance_id IN (" + CARDS + ")",
                sourceId, row -> remap(row, "card_instance_id", cards));
        copyAll("game_card_instance_colours",
                "SELECT * FROM game_card_instance_colours WHERE card_instance_id IN (" + CARDS + ")",
                sourceId, row -> remap(row, "card_instance_id", cards));
        copyAll("game_card_attachments",
                "SELECT * FROM game_card_attachments WHERE attached_to_id IN (" + CARDS + ")", sourceId, row -> {
                    remap(row, "attached_to_id", cards);
                    remap(row, "attached_card_id", cards);
                });
        for (String zone : ZONES) {
            copyAll(zone, "SELECT * FROM " + zone + " WHERE player_state_id IN (" + PLAYERS + ")", sourceId, row -> {
                remap(row, "player_state_id", players);
                remap(row, "card_instance_id", cards);
            });
        }
        for (String table : List.of("player_commander_damage", "player_floating_mana")) {
            copyAll(table, "SELECT * FROM " + table + " WHERE player_state_id IN (" + PLAYERS + ")", sourceId,
                    row -> remap(row, "player_state_id", players));
        }
    }

    private void copyCommunication(long sourceId, long sourceVersion, long targetId, String targetSlot,
            long targetVersion, Map<Long, Long> cards) {
        Consumer<Map<String, Object>> retarget = row -> row.put("game_session_id", targetId);
        Map<Long, Long> requests = copyWithIds("access_requests", bySession("access_requests"), sourceId, retarget);
        Map<Long, Long> leases = copyWithIds("access_leases", bySession("access_leases"), sourceId,
                retarget.andThen(row -> {
                    remap(row, "request_id", requests);
                    row.put("library_preview", remapStored(row.get("library_preview"), cards));
                    row.put("search_eligibility", remapStored(row.get("search_eligibility"), cards));
                }));

        Map<Long, Long> messages = copyWithIds("game_messages", bySession("game_messages"), sourceId,
                retarget.andThen(row -> {
                    row.put("parent_id", null);
                    if ("PENDING".equals(row.get("ai_response_status"))) {
                        // No model call is running for the copy, so it must not wait for one.
                        row.put("ai_response_status", "FAILED");
                        row.put("ai_response_error", "The AI reply was still pending when this game was saved.");
                    }
                }));
        for (Map<String, Object> message : rows(
                "SELECT id, parent_id FROM game_messages WHERE game_session_id = ? AND parent_id IS NOT NULL",
                sourceId)) {
            jdbc.update("UPDATE game_messages SET parent_id = ? WHERE id = ?",
                    messages.get(id(message.get("parent_id"))), messages.get(id(message.get("id"))));
        }

        Map<Long, Long> queue = copyWithIds("ai_admin_queue_items", bySession("ai_admin_queue_items"), sourceId,
                retarget.andThen(row -> remap(row, "access_request_id", requests)));
        copyAll("ai_admin_queue_replies", "SELECT * FROM ai_admin_queue_replies WHERE queue_item_id IN "
                + "(SELECT id FROM ai_admin_queue_items WHERE game_session_id = ?)", sourceId,
                row -> remap(row, "queue_item_id", queue));

        copyWithIds("decision_queue", bySession("decision_queue"), sourceId, retarget.andThen(row -> {
            remap(row, "message_queue_item_id", queue);
            row.put("action_payload", remapPayload((String) row.get("action_payload"), cards, leases,
                    sourceVersion, targetSlot, targetVersion));
        }));

        Map<Long, Long> actions = copyWithIds("actions", bySession("actions"), sourceId, retarget.andThen(row -> {
            for (String column : List.of("preview_ids", "stack_ids", "top_ids", "bottom_ids", "graveyard_ids",
                    "search_primary_ids", "search_fallback_ids")) {
                row.put(column, remapCsv((String) row.get(column), cards));
            }
            row.put("counter_target_ids", remapTargets((String) row.get("counter_target_ids"), cards));
            if (row.get("combat_data") != null) {
                row.put("combat_data", CombatData.remap((String) row.get("combat_data"), cards));
            }
            remap(row, "commander_id", cards);
            remap(row, "lease_id", leases);
            remap(row, "search_request_id", requests);
            remap(row, "life_request_id", requests);
            remap(row, "counter_request_id", requests);
            remap(row, "message_id", queue);
            remap(row, "game_message_id", messages);
            remap(row, "response_message_id", messages);
        }));
        retargetCounterPrompts(sourceId, actions, leases, messages, cards);

        copyAll("access_audit_events", bySession("access_audit_events"), sourceId, retarget.andThen(row -> {
            remap(row, "request_id", requests);
            remap(row, "lease_id", leases);
        }));
        copyAll("ai_revealed_observations", bySession("ai_revealed_observations"), sourceId,
                retarget.andThen(row -> remap(row, "card_instance_id", cards)));
        copyAll("ai_visibility_grants", "SELECT * FROM ai_visibility_grants WHERE game_session_id = ? "
                + "AND source_permanent_instance_id IN (SELECT g.id FROM game_card_instances g "
                + "JOIN player_game_states p ON g.owner_state_id = p.id "
                + "WHERE p.game_session_id = ai_visibility_grants.game_session_id)", sourceId,
                retarget.andThen(row -> remap(row, "source_permanent_instance_id", cards)));
        for (String table : List.of("decision_history", "ai_private_notes", "ai_conversation_summaries",
                "public_game_events")) {
            copyAll(table, bySession(table), sourceId, retarget);
        }
    }

    private void retargetCounterPrompts(long sourceId, Map<Long, Long> actions, Map<Long, Long> leases,
            Map<Long, Long> messages, Map<Long, Long> cards) {
        for (Map<String, Object> action : rows("SELECT id, lease_id, counter_target_ids, response_message_id "
                + "FROM actions WHERE game_session_id = ? AND action_type = 'COUNTERS' "
                + "AND action_state IN ('LEASED', 'TRY_AGAIN') AND response_message_id IS NOT NULL", sourceId)) {
            long actionId = number(action.get("id"));
            Long leaseId = id(action.get("lease_id"));
            String targets = (String) action.get("counter_target_ids");
            long messageId = messages.get(number(action.get("response_message_id")));
            String text = (String) rows("SELECT message_text FROM game_messages WHERE id = ?", messageId)
                    .get(0).get("message_text");
            jdbc.update("UPDATE game_messages SET message_text = ? WHERE id = ?",
                    CounterActionService.retargetPrompt(text, actionId, actions.get(actionId), leaseId,
                            leases.get(leaseId), targets, remapTargets(targets, cards)), messageId);
        }
    }

    /** A card missing from the copy keeps its old id, so the counter action cannot silently shrink. */
    private static String remapTargets(String encoded, Map<Long, Long> cards) {
        if (encoded == null || encoded.isBlank()) {
            return encoded;
        }
        return Arrays.stream(encoded.split(",")).map(Long::valueOf)
                .map(cardId -> String.valueOf(cards.getOrDefault(cardId, cardId)))
                .collect(Collectors.joining(","));
    }

    private void clear(long sessionId) {
        deleteForSession("actions", sessionId);
        jdbc.update("DELETE FROM ai_admin_queue_replies WHERE queue_item_id IN "
                + "(SELECT id FROM ai_admin_queue_items WHERE game_session_id = ?)", sessionId);
        for (String table : List.of("ai_admin_queue_items", "decision_queue", "decision_history",
                "access_audit_events", "access_leases", "access_requests")) {
            deleteForSession(table, sessionId);
        }
        jdbc.update("UPDATE game_messages SET parent_id = NULL WHERE game_session_id = ?", sessionId);
        for (String table : List.of("game_messages", "ai_private_notes", "ai_revealed_observations",
                "ai_visibility_grants", "ai_conversation_summaries", "public_game_events")) {
            deleteForSession(table, sessionId);
        }
        jdbc.update("UPDATE game_sessions SET current_player_state_id = NULL WHERE id = ?", sessionId);
        jdbc.update("UPDATE player_game_states SET commander_instance_id = NULL WHERE game_session_id = ?",
                sessionId);
        jdbc.update("DELETE FROM game_card_attachments WHERE attached_to_id IN (" + CARDS + ")", sessionId);
        jdbc.update("DELETE FROM game_card_counters WHERE card_instance_id IN (" + CARDS + ")", sessionId);
        jdbc.update("DELETE FROM game_card_instance_colours WHERE card_instance_id IN (" + CARDS + ")", sessionId);
        for (String table : ZONES) {
            jdbc.update("DELETE FROM " + table + " WHERE player_state_id IN (" + PLAYERS + ")", sessionId);
        }
        jdbc.update("DELETE FROM game_card_instances WHERE owner_state_id IN (" + PLAYERS + ")", sessionId);
        jdbc.update("DELETE FROM player_commander_damage WHERE player_state_id IN (" + PLAYERS + ")", sessionId);
        jdbc.update("DELETE FROM player_floating_mana WHERE player_state_id IN (" + PLAYERS + ")", sessionId);
        deleteForSession("player_game_states", sessionId);
    }

    private void deleteForSession(String table, long sessionId) {
        jdbc.update("DELETE FROM " + table + " WHERE game_session_id = ?", sessionId);
    }

    private static String bySession(String table) {
        return "SELECT * FROM " + table + " WHERE game_session_id = ?"
                + (table.equals("ai_private_notes") || table.equals("ai_conversation_summaries") ? "" : " ORDER BY id");
    }

    private static String title(String sourceTitle, String sourceSlot) {
        String base = base(sourceTitle, sourceSlot);
        return base.substring(0, Math.min(base.length(), 255 - SUFFIX.length())) + SUFFIX;
    }

    private static String base(String sourceTitle, String sourceSlot) {
        String base = sourceTitle == null || sourceTitle.isBlank() ? sourceSlot : sourceTitle.trim();
        while (base.endsWith(SUFFIX) || base.endsWith(RESUMED)) {
            base = base.substring(0, base.length() - (base.endsWith(SUFFIX) ? SUFFIX : RESUMED).length());
        }
        return base;
    }

    private Map<Long, Long> copyWithIds(String table, String query, long sourceId,
            Consumer<Map<String, Object>> change) {
        Map<Long, Long> ids = new HashMap<>();
        for (Map<String, Object> row : rows(query, sourceId)) {
            long oldId = number(row.remove("id"));
            change.accept(row);
            ids.put(oldId, insert(table, row));
        }
        return ids;
    }

    private void copyAll(String table, String query, long sourceId, Consumer<Map<String, Object>> change) {
        List<Map<String, Object>> rows = rows(query, sourceId);
        if (rows.isEmpty()) {
            return;
        }
        rows.forEach(row -> {
            row.remove("id");
            change.accept(row);
        });
        // Remapping an id moves its column within a row, so every row is read in the same column order.
        List<String> columns = List.copyOf(rows.get(0).keySet());
        List<Object[]> values = rows.stream().map(row -> columns.stream().map(row::get).toArray()).toList();
        jdbc.batchUpdate(insertSql(table, rows.get(0)), values);
    }

    private List<Map<String, Object>> rows(String query, Object... arguments) {
        return jdbc.query(query, (result, index) -> {
            ResultSetMetaData metadata = result.getMetaData();
            Map<String, Object> row = new LinkedCaseInsensitiveMap<>();
            for (int column = 1; column <= metadata.getColumnCount(); column++) {
                Object value = result.getObject(column);
                row.put(metadata.getColumnLabel(column), value instanceof Clob clob ? text(clob) : value);
            }
            return row;
        }, arguments);
    }

    private static String text(Clob clob) throws SQLException {
        return clob.getSubString(1, Math.toIntExact(clob.length()));
    }

    private static String insertSql(String table, Map<String, Object> row) {
        return "INSERT INTO " + table + " (" + String.join(", ", row.keySet()) + ") VALUES ("
                + String.join(", ", Collections.nCopies(row.size(), "?")) + ")";
    }

    private long insert(String table, Map<String, Object> row) {
        String sql = insertSql(table, row);
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[] {"id"});
            int index = 1;
            for (Object value : row.values()) {
                statement.setObject(index++, value);
            }
            return statement;
        }, keys);
        return Objects.requireNonNull(keys.getKey(), "No id was generated for " + table).longValue();
    }

    private void update(String table, Map<String, Object> row, long id) {
        String assignments = row.keySet().stream().map(column -> column + " = ?").collect(Collectors.joining(", "));
        List<Object> values = new ArrayList<>(row.values());
        values.add(id);
        jdbc.update("UPDATE " + table + " SET " + assignments + " WHERE id = ?", values.toArray());
    }

    private static long number(Object value) {
        return ((Number) value).longValue();
    }

    private static Long id(Object value) {
        return value == null ? null : number(value);
    }

    private static void remap(Map<String, Object> row, String column, Map<Long, Long> ids) {
        Long oldId = id(row.get(column));
        if (oldId != null) {
            row.put(column, ids.get(oldId));
        }
    }

    private static String remapCsv(String encoded, Map<Long, Long> ids) {
        if (encoded == null || encoded.isBlank()) {
            return encoded;
        }
        return Arrays.stream(encoded.split(",")).map(value -> ids.get(Long.valueOf(value.trim())))
                .filter(Objects::nonNull).map(String::valueOf).collect(Collectors.joining(","));
    }

    /** Lease previews are stored either as JSON or as a comma separated list of card ids. */
    private String remapStored(Object stored, Map<Long, Long> cards) {
        if (!(stored instanceof String value) || value.isBlank()) {
            return (String) stored;
        }
        if (value.matches("[0-9, ]+")) {
            return remapCsv(value, cards);
        }
        JsonNode tree = readTree(value);
        remapCardIds(tree, cards);
        return tree.toString();
    }

    private String remapPayload(String payload, Map<Long, Long> cards, Map<Long, Long> leases,
            long sourceVersion, String targetSlot, long targetVersion) {
        if (payload == null) {
            return null;
        }
        JsonNode tree = readTree(payload);
        remapCardIds(tree, cards);
        if (tree instanceof ObjectNode object) {
            if (object.path("leaseId").canConvertToLong()) {
                long leaseId = object.path("leaseId").longValue();
                object.put("leaseId", leases.getOrDefault(leaseId, -1L));
            }
            if (object.get("request") instanceof ObjectNode request && request.has("slotKey")) {
                request.put("slotKey", targetSlot);
                // A request that was already stale must stay stale in the copy.
                request.put("gameVersion",
                        request.path("gameVersion").longValue() == sourceVersion ? targetVersion : -1L);
            }
        }
        return tree.toString();
    }

    private JsonNode readTree(String json) {
        try {
            return mapper.readTree(json);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read stored JSON while auto saving.", exception);
        }
    }

    private static void remapCardIds(JsonNode node, Map<Long, Long> cards) {
        if (node instanceof ObjectNode object) {
            object.properties().forEach(entry -> {
                JsonNode value = entry.getValue();
                if (!CARD_ID_KEYS.contains(entry.getKey())) {
                    remapCardIds(value, cards);
                } else if (value instanceof ArrayNode array) {
                    for (int index = 0; index < array.size(); index++) {
                        if (array.get(index).isIntegralNumber()) {
                            array.set(index, object.numberNode(cards.getOrDefault(array.get(index).longValue(), -1L)));
                        }
                    }
                } else if (value.isIntegralNumber()) {
                    entry.setValue(object.numberNode(cards.getOrDefault(value.longValue(), -1L)));
                } else if (value.isTextual() && value.asText().matches("\\d+")) {
                    entry.setValue(object.textNode(
                            String.valueOf(cards.getOrDefault(Long.parseLong(value.asText()), -1L))));
                }
            });
        } else if (node instanceof ArrayNode array) {
            array.forEach(child -> remapCardIds(child, cards));
        }
    }
}
