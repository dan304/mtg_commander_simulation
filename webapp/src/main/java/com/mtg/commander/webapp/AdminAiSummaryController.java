package com.mtg.commander.webapp;

import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/ai/summary")
public class AdminAiSummaryController {
    private final AiConversationService conversationService;
    private final ActiveGameService activeGames;
    private final AiConversationSummaryRepository summaryRepository;

    public AdminAiSummaryController(AiConversationService conversationService, 
                                     ActiveGameService activeGames,
                                     AiConversationSummaryRepository summaryRepository) {
        this.conversationService = conversationService;
        this.activeGames = activeGames;
        this.summaryRepository = summaryRepository;
    }

    public record SummaryResponse(Long gameSessionId, int seat, String summaryText, Instant updatedAt, int summarizedMessageCount) {}
    public record UpdateSummaryRequest(String summaryText) {}

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(Map.of("message", Objects.toString(error.getReason(), "AI summary request failed.")));
    }

    /**
     * Get the current summary for a specific seat.
     */
    @GetMapping("/{seat}")
    public SummaryResponse getSummary(@PathVariable int seat) {
        Long gameSessionId = activeGames.getActiveGame().getId();
        
        Optional<AiConversationSummary> summaryOpt = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                .filter(AiConversationSummary::isSeatScoped);
        
        if (summaryOpt.isEmpty()) {
            return new SummaryResponse(gameSessionId, seat, "", null, 0);
        }
        
        AiConversationSummary summary = summaryOpt.get();
        return new SummaryResponse(
                summary.getGameSessionId(),
                summary.getSeat(),
                summary.getSummaryText(),
                summary.getUpdatedAt(),
                summary.getSummarizedMessageCount()
        );
    }

    /**
     * Update the summary manually (admin edit).
     */
    @PutMapping("/{seat}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSummary(@PathVariable int seat, @RequestBody UpdateSummaryRequest request) {
        if (request == null || request.summaryText() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "summaryText is required.");
        }
        
        Long gameSessionId = activeGames.getActiveGame().getId();
        conversationService.updateSummary(gameSessionId, seat, request.summaryText());
    }

    /**
     * Force generate a new summary for a specific seat.
     */
    @PostMapping("/{seat}/generate")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void generateSummary(@PathVariable int seat) {
        Long gameSessionId = activeGames.getActiveGame().getId();
        
        // Trigger async summarization
        try {
            conversationService.triggerSummarizationIfNeeded(gameSessionId, seat);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                    "Failed to trigger summary generation: " + e.getMessage());
        }
    }

}