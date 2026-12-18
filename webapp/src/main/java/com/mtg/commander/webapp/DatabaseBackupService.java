package com.mtg.commander.webapp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DatabaseBackupService {
    private static final Logger LOG = LoggerFactory.getLogger(DatabaseBackupService.class);
    private static final DateTimeFormatter FILE_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);
    private static final Duration TIMEOUT = Duration.ofMinutes(30);
    private final DataSourceProperties database;
    private final String configuredDirectory;
    private final String executable;
    private final String container;
    private final String dockerHost;
    private final Clock clock;
    private final ProcessRunner runner;
    private final AtomicBoolean running = new AtomicBoolean();

    @Autowired
    public DatabaseBackupService(DataSourceProperties database,
                                 @Value("${app.database-backup.directory:}") String directory,
                                 @Value("${app.database-backup.pg-dump:pg_dump}") String executable,
                                 @Value("${app.database-backup.docker-container:}") String container,
                                 @Value("${app.database-backup.docker-host:host.docker.internal}") String dockerHost,
                                 Clock clock) {
        this(database, directory, executable, container, dockerHost, clock, DatabaseBackupService::runProcess);
    }

    DatabaseBackupService(DataSourceProperties database, String directory, String executable, String container,
                          String dockerHost, Clock clock, ProcessRunner runner) {
        this.database = database;
        this.configuredDirectory = directory;
        this.executable = executable;
        this.container = container;
        this.dockerHost = dockerHost;
        this.clock = clock;
        this.runner = runner;
    }

    public record BackupResult(String fileName) { }

    public BackupResult createBackup() {
        if (!running.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A database backup is already running.");
        }
        Path partial = null;
        Path diagnostics = null;
        try {
            URI connection = connectionUri(database.getUrl());
            Path directory = backupDirectory();
            Files.createDirectories(directory);
            partial = Files.createTempFile(directory, ".backup-", ".partial");
            diagnostics = Files.createTempFile(directory, ".backup-", ".log");
            String filename = "commander-" + FILE_TIME.format(clock.instant()) + "-" + UUID.randomUUID() + ".dump";
            List<String> command = command(connection);
            int exit = runner.run(command, database.getPassword(), partial, diagnostics);
            if (exit != 0 || Files.size(diagnostics) > 0) {
                logDiagnostics(diagnostics, exit);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Database backup failed or reported warnings. Check server logs and PostgreSQL permissions.");
            }
            try (InputStream in = Files.newInputStream(partial)) {
                if (!java.util.Arrays.equals(in.readNBytes(5), "PGDMP".getBytes(StandardCharsets.US_ASCII))) {
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                            "Database backup did not produce a valid PostgreSQL archive.");
                }
            }
            Files.move(partial, directory.resolve(filename));
            return new BackupResult(filename);
        } catch (IOException e) {
            LOG.error("Unable to create PostgreSQL backup", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not create database backup. Check server logs and backup configuration.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Database backup was interrupted.", e);
        } finally {
            deleteTemporary(partial);
            deleteTemporary(diagnostics);
            running.set(false);
        }
    }

    private URI connectionUri(String url) {
        if (url == null || !url.startsWith("jdbc:postgresql://")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Backup requires a PostgreSQL JDBC URL.");
        }
        try {
            URI uri = URI.create(url.substring(5));
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null
                    || uri.getFragment() != null || uri.getPath() == null || uri.getPath().length() < 2) {
                throw new IllegalArgumentException("Unsupported PostgreSQL connection URL");
            }
            return uri;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Backup requires a PostgreSQL URL with one host and no connection parameters.", e);
        }
    }

    private List<String> command(URI connection) {
        List<String> command = new ArrayList<>();
        String host = connection.getHost();
        if (!container.isBlank()) {
            command.addAll(List.of("docker", "exec", "-e", "PGPASSWORD", container, executable));
            if (host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1") || host.equals("::1")) {
                host = dockerHost;
            }
        } else {
            command.add(executable);
        }
        command.addAll(List.of("--format=custom", "--no-password", "--host=" + host,
                "--port=" + (connection.getPort() < 0 ? 5432 : connection.getPort()),
                "--username=" + database.determineUsername(), "--dbname=" + connection.getPath().substring(1)));
        return command;
    }

    private Path backupDirectory() throws IOException {
        if (!configuredDirectory.isBlank()) {
            return Path.of(configuredDirectory).toAbsolutePath().normalize();
        }
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("pom.xml")) && Files.isDirectory(current.resolve("backend"))
                    && Files.isDirectory(current.resolve("frontend"))) {
                return current.resolve("db-backups");
            }
            current = current.getParent();
        }
        throw new IOException("Project root not found; configure app.database-backup.directory");
    }

    private static int runProcess(List<String> command, String password, Path output, Path diagnostics)
            throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command).redirectOutput(output.toFile())
                .redirectError(diagnostics.toFile());
        Map<String, String> environment = builder.environment();
        environment.keySet().removeIf(key -> key.toUpperCase(java.util.Locale.ROOT).startsWith("PG"));
        environment.put("PGPASSWORD", password == null ? "" : password);
        Process process = builder.start();
        try {
            if (!process.waitFor(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                process.waitFor();
                throw new IOException("pg_dump timed out after " + TIMEOUT.toMinutes() + " minutes");
            }
            return process.exitValue();
        } catch (InterruptedException e) {
            process.destroyForcibly();
            throw e;
        }
    }

    private static void logDiagnostics(Path diagnostics, int exit) throws IOException {
        try (InputStream in = Files.newInputStream(diagnostics)) {
            LOG.error("pg_dump exited with code {} and reported: {}", exit,
                    new String(in.readNBytes(4096), StandardCharsets.UTF_8));
        }
    }

    private static void deleteTemporary(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                LOG.warn("Unable to remove temporary backup file {}", path, e);
            }
        }
    }

    @FunctionalInterface
    interface ProcessRunner {
        int run(List<String> command, String password, Path output, Path diagnostics)
                throws IOException, InterruptedException;
    }
}
