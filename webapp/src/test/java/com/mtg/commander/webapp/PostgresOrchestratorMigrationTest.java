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
                liquibase.update("");
                liquibase.update("");
                connection.setAutoCommit(true);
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
