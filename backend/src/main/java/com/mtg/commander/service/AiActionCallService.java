package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.BattlefieldFeatureDtos.CreateTokenRequest;
import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import com.mtg.commander.dto.OrchestratorDtos.ProposeAttackRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposePhaseAdvanceRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposeTokenRequest;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.PlayerGameState;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class AiActionCallService {
    private final ObjectMapper mapper;
    private final ActionProposalService proposals;
    private final AccessRecordService accessRecords;
    private final AiLeaseService leases;
    private final AiMulliganService mulligans;
    private final ScryActionService scries;
    private final DiscardDecisionService discards;
    private final ActiveGameService activeGames;
    private final CommanderReturnService commanders;
    private final LifeActionService life;
    private final CounterActionService counters;

    public AiActionCallService(ObjectMapper mapper, ActionProposalService proposals, AccessRecordService accessRecords,
                               AiLeaseService leases, AiMulliganService mulligans, ScryActionService scries,
                               DiscardDecisionService discards, ActiveGameService activeGames,
                               CommanderReturnService commanders, LifeActionService life, CounterActionService counters) {
        this.mapper = mapper;
        this.proposals = proposals;
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.mulligans = mulligans;
        this.scries = scries;
        this.discards = discards;
        this.activeGames = activeGames;
        this.commanders = commanders;
        this.life = life;
        this.counters = counters;
    }

    public record ProcessedResponse(String text, boolean structured) {}

    static String instructions(GameSession game, int seat) {
        PlayerGameState player = game.getPlayerById(seat);
        if (player == null) {
            throw new IllegalStateException("Player seat is not in the active game.");
        }
        return "\n=== ACTION RESPONSE FORMAT ===\n"
                + "Return one JSON object only: {\"message\":\"your explanation\",\"actions\":["
                + "{\"type\":\"ACTION_TYPE\",\"data\":{...}}]}. Use an empty actions array to pass. "
                + "Actions are reviewed separately; do not assume proposals execute. Up to 10 proposals per response.\n"
                + "CAST_SPELL data: {\"cardName\":\"name\",\"targetPermanentId\":null,\"reasoning\":\"why\"}\n"
                + "For a commander cast, also include \"cardInstanceId\":123 and \"sourceZone\":\"COMMAND_ZONE\". "
                + "Use the exact playable candidate instance; the commander must actually be in your Command Zone. "
                + "Commander tax is included in its cost and does not increase when casting.\n"
                + "ATTACK data: {\"attackerCardIds\":[123],\"targetPlayerSeat\":2,\"reasoning\":\"why\"}\n"
                + "PHASE_ADVANCE data: {\"targetPhase\":\"MAIN_PHASE_1\",\"reasoning\":\"why\"}\n"
                + "CREATE_TOKENS data: {\"token\":{\"playerSeatId\":" + seat
                + ",\"copySourceInstanceId\":null,\"legendary\":false,\"name\":\"Angel\","
                + "\"power\":\"4\",\"toughness\":\"4\",\"colours\":[\"White\"],"
                + "\"keywords\":[\"flying\"],\"types\":[\"Angel\",\"Creature\"],"
                + "\"temporary\":false,\"quantity\":1},\"reasoning\":\"why\"}\n"
                + "DRAW_REQUEST data: {\"targetSeat\":" + seat
                + ",\"amount\":1,\"sourceCardName\":\"source\",\"reason\":\"why\"}\n"
                + "USE_DRAW_LEASE data: {\"leaseId\":123,\"amount\":1}; only after approval. Send this action alone.\n"
                + "SCRY_REQUEST or SURVEIL_REQUEST data: {\"targetSeat\":" + seat
                + ",\"amount\":3,\"sourceCardName\":\"source\",\"reason\":\"why\"}.\n"
                + "PREVIEW_LIBRARY data: {\"leaseId\":123}; only after approval. "
                + "The preview appears in your next explicitly requested prompt. Send this action alone.\n"
                + "LIBRARY_CHOICE data: {\"leaseId\":123,\"keepOnTop\":[123],\"other\":[124]}; "
                + "include every previewed card once, in desired order. Other cards go to the bottom for scry "
                + "or the graveyard for surveil. This choice requires administrator approval.\n"
                + "SCRY_CHOICE data: {\"actionId\":123,\"version\":0,\"keepOnTop\":[123],\"bottom\":[124]}; "
                + "use only an action in YOUR PENDING SCRY ACTIONS. Include every inspected card exactly once, "
                + "in desired order. The administrator already authorized this scry, so this completes it. "
                + "Send this action alone.\n"
                + "SURVEIL_CHOICE data: {\"actionId\":123,\"version\":0,\"keepOnTop\":[123],\"graveyard\":[124]}; "
                + "use only an action in YOUR PENDING SURVEIL ACTIONS. Include every inspected card exactly once "
                + "in chosen order. The administrator already authorized this surveil, so this completes it. "
                + "Send this action alone.\n"
                + "DRAW_CHOICE data: {\"actionId\":123,\"version\":0,\"draw\":true}; use only an action in "
                + "YOUR PENDING DRAW OFFERS. Set draw to false to decline. Send this action alone.\n"
                + "LIFE_REQUEST data: {\"direction\":\"GAIN\",\"amount\":1,\"sourceCardName\":\"source\","
                + "\"reason\":\"why\"}; direction is GAIN or LOSS. Requests apply to your own life only.\n"
                + "LIFE_LEASE data: {\"leaseId\":123}; use only an approved life lease. Send this action alone.\n"
                + "LIFE_CHOICE data: {\"actionId\":123,\"version\":0,\"accept\":true}; use only an action in "
                + "YOUR PENDING LIFE OFFERS. Set accept to false to decline. Send this action alone.\n"
                + "COUNTER_LEASE data: {\"leaseId\":123}; use only an approved counter lease. Send it alone.\n"
                + "COUNTER_CHOICE data: {\"actionId\":123,\"version\":0,\"accept\":true}; use only an action in "
                + "YOUR PENDING COUNTER OFFERS. Set accept to false to decline. Send it alone.\n"
                + "SEARCH_ACTION_CHOICE data: {\"actionId\":123,\"version\":0,\"cardIds\":[123]}; use only an "
                + "action in YOUR PENDING SEARCH ACTIONS. Select up to the permitted amount from the listed "
                + "eligible candidates. Submit the selection for a separate administrator approval; no cards move yet. "
                + "Send this action alone.\n"
                + "DISCARD_CHOICE data: {\"actionId\":123,\"version\":0,\"cardIds\":[123]}; use only an action "
                + "in YOUR PENDING DISCARD ACTIONS. Choose between minimum and maximum different hand cards. "
                + "This submits a choice; no cards move until administrator approval. Send this action alone.\n"
                + "COMMANDER_RETURN data: {\"actionId\":123,\"version\":0,\"returnToCommandZone\":true}; "
                + "use only YOUR PENDING COMMANDER RETURN ACTIONS. Answer true for Yes, false for No. "
                + "Yes returns the commander and increases its tax by 2; No leaves it in its current zone. "
                + "Send this action alone.\n"
                + "SEARCH_REQUEST data: {\"targetSeat\":" + seat + ",\"amount\":1,"
                + "\"sourceCardName\":\"source\",\"reason\":\"why\",\"search\":{"
                + "\"mode\":\"FILTERED\",\"textFilter\":\"draw\",\"types\":[\"Creature\"],"
                + "\"searchFirstHalf\":true,\"destination\":\"HAND\",\"reveal\":true,"
                + "\"shuffle\":true,\"tapped\":false}}. Mode is ALL, FILTERED or SECTION; "
                + "ALL searches the entire library without filters. SECTION requires empty textFilter and types. "
                + "For FILTERED, searchFirstHalf selects the fallback section. "
                + "types may be an array or a comma-separated string. "
                + "Destinations: HAND, BATTLEFIELD, LIBRARY_TOP, LIBRARY_BOTTOM. "
                + "If shuffled, library-top/bottom selections are placed after shuffling.\n"
                + "After the lease is approved, use PREVIEW_LIBRARY alone. "
                + "SEARCH_CHOICE data: {\"leaseId\":123,\"cardIds\":[123]}; select up to the approved amount "
                + "from the preview, obeying the fallbackLimit. A separate administrator approval is required.\n"
                + "MULLIGAN_REQUEST data: {}; request a mulligan or draw after its approval. Send this action alone.\n"
                + "MULLIGAN_KEEP data: {\"bottomCardIds\":[123]}; submit exactly the required number in bottom order. "
                + "Use [] to keep all seven. An administrator must approve the choice.\n"
                + "Mulligan status: " + (game.isMulliganClosed() || game.getTurnNumber() >= 2
                    ? "CLOSED" : player.getMulliganStatus()) + "; mulligans taken: " + player.getMulliganCount()
                + "; cards to bottom if keeping: " + (player.isMulliganKept() ? 0
                    : Math.max(0, player.getMulliganCount() - 2)) + "; already kept: "
                + player.isMulliganKept() + ".\n"
                + "Do not invent actions or credentials.\n"
                + "ADD_COUNTERS data: {\"cardIds\":[123],\"counterType\":\"+1/+1\",\"amount\":1,"
                + "\"reasoning\":\"why\"}; select battlefield or land cards, including different controllers. "
                + "Each receives that amount; administrator approval is required.\n"
                + "REMOVE_COUNTERS uses the same fields as ADD_COUNTERS and can target cards controlled by "
                + "different players. It removes up to that amount of matching counters from each card; "
                + "administrator approval is required.\n"
                + "COUNTER_REVISE data: {\"actionId\":123,\"cardIds\":[123],\"counterType\":\"+1/+1\",\"amount\":1,"
                + "\"reasoning\":\"why\"}; only when the administrator asks you to try a counter request again. "
                + "Do not send a new ADD_COUNTERS or REMOVE_COUNTERS for it.\n"
                + "HAND_VIEW_REQUEST data: {\"targetSeat\":2,\"amount\":1,\"sourceCardName\":\"source\","
                + "\"reason\":\"why\"} (opponents only; amount 1). LIBRARY_TOP_REQUEST uses the same fields "
                + "with amount = number of top cards. After approval send USE_VIEW_LEASE data: {\"leaseId\":123}. "
                + "What you see is saved to your memory and shown in the memory section of your prompts. "
                + "Memories become outdated after 4 turns.\n"
                + "CHOOSE_OPTION data: {\"optionNumber\":1,\"reasoning\":\"why\"} is only valid when the "
                + "current decision offers numbered options.\n";
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public ProcessedResponse process(int seat, String response) {
        return process(seat, response, List.of());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public ProcessedResponse process(int seat, String response, List<ChoiceOption> choiceOptions) {
        if (response == null || response.isBlank()) {
            throw invalid("The AI returned an empty response.");
        }
        String text = response.trim();
        if (!text.startsWith("{")) {
            if (!choiceOptions.isEmpty()) {
                throw invalid("A choice decision requires a JSON response with CHOOSE_OPTION.");
            }
            return new ProcessedResponse(response, false);
        }
        JsonNode root;
        try {
            root = mapper.readTree(text);
        } catch (JsonProcessingException exception) {
            throw invalid("The AI returned malformed action JSON.");
        }
        requireFields(root, Set.of("message", "actions"));
        String message = text(root, "message", 4000);
        JsonNode actions = root.path("actions");
        if (!actions.isArray() || actions.size() > 10) {
            throw invalid("AI actions must be an array containing at most 10 items.");
        }
        if (!choiceOptions.isEmpty()) {
            for (JsonNode action : actions) {
                requireFields(action, Set.of("type", "data"));
            }
            ChoiceDecisions.verify(seat, actions, choiceOptions);
        }
        List<String> outcomes = new ArrayList<>();
        for (JsonNode action : actions) {
            requireFields(action, Set.of("type", "data"));
            String type = text(action, "type", 40);
            JsonNode data = action.path("data");
            if (actions.size() != 1 && ("USE_DRAW_LEASE".equals(type) || "MULLIGAN_REQUEST".equals(type)
                    || "PREVIEW_LIBRARY".equals(type) || "SCRY_CHOICE".equals(type) || "SURVEIL_CHOICE".equals(type)
                    || "DRAW_CHOICE".equals(type) || "LIFE_CHOICE".equals(type) || "LIFE_LEASE".equals(type)
                    || "COUNTER_CHOICE".equals(type) || "COUNTER_LEASE".equals(type)
                    || "DISCARD_CHOICE".equals(type)
                    || "COMMANDER_RETURN".equals(type))) {
                throw invalid(type + " must be sent alone because it changes the game or reveals a new hand.");
            }
            outcomes.add(execute(seat, type, data, choiceOptions));
        }
        return new ProcessedResponse(message + (outcomes.isEmpty() ? "" : "\n" + String.join("\n", outcomes)), true);
    }

    private String execute(int seat, String type, JsonNode data, List<ChoiceOption> choiceOptions) {
        return switch (type) {
            case "CHOOSE_OPTION" -> {
                requireFields(data, Set.of("optionNumber", "reasoning"));
                if (choiceOptions.isEmpty()) {
                    throw invalid("CHOOSE_OPTION is only valid when answering a choice decision.");
                }
                int number = integer(data, "optionNumber");
                text(data, "reasoning", 4000);
                yield "Chose option " + number + ".";
            }
            case "ADD_COUNTERS", "REMOVE_COUNTERS" -> requestCounters(seat, data, "REMOVE_COUNTERS".equals(type));
            case "COUNTER_CHOICE" -> chooseCounters(seat, data);
            case "COUNTER_REVISE" -> reviseCounters(seat, data);
            case "COUNTER_LEASE" -> {
                requireFields(data, Set.of("leaseId"));
                yield counters.useLease(seat, longInteger(data, "leaseId")).result();
            }
            case "HAND_VIEW_REQUEST", "LIBRARY_TOP_REQUEST" -> {
                requireFields(data, Set.of("targetSeat", "amount", "sourceCardName", "reason"));
                boolean hand = "HAND_VIEW_REQUEST".equals(type);
                AccessScope scope = hand ? AccessScope.HAND_VIEW : AccessScope.LIBRARY_TOP_N;
                AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(seat,
                        integer(data, "targetSeat"), scope, text(data, "sourceCardName", 255),
                        text(data, "reason", 500), integer(data, "amount"), null));
                yield scope + " request " + request.getId() + " awaits administrator review.";
            }
            case "USE_VIEW_LEASE" -> {
                requireFields(data, Set.of("leaseId"));
                AiLeaseService.HiddenPayload payload = leases.consumeRead(longInteger(data, "leaseId"), seat);
                yield "Viewed " + payload.cards().size() + " card(s) of player " + payload.targetSeat()
                        + "; they are saved to your memory for 4 turns and appear in your next prompt.";
            }
            case "CAST_SPELL" -> {
                requireFields(data, Set.of("cardName", "targetPermanentId", "reasoning", "cardInstanceId", "sourceZone"));
                if (data.hasNonNull("cardInstanceId")) {
                    longInteger(data, "cardInstanceId");
                }
                if (data.hasNonNull("sourceZone")) {
                    text(data, "sourceZone", 30);
                }
                yield "Cast proposal " + proposals.proposeCastSpell(seat, convert(data, ProposeCastSpellRequest.class))
                        .decisionId() + " awaits administrator review.";
            }
            case "ATTACK" -> {
                requireFields(data, Set.of("attackerCardIds", "targetPlayerSeat", "reasoning"));
                yield "Attack proposal " + proposals.proposeAttack(seat, convert(data, ProposeAttackRequest.class))
                        .decisionId() + " awaits administrator review.";
            }
            case "PHASE_ADVANCE" -> {
                requireFields(data, Set.of("targetPhase", "reasoning"));
                yield "Phase proposal " + proposals.proposePhaseAdvance(seat, convert(data, ProposePhaseAdvanceRequest.class))
                        .decisionId() + " awaits administrator review.";
            }
            case "CREATE_TOKENS" -> {
                requireFields(data, Set.of("token", "reasoning"));
                requireFields(data.path("token"), Set.of("playerSeatId", "copySourceInstanceId", "legendary", "name",
                        "power", "toughness", "colours", "keywords", "types", "temporary", "quantity"));
                ProposeTokenRequest token = convert(data, ProposeTokenRequest.class);
                CreateTokenRequest details = token.token();
                if (details == null || details.playerSeatId() != seat) {
                    throw invalid("Token proposals must belong to the responding seat.");
                }
                yield "Token proposal " + proposals.proposeTokens(seat, token).decisionId()
                        + " awaits administrator review.";
            }
            case "DRAW_REQUEST" -> {
                requireFields(data, Set.of("targetSeat", "amount", "sourceCardName", "reason"));
                int target = integer(data, "targetSeat");
                int amount = integer(data, "amount");
                AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(seat, target,
                        AccessScope.DRAW, text(data, "sourceCardName", 255), text(data, "reason", 500), amount, null));
                yield "Draw request " + request.getId() + " awaits administrator review.";
            }
            case "LIFE_REQUEST" -> {
                requireFields(data, Set.of("direction", "amount", "sourceCardName", "reason"));
                String direction = text(data, "direction", 10);
                if (!"GAIN".equals(direction) && !"LOSS".equals(direction)) {
                    throw invalid("Life direction must be GAIN or LOSS.");
                }
                GameSession game = activeGames.getActiveGame();
                life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), seat,
                        integer(data, "amount"), LifeActionService.Direction.valueOf(direction),
                        text(data, "sourceCardName", 255), text(data, "reason", 500)));
                yield "Life request awaits administrator review.";
            }
            case "LIFE_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "accept"));
                if (!data.path("accept").isBoolean()) {
                    throw invalid("accept must be true or false.");
                }
                LifeActionService.View result = life.choose(longInteger(data, "actionId"),
                        new LifeActionService.Choice(activeGames.getActiveGame().getSlotKey(), seat,
                                nonnegativeInteger(data, "version"), data.path("accept").booleanValue()));
                yield result.result();
            }
            case "LIFE_LEASE" -> {
                requireFields(data, Set.of("leaseId"));
                yield life.useLease(seat, longInteger(data, "leaseId")).result();
            }
            case "SCRY_REQUEST", "SURVEIL_REQUEST" -> {
                requireFields(data, Set.of("targetSeat", "amount", "sourceCardName", "reason"));
                AccessScope scope = "SCRY_REQUEST".equals(type) ? AccessScope.SCRY : AccessScope.SURVEIL;
                AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(seat,
                        integer(data, "targetSeat"), scope, text(data, "sourceCardName", 255),
                        text(data, "reason", 500), integer(data, "amount"), null));
                yield scope + " request " + request.getId() + " awaits administrator review.";
            }
            case "SEARCH_REQUEST" -> {
                requireFields(data, Set.of("targetSeat", "amount", "sourceCardName", "reason", "search"));
                JsonNode options = data.path("search");
                requireFields(options, Set.of("mode", "textFilter", "types", "searchFirstHalf", "destination",
                        "reveal", "shuffle", "tapped"));
                for (String field : List.of("searchFirstHalf", "reveal", "shuffle", "tapped")) {
                    if (!options.path(field).isBoolean()) {
                        throw invalid(field + " must be true or false.");
                    }
                }
                if (!options.path("mode").isTextual() || !options.path("destination").isTextual()
                        || !options.path("textFilter").isTextual()
                        || (!options.path("types").isArray() && !options.path("types").isTextual())) {
                    throw invalid("Search mode, filters and destination have an invalid format.");
                }
                ObjectNode normalized = options.deepCopy();
                if (options.path("types").isTextual()) {
                    String typeString = options.path("types").textValue();
                    if (typeString.length() > 3000) {
                        throw invalid("Search types are too long.");
                    }
                    ArrayNode array = normalized.putArray("types");
                    if (!typeString.isBlank()) {
                        for (String value : typeString.split(",", -1)) {
                            array.add(value.trim());
                        }
                    }
                }
                for (JsonNode value : normalized.path("types")) {
                    if (!value.isTextual()) {
                        throw invalid("Search types must be text.");
                    }
                }
                LibrarySearchService.Spec spec = convert(normalized, LibrarySearchService.Spec.class);
                AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(seat,
                        integer(data, "targetSeat"), AccessScope.SEARCH_AND_MOVE, text(data, "sourceCardName", 255),
                        text(data, "reason", 500), integer(data, "amount"), null), spec);
                yield "Search request " + request.getId() + " awaits administrator review.";
            }
            case "PREVIEW_LIBRARY" -> {
                requireFields(data, Set.of("leaseId"));
                long leaseId = longInteger(data, "leaseId");
                leases.previewLibrary(leaseId, seat);
                yield "Library preview " + leaseId + " is ready for the next prompt.";
            }
            case "LIBRARY_CHOICE" -> {
                requireFields(data, Set.of("leaseId", "keepOnTop", "other"));
                yield "Library choice proposal " + proposals.proposeLibraryChoice(seat, longInteger(data, "leaseId"),
                        cardIds(data, "keepOnTop"), cardIds(data, "other")).decisionId()
                        + " awaits administrator review.";
            }
            case "SCRY_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "keepOnTop", "bottom"));
                scries.aiChoice(seat, longInteger(data, "actionId"), nonnegativeInteger(data, "version"),
                        cardIds(data, "keepOnTop"), cardIds(data, "bottom"));
                yield "Scry completed; the library now has the chosen top and bottom order.";
            }
            case "SURVEIL_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "keepOnTop", "graveyard"));
                scries.aiChoice(seat, longInteger(data, "actionId"), nonnegativeInteger(data, "version"),
                        cardIds(data, "keepOnTop"), cardIds(data, "graveyard"), GameAction.Type.SURVEIL);
                yield "Surveil completed; cards were kept on top or moved to the graveyard in the chosen order.";
            }
            case "DRAW_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "draw"));
                if (!data.path("draw").isBoolean()) {
                    throw invalid("draw must be true or false.");
                }
                DrawActionService.View result = leases.drawChoice(seat, longInteger(data, "actionId"),
                        nonnegativeInteger(data, "version"), data.path("draw").booleanValue());
                if (GameAction.State.COMPLETED.name().equals(result.state())) {
                    String cards = result.drawnCards().isEmpty() ? ""
                            : " Cards drawn: ||" + String.join(", ", result.drawnCards().stream()
                                    .map(DrawActionService.Card::name).toList()) + "||.";
                    yield "Accepted the draw offer and drew " + result.amount() + " card(s)." + cards;
                }
                yield data.path("draw").booleanValue()
                        ? "The draw offer expired before resolution; no cards were drawn."
                        : "Declined the draw offer.";
            }
            case "DISCARD_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "cardIds"));
                discards.select(activeGames.getActiveGame().getSlotKey(), seat, longInteger(data, "actionId"),
                        new DiscardDecisionService.Selection(nonnegativeInteger(data, "version"), cardIds(data, "cardIds")));
                yield "Discard choice awaits administrator approval; no cards have moved.";
            }
            case "COMMANDER_RETURN" -> {
                requireFields(data, Set.of("actionId", "version", "returnToCommandZone"));
                if (!data.path("returnToCommandZone").isBoolean()) {
                    throw invalid("Commander return requires an explicit boolean Yes/No response.");
                }
                commanders.choose(activeGames.getActiveGame().getSlotKey(), seat, longInteger(data, "actionId"),
                        new CommanderReturnService.Choice(nonnegativeInteger(data, "version"),
                                data.path("returnToCommandZone").booleanValue(), null));
                yield "Commander return choice completed.";
            }
            case "SEARCH_ACTION_CHOICE" -> {
                requireFields(data, Set.of("actionId", "version", "cardIds"));
                leases.chooseSearchAction(seat, longInteger(data, "actionId"),
                        nonnegativeInteger(data, "version"), cardIds(data, "cardIds"));
                yield "Search selection awaits administrator approval.";
            }
            case "SEARCH_CHOICE" -> {
                requireFields(data, Set.of("leaseId", "cardIds"));
                yield "Shared search action " + leases.submitSearchChoice(seat, longInteger(data, "leaseId"),
                        cardIds(data, "cardIds")).getId() + " awaits administrator review.";
            }
            case "USE_DRAW_LEASE" -> {
                requireFields(data, Set.of("leaseId", "amount"));
                long leaseId = longInteger(data, "leaseId");
                int amount = integer(data, "amount");
                AiLeaseService.ResolutionResult result = leases.resolveDraw(leaseId, seat, amount);
                String drawn = result.drawnCardNames().isEmpty() ? ""
                        : " Drawn cards: ||" + String.join(", ", result.drawnCardNames()) + "||.";
                yield "Approved draw lease " + result.leaseId() + " moved " + result.cardsMoved() + " card(s)."
                        + drawn;
            }
            case "MULLIGAN_REQUEST" -> {
                requireFields(data, Set.of());
                AiMulliganService.Result result = mulligans.requestOrDraw(seat);
                yield "Mulligan status: " + result.request().status() + "; mulligans taken: "
                        + result.request().mulliganCount() + ".";
            }
            case "MULLIGAN_KEEP" -> {
                requireFields(data, Set.of("bottomCardIds"));
                JsonNode ids = data.path("bottomCardIds");
                if (!ids.isArray() || ids.size() > 7) {
                    throw invalid("bottomCardIds must be an array of at most seven card IDs.");
                }
                List<Long> cardIds = new ArrayList<>();
                for (JsonNode id : ids) {
                    if (!id.isIntegralNumber() || !id.canConvertToLong() || id.longValue() < 1) {
                        throw invalid("Every bottom-card ID must be a positive integer.");
                    }
                    cardIds.add(id.longValue());
                }
                mulligans.bottom(seat, cardIds);
                yield "Mulligan bottom-card choice awaits administrator review.";
            }
            default -> throw invalid("Unsupported AI action type: " + type);
        };
    }

    private String requestCounters(int seat, JsonNode data, boolean removal) {
        requireFields(data, Set.of("cardInstanceId", "cardIds", "counterType", "amount", "reasoning"));
        if (data.has("cardInstanceId") == data.has("cardIds")) {
            throw invalid("Provide either cardInstanceId or cardIds.");
        }
        List<Long> targets = data.has("cardIds") ? cardIds(data, "cardIds")
                : List.of(longInteger(data, "cardInstanceId"));
        String name = text(data, "counterType", 40);
        String reason = text(data, "reasoning", 500);
        String type = CounterActionService.typeForName(name);
        if (!"Other".equals(type)) {
            name = type;
        }
        GameSession game = activeGames.getActiveGame();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), seat, targets,
                type, name, integer(data, "amount"), "AI counter request", reason, removal));
        return "Counter request " + request.id() + " awaits administrator review.";
    }

    private String reviseCounters(int seat, JsonNode data) {
        requireFields(data, Set.of("actionId", "cardIds", "counterType", "amount", "reasoning"));
        String name = text(data, "counterType", 40);
        String type = CounterActionService.typeForName(name);
        if (!"Other".equals(type)) {
            name = type;
        }
        GameSession game = activeGames.getActiveGame();
        CounterActionService.View request = counters.revise(longInteger(data, "actionId"),
                new CounterActionService.Revision(game.getSlotKey(), game.getVersion(), seat, null,
                        cardIds(data, "cardIds"), type, name, integer(data, "amount"), text(data, "reasoning", 500)));
        return "Revised counter request " + request.id() + " awaits administrator review.";
    }

    private String chooseCounters(int seat, JsonNode data) {
        requireFields(data, Set.of("actionId", "version", "accept"));
        if (!data.path("accept").isBoolean()) {
            throw invalid("accept must be true or false.");
        }
        return counters.choose(longInteger(data, "actionId"),
                new CounterActionService.Choice(activeGames.getActiveGame().getSlotKey(), seat,
                        nonnegativeInteger(data, "version"), data.path("accept").booleanValue())).result();
    }

    private <T> T convert(JsonNode node, Class<T> target) {
        try {
            return mapper.treeToValue(node, target);
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            throw invalid("The AI action parameters do not match the required format.");
        }
    }

    private static void requireFields(JsonNode node, Set<String> allowed) {
        if (!node.isObject()) {
            throw invalid("Every AI action and its parameters must be JSON objects.");
        }
        node.fieldNames().forEachRemaining(name -> {
            if (!allowed.contains(name)) {
                throw invalid("Unexpected AI action field: " + name);
            }
        });
    }

    private static String text(JsonNode node, String field, int maximum) {
        JsonNode value = node.path(field);
        if (!value.isTextual() || value.textValue().isBlank() || value.textValue().length() > maximum) {
            throw invalid(field + " must be nonempty text of at most " + maximum + " characters.");
        }
        return value.textValue();
    }

    private static long longInteger(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() < 1) {
            throw invalid(field + " must be a positive integer.");
        }

        return value.longValue();
    }

    private static long nonnegativeInteger(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() < 0) {
            throw invalid(field + " must be a nonnegative integer.");
        }
        return value.longValue();
    }

    private static List<Long> cardIds(JsonNode node, String field) {
        JsonNode ids = node.path(field);
        if (!ids.isArray() || ids.size() > AccessRecordService.MAX_AMOUNT) {
            throw invalid(field + " must be an array of card IDs.");
        }
        List<Long> result = new ArrayList<>();
        for (JsonNode id : ids) {
            if (!id.isIntegralNumber() || !id.canConvertToLong() || id.longValue() < 1) {
                throw invalid("Every card ID must be a positive integer.");
            }
            result.add(id.longValue());
        }
        return result;
    }

    private static int integer(JsonNode node, String field) {
        long value = longInteger(node, field);
        if (value > Integer.MAX_VALUE) {
            throw invalid(field + " is too large.");
        }
        return (int) value;
    }

    private static ResponseStatusException invalid(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
