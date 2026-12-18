package com.mtg.commander.webapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatabaseBackupServiceTest {
    @TempDir
    Path directory;
    private DataSourceProperties database;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        database = new DataSourceProperties();
        database.setUrl("jdbc:postgresql://localhost:25600/commander_db");
        database.setUsername("backup-user");
        database.setPassword("test-password");
    }

    @Test
    void savesOnlyCompletedArchivesAndUsesConfiguredDockerEndpoint() throws Exception {
        DatabaseBackupService service = service((command, password, output, diagnostics) -> {
            assertThat(command).containsExactly("docker", "exec", "-e", "PGPASSWORD", "commander-db",
                    "pg_dump", "--format=custom", "--no-password", "--host=host.docker.internal",
                    "--port=25600", "--username=backup-user", "--dbname=commander_db");
            assertThat(command).doesNotContain(password);
            assertThat(password).isEqualTo("test-password");
            Files.writeString(output, "PGDMP test data", StandardCharsets.US_ASCII);
            return 0;
        });

        DatabaseBackupService.BackupResult result = service.createBackup();
        assertThat(result.fileName()).startsWith("commander-20260102-030405-").endsWith(".dump");
        assertThat(Files.readString(directory.resolve(result.fileName()))).isEqualTo("PGDMP test data");
        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files.map(path -> path.getFileName().toString())).containsExactly(result.fileName());
        }
    }

    @Test
    void removesPartialOutputOnFailureOrInvalidArchive() throws Exception {
        DatabaseBackupService failed = service((command, password, output, diagnostics) -> {
            Files.writeString(output, "PGDMP incomplete");
            return 1;
        });
        assertThatThrownBy(failed::createBackup).isInstanceOf(ResponseStatusException.class);
        DatabaseBackupService warned = service((command, password, output, diagnostics) -> {
            Files.writeString(output, "PGDMP incomplete");
            Files.writeString(diagnostics, "warning: skipped table data");
            return 0;
        });
        assertThatThrownBy(warned::createBackup).isInstanceOf(ResponseStatusException.class);
        DatabaseBackupService invalid = service((command, password, output, diagnostics) -> {
            Files.writeString(output, "not a dump");
            return 0;
        });
        assertThatThrownBy(invalid::createBackup).isInstanceOf(ResponseStatusException.class);
        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files).isEmpty();
        }
    }

    @Test
    void rejectsUnsupportedUrlWithoutLaunchingAProcess() {
        database.setUrl("jdbc:postgresql://localhost:25600/commander_db?sslmode=require");
        DatabaseBackupService service = service((command, password, output, diagnostics) -> {
            throw new AssertionError("Process must not start");
        });
        assertThatThrownBy(service::createBackup).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void canUseAnInstalledPgDumpWithoutDocker() {
        database.setUrl("jdbc:postgresql://db.example.test/otherdb");
        DatabaseBackupService service = new DatabaseBackupService(database, directory.toString(),
                "pg_dump", "", "host.docker.internal", clock, (command, password, output, diagnostics) -> {
                    assertThat(command).containsExactly("pg_dump", "--format=custom", "--no-password",
                            "--host=db.example.test", "--port=5432", "--username=backup-user", "--dbname=otherdb");
                    Files.writeString(output, "PGDMP test");
                    return 0;
                });
        assertThat(service.createBackup().fileName()).endsWith(".dump");
    }

    @Test
    void rejectsConcurrentBackups() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        DatabaseBackupService service = service((command, password, output, diagnostics) -> {
            started.countDown();
            if (!finish.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Test timed out");
            }
            Files.writeString(output, "PGDMP test");
            return 0;
        });
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<DatabaseBackupService.BackupResult> first = executor.submit(service::createBackup);
            assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
            assertThatThrownBy(service::createBackup).isInstanceOfSatisfying(ResponseStatusException.class,
                    error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
            finish.countDown();
            assertThat(first.get(5, TimeUnit.SECONDS).fileName()).endsWith(".dump");
        } finally {
            finish.countDown();
            executor.shutdownNow();
        }
    }

    private DatabaseBackupService service(DatabaseBackupService.ProcessRunner runner) {
        return new DatabaseBackupService(database, directory.toString(), "pg_dump", "commander-db",
                "host.docker.internal", clock, runner);
    }
}
