package com.mtg.commander.webapp;

import com.mtg.commander.service.OllamaClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin/seats")
public class PlayerSeatModelController {
    private final OllamaClient ollamaClient;

    public PlayerSeatModelController(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleModelError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(Map.of("message", Objects.toString(error.getReason(), "Could not load Ollama models.")));
    }

    @GetMapping("/ollama-models")
    public List<String> listModels() {
        return ollamaClient.listInstalledModels();
    }
}
