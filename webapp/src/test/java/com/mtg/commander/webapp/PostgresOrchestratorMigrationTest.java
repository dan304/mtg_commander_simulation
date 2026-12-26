package com.mtg.commander.webapp;

import liquibase.Liquibase;
import liquibase.changelog.ChangeSet;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "RUN_POSTGRES_MIGRATION_TEST", matches = "true")
class PostgresOrchestratorMigrationTest {
    @Test
    void upgradesExistingDataAndAppliesOrchestratorConstraints() throws Exception {
        String container = "orchestrator-migration-test-" + UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        ProcessBuilder create = new ProcessBuilder("docker", "run", "--rm", "-d", "--name", container,
                "-p", "127.0.0.1::5432", "-e", "POSTGRES_PASSWORD", "-e", "POSTGRES_USER=migration_user",
                "-e", "POSTGRES_DB=migration_test", "postgres:15");
        create.environment().put("POSTGRES_PASSWORD", password);
        try {
            Process start = create.redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
            assertThat(start.waitFor(60, TimeUnit.SECONDS)).isTrue();
            assertThat(start.exitValue()).isZero();
            Process port = new ProcessBuilder("docker", "port", container, "5432/tcp")
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
            String address = new String(port.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            assertThat(port.waitFor(10, TimeUnit.SECONDS)).isTrue();
            assertThat(port.exitValue()).isZero();
            int hostPort = Integer.parseInt(address.substring(address.lastIndexOf(':') + 1));
            try (Connection connection = connect(hostPort, password);
                 Statement statement = connection.createStatement()) {
                Database database = DatabaseFactory.getInstance()
                        .findCorrectDatabaseImplementation(new JdbcConnection(connection));
                Liquibase liquibase = new Liquibase("db/changelog/iteration.xml",
                        new ClassLoaderResourceAccessor(), database);
                List<ChangeSet> changes = liquibase.getDatabaseChangeLog().getChangeSets();
                int beforeOrchestrator = 0;
                while (beforeOrchestrator < changes.size()
                        && !changes.get(beforeOrchestrator).getId().equals("decision_queue_and_history")) {
                    beforeOrchestrator++;
                }
                assertThat(beforeOrchestrator).isLessThan(changes.size());
                liquibase.update(beforeOrchestrator, "");
                statement.execute("INSERT INTO game_sessions(slot_key,created_at,updated_at)"
                        + " VALUES ('upgrade-test',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");
                statement.execute("INSERT INTO ai_conversation_summaries "
                        + "(game_session_id,seat,summary_text,updated_at,summarized_message_count) "
                        + "SELECT id,2,'legacy summary',CURRENT_TIMESTAMP,1 FROM game_sessions"
                        + " WHERE slot_key='upgrade-test'");
                statement.execute("INSERT INTO access_requests "
                        + "(game_session_id,requester_seat,target_seat,scope,source_card_name,reason,"
                        + "requested_amount,status,turn_number,created_at,expires_at) "
                        + "SELECT id,2,2,'DRAW','Source','Draw',3,'PENDING',1,CURRENT_TIMESTAMP,"
                        + "CURRENT_TIMESTAMP + INTERVAL '1 hour' FROM game_sessions WHERE slot_key='upgrade-test'");
                statement.execute("INSERT INTO access_requests "
                        + "(game_session_id,requester_seat,target_seat,scope,source_card_name,reason,"
                        + "requested_amount,status,turn_number,created_at,expires_at) "
                        + "SELECT id,2,2,'DRAW','Source','Expired',1,'PENDING',1,CURRENT_TIMESTAMP,"
                        + "CURRENT_TIMESTAMP - INTERVAL '1 hour' FROM game_sessions WHERE slot_key='upgrade-test'");
                if (!connection.getAutoCommit()) {
                    connection.commit();
                }
                int beforeActions = 0;
                while (beforeActions < changes.size()
                        && !changes.get(beforeActions).getId().equals("general-actions-from-pending-scries")) {
                    beforeActions++;
                }
                assertThat(beforeActions).isLessThan(changes.size());
                liquibase.update(beforeActions - beforeOrchestrator, "");
                statement.execute("INSERT INTO pending_scries "
                        + "(game_session_id,player_seat,amount,preview_ids,stack_ids,top_ids,bottom_ids,"
                        + "message_id,completed,created_at,version) "
                        + "SELECT id,2,3,'11,12,13','13','12','11',42,FALSE,CURRENT_TIMESTAMP,4 "
                        + "FROM game_sessions WHERE slot_key='upgrade-test'");
                statement.execute("INSERT INTO pending_scries "
                        + "(game_session_id,player_seat,amount,preview_ids,stack_ids,top_ids,bottom_ids,"
                        + "message_id,completed,created_at,version) "
                        + "SELECT id,3,1,'21','','21','',43,TRUE,CURRENT_TIMESTAMP,2 "
                        + "FROM game_sessions WHERE slot_key='upgrade-test'");
                if (!connection.getAutoCommit()) {
                    connection.commit();
                }
                statement.execute("INSERT INTO game_players(name) VALUES ('hand-limit-upgrade')");
                statement.execute("INSERT INTO player_game_states(game_session_id,player_id,seat,display_name)"
                        + " SELECT g.id,p.id,1,p.name FROM game_sessions g CROSS JOIN game_players p"
                        + " WHERE g.slot_key='upgrade-test' AND p.name='hand-limit-upgrade'");
                liquibase.update("");
                liquibase.update("");
                connection.setAutoCommit(true);
                try (ResultSet rows = statement.executeQuery("SELECT p.maximum_hand_size,g.interaction_revision,"
                        + "p.floating_mana_expires"
                        + " FROM player_game_states p JOIN game_sessions g ON g.id=p.game_session_id"
                        + " WHERE g.slot_key='upgrade-test'")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getInt(1)).isEqualTo(7);
                    assertThat(rows.getLong(2)).isZero();
                    assertThat(rows.getBoolean(3)).isTrue();
                }
                statement.execute("UPDATE player_game_states SET floating_mana_expires=FALSE");
                statement.execute("UPDATE player_game_states SET maximum_hand_size=NULL");
                statement.execute("INSERT INTO player_floating_mana(player_state_id,colour,amount)"
                        + " SELECT id,'W',2 FROM player_game_states");
                try (ResultSet rows = statement.executeQuery("SELECT colour,amount FROM player_floating_mana")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("W");
                    assertThat(rows.getInt(2)).isEqualTo(2);
                }
                assertThatThrownBy(() -> statement.execute("UPDATE player_floating_mana SET colour='X'"))
                        .isInstanceOf(SQLException.class);
                assertThatThrownBy(() -> statement.execute("UPDATE player_floating_mana SET amount=-1"))
                        .isInstanceOf(SQLException.class);
                try (ResultSet rows = statement.executeQuery("SELECT maximum_hand_size,floating_mana_expires"
                        + " FROM player_game_states")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getObject(1)).isNull();
                    assertThat(rows.getBoolean(2)).isFalse();
                }
                try (ResultSet rows = statement.executeQuery("SELECT cleanup_turn,cleanup_waived FROM actions")) {
                    while (rows.next()) {
                        assertThat(rows.getObject(1)).isNull();
                        assertThat(rows.getBoolean(2)).isFalse();
                    }
                }
                assertThatThrownBy(() -> statement.execute("UPDATE actions SET lease_id=-1 WHERE player_seat=2"))
                        .isInstanceOf(SQLException.class);
                try (ResultSet rows = statement.executeQuery("SELECT action_type,action_state,amount,preview_ids,"
                        + "stack_ids,top_ids,bottom_ids,message_id,version FROM actions ORDER BY player_seat")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("SCRY");
                    assertThat(rows.getString(2)).isEqualTo("LEASED");
                    assertThat(rows.getInt(3)).isEqualTo(3);
                    assertThat(rows.getString(4)).isEqualTo("11,12,13");
                    assertThat(rows.getString(5)).isEqualTo("13");
                    assertThat(rows.getString(6)).isEqualTo("12");
                    assertThat(rows.getString(7)).isEqualTo("11");
                    assertThat(rows.getLong(8)).isEqualTo(42);
                    assertThat(rows.getLong(9)).isEqualTo(4);
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(2)).isEqualTo("COMPLETED");
                    assertThat(rows.next()).isFalse();
                }
                try (ResultSet rows = statement.executeQuery("SELECT summary_text,seat_scoped"
                        + " FROM ai_conversation_summaries")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("legacy summary");
                    assertThat(rows.getBoolean(2)).isFalse();
                }
                statement.execute("INSERT INTO ai_conversation_summaries "
                        + "(game_session_id,seat,summary_text,updated_at,summarized_message_count,seat_scoped) "
                        + "SELECT id,3,'new summary',CURRENT_TIMESTAMP,0,TRUE FROM game_sessions"
                        + " WHERE slot_key='upgrade-test'");
                try (ResultSet rows = statement.executeQuery("SELECT kind,access_request_id FROM ai_admin_queue_items")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("ACCESS_REQUEST");
                    assertThat(rows.getLong(2)).isPositive();
                    assertThat(rows.next()).isFalse();
                }
                statement.execute("INSERT INTO decision_queue"
                        + "(game_session_id,player_seat,decision_type,decision_reason,status,created_at) "
                        + "SELECT id,2,'CARD_TRIGGER','Choose','PENDING',CURRENT_TIMESTAMP FROM game_sessions"
                        + " WHERE slot_key='upgrade-test'");
                statement.execute("INSERT INTO decision_queue"
                        + "(game_session_id,player_seat,decision_type,decision_reason,status,created_at) "
                        + "SELECT id,2,'ADMIN_REQUEST','Choose again','PENDING',CURRENT_TIMESTAMP FROM game_sessions"
                        + " WHERE slot_key='upgrade-test'");
                assertThatThrownBy(() -> statement.execute("INSERT INTO decision_queue"
                        + "(game_session_id,player_seat,decision_type,decision_reason,status,created_at) "
                        + "SELECT id,5,'CARD_TRIGGER','Bad seat','PENDING',CURRENT_TIMESTAMP FROM game_sessions"
                        + " WHERE slot_key='upgrade-test'")).isInstanceOf(SQLException.class);
                assertThatThrownBy(() -> statement.execute("INSERT INTO ai_admin_queue_items"
                        + "(game_session_id,sender_seat,kind,acknowledged,created_at,status,access_request_id)"
                        + " SELECT game_session_id,requester_seat,'ACCESS_REQUEST',FALSE,CURRENT_TIMESTAMP,"
                        + "'COMPLETED',id FROM access_requests WHERE expires_at > CURRENT_TIMESTAMP"))
                        .isInstanceOf(SQLException.class);
                statement.execute("DELETE FROM access_requests WHERE expires_at > CURRENT_TIMESTAMP");
                try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM ai_admin_queue_items")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getInt(1)).isZero();
                }
                statement.execute("INSERT INTO game_messages "
                        + "(dtype,game_session_id,message_text,sender,recipient,sent_at,message_status) "
                        + "SELECT 'GameMessage',id,'Question','ADMIN','PLAYER_1',CURRENT_TIMESTAMP,'SENT' "
                        + "FROM game_sessions WHERE slot_key='upgrade-test'");
                statement.execute("INSERT INTO game_messages "
                        + "(dtype,game_session_id,message_text,sender,recipient,sent_at,message_status,parent_id,rate_counted) "
                        + "SELECT 'GameMessage',game_session_id,'Reply','PLAYER_1','ADMIN',CURRENT_TIMESTAMP,"
                        + "'SENT',id,FALSE FROM game_messages WHERE message_text='Question'");
                statement.execute("UPDATE game_messages SET ai_response_status='FAILED',"
                        + "ai_response_error='Retry' WHERE message_text='Question'");
                try (ResultSet rows = statement.executeQuery("SELECT response_required FROM game_messages"
                        + " WHERE message_text='Question'")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getBoolean(1)).isTrue();
                }
                statement.execute("UPDATE game_messages SET response_required=FALSE WHERE message_text='Reply'");
                statement.execute("INSERT INTO actions (game_session_id,player_seat,amount,minimum_amount,"
                        + "action_type,action_state,preview_ids,stack_ids,top_ids,bottom_ids,cleanup_waived,"
                        + "created_at,version,game_message_id,commander_id,source_zone,destination_zone,return_to_command_zone) "
                        + "SELECT game_session_id,1,2,0,'COMMANDER_RETURN','PROPOSED','','','','',FALSE,"
                        + "CURRENT_TIMESTAMP,0,id,123,'BATTLEFIELD','EXILE',NULL FROM game_messages WHERE message_text='Question'");
                try (ResultSet rows = statement.executeQuery("SELECT commander_id,source_zone,destination_zone,"
                        + "return_to_command_zone FROM actions WHERE action_type='COMMANDER_RETURN'")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getLong(1)).isEqualTo(123);
                    assertThat(rows.getString(2)).isEqualTo("BATTLEFIELD");
                    assertThat(rows.getString(3)).isEqualTo("EXILE");
                    assertThat(rows.getObject(4)).isNull();
                }
                statement.execute("DELETE FROM actions WHERE action_type='COMMANDER_RETURN'");
                try (ResultSet rows = statement.executeQuery("SELECT ai_response_status,ai_response_error "
                        + "FROM game_messages WHERE message_text='Question'")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("FAILED");
                    assertThat(rows.getString(2)).isEqualTo("Retry");
                }
                try (ResultSet rows = statement.executeQuery("SELECT rate_counted,parent_id IS NOT NULL,response_required "
                        + "FROM game_messages WHERE message_text='Reply'")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getBoolean(1)).isFalse();
                    assertThat(rows.getBoolean(2)).isTrue();
                    assertThat(rows.getBoolean(3)).isFalse();
                }
                statement.execute("DELETE FROM player_game_states WHERE game_session_id="
                        + "(SELECT id FROM game_sessions WHERE slot_key='upgrade-test')");
                try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM player_floating_mana")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getInt(1)).isZero();
                }
                statement.execute("DELETE FROM game_messages WHERE game_session_id="
                        + "(SELECT id FROM game_sessions WHERE slot_key='upgrade-test')");
                try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM game_messages")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getInt(1)).isZero();
                }
            }
        } finally {
            Process stop = new ProcessBuilder("docker", "stop", "-t", "1", container)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            stop.waitFor(15, TimeUnit.SECONDS);
        }
    }

    private Connection connect(int port, String password) throws Exception {
        SQLException lastFailure = null;
        for (int attempt = 0; attempt < 30; attempt++) {
            try {
                return DriverManager.getConnection("jdbc:postgresql://localhost:" + port + "/migration_test",
                        "migration_user", password);
            } catch (SQLException failure) {
                lastFailure = failure;
                Thread.sleep(1000);
            }
        }
        throw new SQLException("Disposable PostgreSQL container did not become ready.", lastFailure);
    }
}
