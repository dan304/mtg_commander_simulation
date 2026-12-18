package com.mtg.commander.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Thin client for a locally installed Ollama instance.
 * <p>
 * Provides two operations:
 * <ul>
 *   <li>{@link #generate(String, String)} — send a prompt to a specific model and return the text response</li>
 *   <li>{@link #listInstalledModels()} — return model names available on the local Ollama server</li>
 * </ul>
 */
@Service
public class OllamaClient {
    private static final int MAX_RESPONSE_LENGTH = 10_000;

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final long timeoutSeconds;

    public OllamaClient(
            @Value("${app.ollama.url:http://localhost:11434}") String baseUrl,
            @Value("${app.ollama.timeout-seconds:300}") long timeoutSeconds) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.objectMapper = new ObjectMapper();
        this.timeoutSeconds = timeoutSeconds;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(Math.min(timeoutSeconds, 30)))
                .build();
    }

    /**
     * Send a message to the specified Ollama model and return the generated text.
     *
     * @param model the model name (e.g. "qwen3:8b", "llama3")
     * @param prompt the text to send
     * @return the model's text response
     */
    public String generate(String model, String prompt) {
        if (model == null || model.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A model name is required.");
        }
        if (prompt == null || prompt.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A message must be provided.");
        }

        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "prompt", prompt,
                    "stream", false
            );
            String json = objectMapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/generate"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Ollama returned status " + response.statusCode() + ": " + response.body());
            }

            JsonNode node = objectMapper.readTree(response.body());
            if (node == null || !node.path("response").isTextual()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Ollama returned a malformed response.");
            }
            String generatedText = node.get("response").textValue();

            if (generatedText == null || generatedText.isBlank()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Ollama returned an empty response.");
            }
            if (generatedText.length() > MAX_RESPONSE_LENGTH) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The generated response exceeds the maximum allowed length of " + MAX_RESPONSE_LENGTH + " characters.");
            }

            return generatedText;
        } catch (HttpTimeoutException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                    "Ollama request timed out after " + timeoutSeconds + " seconds.");
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Ollama returned malformed JSON.", e);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reach Ollama at " + baseUrl + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Ollama request was interrupted.");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Ollama request failed: " + e.getMessage());
        }
    }

    /**
     * Query the local Ollama instance for a list of installed model names.
     *
     * @return a list of installed model names
     */
    public List<String> listInstalledModels() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/tags"))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Could not list Ollama models: HTTP " + response.statusCode() + ".");
            }

            JsonNode node = objectMapper.readTree(response.body());
            if (node != null && node.has("models") && node.get("models").isArray()) {
                List<String> models = new ArrayList<>();
                for (JsonNode m : node.get("models")) {
                    String name = m.has("name") ? m.get("name").asText() : m.has("model") ? m.get("model").asText() : "";
                    if (!name.isBlank()) {
                        models.add(name);
                    }
                }
                return models;
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Ollama returned a malformed model list.");
        } catch (HttpTimeoutException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Listing Ollama models timed out.", e);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Ollama returned a malformed model list.", e);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not list Ollama models at " + baseUrl + ".", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Listing Ollama models was interrupted.", e);
        }
    }
}