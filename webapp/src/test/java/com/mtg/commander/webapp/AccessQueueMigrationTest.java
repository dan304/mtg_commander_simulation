package com.mtg.commander.webapp;

import liquibase.Liquibase;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccessQueueMigrationTest {
    @Test
    void surveilMigrationPreservesExistingActionsAndStoresGraveyardSelections() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:surveil_migration;MODE=PostgreSQL", "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE actions (id BIGINT PRIMARY KEY, bottom_ids TEXT NOT NULL)");
            statement.execute("INSERT INTO actions VALUES (1,'7')");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
            DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
            changelog.getChangeSets().stream().filter(change -> change.getId().equals("shared-surveil-graveyard-selection"))
                    .findFirst().orElseThrow().execute(changelog, database);
            try (ResultSet rows = statement.executeQuery("SELECT bottom_ids,graveyard_ids FROM actions")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("7");
                assertThat(rows.getString(2)).isEmpty();
            }
            statement.execute("INSERT INTO actions(id,bottom_ids,graveyard_ids) VALUES(2,'','8,9')");
            try (ResultSet rows = statement.executeQuery("SELECT graveyard_ids FROM actions WHERE id=2")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("8,9");
            }
            assertThatThrownBy(() -> statement.execute("UPDATE actions SET graveyard_ids=NULL"))
                    .isInstanceOf(SQLException.class);
        }
    }

    @Test
    void humanControlAndMessageMigrationsDefaultExistingRowsToFalse() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:human_control_migration;MODE=PostgreSQL", "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE player_seats (seat_number INT PRIMARY KEY)");
            statement.execute("INSERT INTO player_seats VALUES (1)");
            statement.execute("CREATE TABLE ai_admin_queue_items (id BIGINT PRIMARY KEY)");
            statement.execute("INSERT INTO ai_admin_queue_items VALUES (1)");
            statement.execute("CREATE TABLE decision_history (result VARCHAR(20), "
                    + "CONSTRAINT decision_history_result_check CHECK (result IN ('APPROVED','REJECTED','TIMEOUT')))");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
            DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
            for (String id : new String[] {"admin-controlled-human-seats", "human-direct-message-delivery",
                    "decision-history-direct-completion"}) {
                changelog.getChangeSets().stream().filter(item -> item.getId().equals(id))
                        .findFirst().orElseThrow().execute(changelog, database);
            }
            statement.execute("INSERT INTO decision_history VALUES ('COMPLETED')");
            try (ResultSet row = statement.executeQuery("SELECT admin_controlled FROM player_seats")) {
                assertThat(row.next()).isTrue();
                assertThat(row.getBoolean(1)).isFalse();
            }
            try (ResultSet row = statement.executeQuery(
                    "SELECT human_direct_message, human_message_acknowledged FROM ai_admin_queue_items")) {
                assertThat(row.next()).isTrue();
                assertThat(row.getBoolean(1)).isFalse();
                assertThat(row.getBoolean(2)).isFalse();
            }
        }
    }

    @Test
    void pendingScryMigrationCreatesSessionScopedRecords() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:scry_migration;MODE=PostgreSQL", "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE game_sessions (id BIGINT PRIMARY KEY)");
            statement.execute("INSERT INTO game_sessions VALUES (7)");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
            DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
            ChangeSet change = changelog.getChangeSets().stream()
                    .filter(item -> item.getId().equals("pending-human-scry")).findFirst().orElseThrow();
            change.execute(changelog, database);
            statement.execute("INSERT INTO pending_scries "
                    + "(game_session_id, player_seat, amount, preview_ids, stack_ids, top_ids, bottom_ids, "
                    + "message_id, created_at) VALUES (7,1,1,'4','4','','',1,CURRENT_TIMESTAMP)");
            statement.execute("DELETE FROM game_sessions WHERE id = 7");
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM pending_scries")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getInt(1)).isZero();
            }
        }
    }

    @Test
    void actionAndMulliganMigrationsPreserveExistingRowsAndTemplates() throws Exception {
        for (boolean templateExists : new boolean[] {false, true}) {
            try (Connection connection = DriverManager.getConnection(
                    "jdbc:h2:mem:action_migration_" + templateExists + ";MODE=PostgreSQL", "sa", "");
                 Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE player_game_states (id BIGINT PRIMARY KEY)");
                statement.execute("INSERT INTO player_game_states VALUES (1)");
                statement.execute("CREATE TABLE decision_queue (id BIGINT PRIMARY KEY)");
                statement.execute("INSERT INTO decision_queue VALUES (1)");
                statement.execute("CREATE TABLE access_leases (id BIGINT PRIMARY KEY)");
                statement.execute("INSERT INTO access_leases VALUES (1)");
                statement.execute("CREATE TABLE access_requests (id BIGINT PRIMARY KEY)");
                statement.execute("INSERT INTO access_requests VALUES (1)");
                statement.execute("CREATE TABLE admin_message_templates "
                        + "(id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, title VARCHAR(255) UNIQUE, content TEXT)");
                if (templateExists) {
                    statement.execute("INSERT INTO admin_message_templates (title, content) "
                            + "VALUES ('Opening Hand - Mulligan', 'Custom template')");
                }
                Database database = DatabaseFactory.getInstance()
                        .findCorrectDatabaseImplementation(new JdbcConnection(connection));
                Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
                DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
                for (String id : new String[] {"mulligan-bottom-approval", "ai-structured-action-response",
                        "ai-library-preview", "ai-search-lease-options"}) {
                    changelog.getChangeSets().stream().filter(item -> item.getId().equals(id))
                            .findFirst().orElseThrow().execute(changelog, database);
                }
                try (ResultSet row = statement.executeQuery(
                        "SELECT mulligan_choice FROM player_game_states WHERE id = 1")) {
                    assertThat(row.next()).isTrue();
                    assertThat(row.getString(1)).isNull();
                }
                try (ResultSet row = statement.executeQuery(
                        "SELECT structured_response FROM decision_queue WHERE id = 1")) {
                    assertThat(row.next()).isTrue();
                    assertThat(row.getBoolean(1)).isFalse();
                }
                try (ResultSet row = statement.executeQuery(
                        "SELECT library_preview FROM access_leases WHERE id = 1")) {
                    assertThat(row.next()).isTrue();
                    assertThat(row.getString(1)).isNull();
                }
                try (ResultSet row = statement.executeQuery(
                        "SELECT search_spec, search_eligibility FROM access_leases WHERE id = 1")) {
                    assertThat(row.next()).isTrue();
                    assertThat(row.getString(1)).isNull();
                    assertThat(row.getString(2)).isNull();
                }
                try (ResultSet row = statement.executeQuery("SELECT search_spec FROM access_requests WHERE id = 1")) {
                    assertThat(row.next()).isTrue();
                    assertThat(row.getString(1)).isNull();
                }
                try (ResultSet row = statement.executeQuery(
                        "SELECT content FROM admin_message_templates WHERE title = 'Opening Hand - Mulligan'")) {
                    assertThat(row.next()).isTrue();
                    if (templateExists) {
                        assertThat(row.getString(1)).isEqualTo("Custom template");
                    } else {
                        assertThat(row.getString(1)).contains("mulligan");
                    }
                    assertThat(row.next()).isFalse();
                }
            }
        }
    }

    @Test
    void publicEventMigrationCreatesGameScopedCascadingHistory() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:public_events_migration;MODE=PostgreSQL", "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE game_sessions (id BIGINT PRIMARY KEY)");
            statement.execute("INSERT INTO game_sessions VALUES (7)");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
            DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
            ChangeSet change = changelog.getChangeSets().stream()
                    .filter(item -> item.getId().equals("public-game-events")).findFirst().orElseThrow();
            change.execute(changelog, database);
            statement.execute("INSERT INTO public_game_events "
                    + "(game_session_id,turn_number,phase,source,description,created_at) "
                    + "VALUES (7,1,'UPKEEP','ADMIN','Drew a card',CURRENT_TIMESTAMP)");
            assertThatThrownBy(() -> statement.execute("INSERT INTO public_game_events "
                    + "(game_session_id,turn_number,phase,source,description,created_at) "
                    + "VALUES (8,1,'UPKEEP','ADMIN','Wrong game',CURRENT_TIMESTAMP)")).isInstanceOf(SQLException.class);
            statement.execute("DELETE FROM game_sessions WHERE id = 7");
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM public_game_events")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getInt(1)).isZero();
            }
        }
    }

    @Test
    void migrationBackfillsLiveRequestsAndEnforcesQueueLinks() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:access_migration;MODE=PostgreSQL", "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE access_requests (id BIGINT PRIMARY KEY, game_session_id BIGINT NOT NULL,"
                    + " requester_seat INTEGER NOT NULL, status VARCHAR(20) NOT NULL,"
                    + " created_at TIMESTAMP NOT NULL, expires_at TIMESTAMP NOT NULL)");
            statement.execute("CREATE TABLE ai_admin_queue_items (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,"
                    + " game_session_id BIGINT NOT NULL, sender_seat INTEGER NOT NULL, kind VARCHAR(20) NOT NULL,"
                    + " move VARCHAR, decision VARCHAR, acknowledged BOOLEAN NOT NULL, created_at TIMESTAMP NOT NULL,"
                    + " status VARCHAR(20) NOT NULL, CONSTRAINT ai_admin_queue_kind_check CHECK "
                    + "((kind = 'MOVE' AND move IS NOT NULL AND decision IS NULL)"
                    + " OR (kind = 'DECISION' AND decision IS NOT NULL AND move IS NULL)))");
            statement.execute("INSERT INTO ai_admin_queue_items (game_session_id,sender_seat,kind,move,acknowledged,created_at,status)"
                    + " VALUES (7,2,'MOVE','existing',FALSE,CURRENT_TIMESTAMP,'COMPLETED')");
            statement.execute("INSERT INTO access_requests VALUES "
                    + "(1,7,2,'PENDING',CURRENT_TIMESTAMP,DATEADD('MINUTE',10,CURRENT_TIMESTAMP)),"
                    + "(2,7,2,'PENDING',CURRENT_TIMESTAMP,DATEADD('MINUTE',-10,CURRENT_TIMESTAMP)),"
                    + "(3,7,2,'APPROVED',CURRENT_TIMESTAMP,DATEADD('MINUTE',10,CURRENT_TIMESTAMP))");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(), database);
            DatabaseChangeLog changelog = liquibase.getDatabaseChangeLog();
            ChangeSet change = changelog.getChangeSets().stream()
                    .filter(item -> item.getId().equals("ai-admin-queue-access-request"))
                    .findFirst().orElseThrow();
            change.execute(changelog, database);

            try (ResultSet rows = statement.executeQuery(
                    "SELECT kind,access_request_id FROM ai_admin_queue_items ORDER BY id")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("MOVE");
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("ACCESS_REQUEST");
                assertThat(rows.getLong(2)).isEqualTo(1L);
                assertThat(rows.next()).isFalse();
            }
            assertThatThrownBy(() -> statement.execute("INSERT INTO ai_admin_queue_items"
                    + " (game_session_id,sender_seat,kind,acknowledged,created_at,status,access_request_id)"
                    + " VALUES (7,2,'ACCESS_REQUEST',FALSE,CURRENT_TIMESTAMP,'COMPLETED',1)"))
                    .isInstanceOf(SQLException.class);
            statement.execute("DELETE FROM access_requests WHERE id = 1");
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM ai_admin_queue_items")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getInt(1)).isEqualTo(1);
            }
        }
    }
}
