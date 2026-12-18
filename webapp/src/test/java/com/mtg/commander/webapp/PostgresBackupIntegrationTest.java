package com.mtg.commander.webapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "RUN_POSTGRES_BACKUP_TEST", matches = "true")
class PostgresBackupIntegrationTest {
    @TempDir
    Path directory;

    @Test
    void createsAnArchiveReadableByPgRestore() throws Exception {
        Properties config = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("src", "main", "resources", "application.properties"))) {
            config.load(input);
        }
        DataSourceProperties database = new DataSourceProperties();
        database.setUrl(config.getProperty("spring.datasource.url"));
        database.setUsername(config.getProperty("spring.datasource.username"));
        database.setPassword(config.getProperty("spring.datasource.password"));
        DatabaseBackupService service = new DatabaseBackupService(database, directory.toString(), "pg_dump",
                config.getProperty("app.database-backup.docker-container"), "host.docker.internal", Clock.systemUTC());
        DatabaseBackupService.BackupResult backup = service.createBackup();
        Path contents = directory.resolve("restore-list.txt");
        Process list = new ProcessBuilder("docker", "exec", "-i", "commander-db", "pg_restore", "--list")
                .redirectInput(directory.resolve(backup.fileName()).toFile())
                .redirectOutput(contents.toFile()).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        assertThat(list.waitFor(60, TimeUnit.SECONDS)).isTrue();
        assertThat(list.exitValue()).isZero();
        assertThat(Files.readString(contents)).contains("TABLE public", "TABLE DATA public");
    }

    @Test
    void restoresTheArchiveIntoAnIsolatedPostgresContainer() throws Exception {
        Properties config = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("src", "main", "resources", "application.properties"))) {
            config.load(input);
        }
        DataSourceProperties database = new DataSourceProperties();
        database.setUrl(config.getProperty("spring.datasource.url"));
        database.setUsername(config.getProperty("spring.datasource.username"));
        database.setPassword(config.getProperty("spring.datasource.password"));
        DatabaseBackupService service = new DatabaseBackupService(database, directory.toString(), "pg_dump",
                config.getProperty("app.database-backup.docker-container"), "host.docker.internal", Clock.systemUTC());
        Path backup = directory.resolve(service.createBackup().fileName());
        String containerName = "backup-restore-test-" + UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        ProcessBuilder create = new ProcessBuilder("docker", "run", "--rm", "-d", "--network=none",
                "--name", containerName, "-e", "POSTGRES_PASSWORD", "-e", "POSTGRES_USER=restore_user",
                "-e", "POSTGRES_DB=restore_test", "postgres:15");
        create.environment().put("POSTGRES_PASSWORD", password);
        try {
            Process start = create.redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
            assertThat(start.waitFor(60, TimeUnit.SECONDS)).isTrue();
            assertThat(start.exitValue()).isZero();
            boolean ready = false;
            for (int attempt = 0; attempt < 30 && !ready; attempt++) {
                Process check = new ProcessBuilder("docker", "exec", containerName, "pg_isready",
                        "-U", "restore_user", "-d", "restore_test")
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
                if (check.waitFor(5, TimeUnit.SECONDS) && check.exitValue() == 0) {
                    ready = true;
                } else {
                    Thread.sleep(1000);
                }
            }
            assertThat(ready).isTrue();
            Process restore = new ProcessBuilder("docker", "exec", "-i", containerName, "pg_restore",
                    "--exit-on-error", "--no-owner", "--no-acl", "-U", "restore_user", "-d", "restore_test")
                    .redirectInput(backup.toFile()).redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
            assertThat(restore.waitFor(120, TimeUnit.SECONDS)).isTrue();
            assertThat(restore.exitValue()).isZero();
            Path count = directory.resolve("count.txt");
            Process query = new ProcessBuilder("docker", "exec", containerName, "psql", "-U", "restore_user",
                    "-d", "restore_test", "-t", "-A", "-c", "SELECT COUNT(*) FROM public.databasechangelog")
                    .redirectOutput(count.toFile()).redirectError(ProcessBuilder.Redirect.INHERIT).start();
            assertThat(query.waitFor(30, TimeUnit.SECONDS)).isTrue();
            assertThat(query.exitValue()).isZero();
            assertThat(Integer.parseInt(Files.readString(count).trim())).isPositive();
        } finally {
            Process stop = new ProcessBuilder("docker", "stop", "-t", "1", containerName)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            stop.waitFor(15, TimeUnit.SECONDS);
        }
    }
}
