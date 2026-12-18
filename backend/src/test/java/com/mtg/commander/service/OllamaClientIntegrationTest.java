package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Integration tests for {@link OllamaClient} using a local mock HTTP server.
 * <p>
 * These tests verify real HTTP request/response handling including success,
 * timeout, malformed response, oversized text, and unreachable scenarios.
 */
class OllamaClientIntegrationTest {
    private HttpServer mockServer;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockServer.setExecutor(null); // use default executor
        mockServer.start();
        baseUrl = "http://localhost:" + mockServer.getAddress().getPort();
    }

    @AfterEach
    void tearDown() {
        if (mockServer != null) {
            mockServer.stop(0);
        }
    }

    @Test
    void generateReturnsResponseOnSuccess() {
        // Arrange: mock server returns a valid Ollama response
        mockServer.createContext("/api/generate", exchange -> {
            String responseBody = "{\"model\":\"qwen3:8b\",\"response\":\"Hello from mock Ollama!\",\"done\":true}";
            sendResponse(exchange, 200, responseBody);
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act
        String result = client.generate("qwen3:8b", "Say hello");

        // Assert
        assertThat(result).isEqualTo("Hello from mock Ollama!");
    }

    @Test
    void generateHandlesEmptyResponseGracefully() {
        // Arrange: mock server returns empty response field
        mockServer.createContext("/api/generate", exchange -> {
            String responseBody = "{\"model\":\"qwen3:8b\",\"response\":\"\",\"done\":true}";
            sendResponse(exchange, 200, responseBody);
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(rse.getReason()).contains("empty response");
                });
    }

    @Test
    void generateRejectsOversizedResponse() {
        // Arrange: mock server returns a very long response (> 10,000 chars)
        String longText = "x".repeat(10_001);
        mockServer.createContext("/api/generate", exchange -> {
            String responseBody = "{\"model\":\"qwen3:8b\",\"response\":\"" + longText + "\",\"done\":true}";
            sendResponse(exchange, 200, responseBody);
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.BAD_REQUEST);
                    assertThat(rse.getReason()).contains("maximum allowed length");
                });
    }

    @Test
    void generateHandlesMalformedJsonResponse() {
        // Arrange: mock server returns invalid JSON
        mockServer.createContext("/api/generate", exchange -> {
            sendResponse(exchange, 200, "this is not valid json {{{");
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
                });
    }

    @Test
    void generateRejectsNonTextResponse() {
        mockServer.createContext("/api/generate", exchange ->
                sendResponse(exchange, 200, "{\"response\":null,\"done\":true}"));
        OllamaClient client = new OllamaClient(baseUrl, 10);
        assertThatThrownBy(() -> client.generate("model", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("malformed response");
    }

    @Test
    void generateHandlesNon200StatusCode() {
        // Arrange: mock server returns 503 Service Unavailable
        mockServer.createContext("/api/generate", exchange -> {
            sendResponse(exchange, 503, "{\"error\":\"model is loading\"}");
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(rse.getReason()).contains("503");
                });
    }

    @Test
    void generateHandlesTimeout() throws InterruptedException {
        // Arrange: mock server delays response beyond timeout
        mockServer.createContext("/api/generate", exchange -> {
            try {
                Thread.sleep(2000); // Sleep longer than the client timeout
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            sendResponse(exchange, 200, "{\"response\":\"too late\",\"done\":true}");
        });

        OllamaClient client = new OllamaClient(baseUrl, 1); // 1 second timeout

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.GATEWAY_TIMEOUT);
                    assertThat(rse.getReason()).contains("timed out");
                });
    }

    @Test
    void generateHandlesUnreachableServer() {
        // Arrange: use a port that's not listening
        OllamaClient client = new OllamaClient("http://localhost:59999", 2);

        // Act & Assert
        assertThatThrownBy(() -> client.generate("qwen3:8b", "test"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(rse.getReason()).contains("Could not reach Ollama");
                });
    }

    @Test
    void listInstalledModelsReturnsEmptyOnSuccess() {
        // Arrange: mock server returns a list of models
        mockServer.createContext("/api/tags", exchange -> {
            String responseBody = "{\"models\":[{\"name\":\"qwen3:8b\"},{\"name\":\"llama3:latest\"}]}";
            sendResponse(exchange, 200, responseBody);
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act
        List<String> models = client.listInstalledModels();

        // Assert
        assertThat(models).containsExactly("qwen3:8b", "llama3:latest");
    }

    @Test
    void listInstalledModelsReturnsEmptyOnNon200() {
        // Arrange: mock server returns 404
        mockServer.createContext("/api/tags", exchange -> {
            sendResponse(exchange, 404, "Not Found");
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);

        // Act
        assertThatThrownBy(client::listInstalledModels).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void listInstalledModelsReturnsEmptyOnUnreachable() {
        // Arrange: use a port that's not listening
        OllamaClient client = new OllamaClient("http://localhost:59999", 2);

        // Act
        assertThatThrownBy(client::listInstalledModels).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void generateSendsCorrectRequestBody() throws Exception {
        // Arrange: capture the request body sent to the server
        final String[] capturedBody = new String[1];
        mockServer.createContext("/api/generate", exchange -> {
            capturedBody[0] = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            sendResponse(exchange, 200, "{\"response\":\"ok\",\"done\":true}");
        });

        OllamaClient client = new OllamaClient(baseUrl, 10);
        client.generate("qwen3:8b", " Hello\nworld ");

        // Assert: verify the request body contains expected fields
        JsonNode body = new ObjectMapper().readTree(capturedBody[0]);
        assertThat(body.get("model").asText()).isEqualTo("qwen3:8b");
        assertThat(body.get("prompt").asText()).isEqualTo(" Hello\nworld ");
        assertThat(body.get("stream").asBoolean()).isFalse();
    }

    /**
     * Helper method to send an HTTP response from the mock server.
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}