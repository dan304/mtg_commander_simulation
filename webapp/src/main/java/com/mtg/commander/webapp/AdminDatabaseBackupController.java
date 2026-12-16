package com.mtg.commander.webapp;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/database")
public class AdminDatabaseBackupController {
    private final DatabaseBackupService backups;

    public AdminDatabaseBackupController(DatabaseBackupService backups) {
        this.backups = backups;
    }

    @PostMapping("/backup")
    public DatabaseBackupService.BackupResult backup() {
        return backups.createBackup();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleBackupError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason()));
    }
}
