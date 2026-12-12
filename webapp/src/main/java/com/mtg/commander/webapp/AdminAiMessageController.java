package com.mtg.commander.webapp;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.service.AiMessageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin/ai/messages")
public class AdminAiMessageController {
    private final AiMessageService aiMessageService;

    public AdminAiMessageController(AiMessageService aiMessageService) {
        this.aiMessageService = aiMessageService;
    }

    public record SendMessageRequest(Integer targetSeat, String message) {}
    public record SendMessageResponse(Long queueItemId, String kind) {}

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleMessageError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(Map.of("message", Objects.toString(error.getReason(), "AI message request failed.")));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SendMessageResponse sendMessage(@RequestBody SendMessageRequest request) {
        if (request == null || request.targetSeat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "targetSeat is required.");
        }
        if (request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message is required and must not be blank.");
        }

        AiAdminQueueItem item = aiMessageService.sendMessage(request.targetSeat(), request.message());
        return new SendMessageResponse(item.getId(), item.getKind());
    }
}