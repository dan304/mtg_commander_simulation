package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Human player endpoint to fetch admin messages using API key authentication. */
@RestController
@RequestMapping("/api/ai/v1/me/messages")
public class AiHumanMessageController {
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final AiAdminQueueItemRepository items;

    public AiHumanMessageController(ActiveGameService activeGames, PlayerSeatService seats,
                                    AiAdminQueueItemRepository items) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.items = items;
    }

    /*
    * this one is for the humans, they will use this endpoint later to read messages that the admin sent them - 
    * Later TODO: connection with orchestrator, and popup event in bottom right of card detail view for that human player, maybe? 
    * should later on work for humans that connected to this webapp from a second PC, they might need a sort of push notification via Event to know that they have a new message
     */
    @GetMapping("/from-admin")
    public List<AiAdminQueueDtos.Reply> listMessagesFromAdmin(
            @RequestHeader(value = "X-Api-Key", required = false) String key) {
        int seat = requireSeat(key);
        GameSession game = activeGames.getActiveGame();
        
        // Fetch all COMPLETED messages for this player's seat from the current game
        List<AiAdminQueueItem> queueItems = items.findByGameSessionIdAndSenderSeatAndStatusOrderByCreatedAtDesc(
                game.getId(), seat, AiAdminQueueItem.STATUS_COMPLETED);
        
        return queueItems.stream()
                .map(this::toReply)
                .toList();
    }

    private int requireSeat(String key) {
        return seats.findSeatByApiKey(key).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }

    private AiAdminQueueDtos.Reply toReply(AiAdminQueueItem item) {
        // Extract message from the move comment (since we store admin messages there)
        String message = item.getMove() != null ? item.getMove().comment() : "";
        return new AiAdminQueueDtos.Reply(
                item.getId(),
                List.of(item.getSenderSeat()), // recipient is the target seat
                message,
                item.getCreatedAt()
        );
    }
}