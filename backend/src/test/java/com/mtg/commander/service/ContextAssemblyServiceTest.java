package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.OrchestratorDtos.ConversationItem;
import com.mtg.commander.dto.OrchestratorDtos.RecentEvent;
import com.mtg.commander.model.DecisionHistory;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.DecisionHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContextAssemblyServiceTest {
    @Test
    void includesPublicStateAndOnlyTheDecisionOwnersPrivateInformation() {
        ActiveGameService active = mock(ActiveGameService.class);
        DecisionHistoryRepository history = mock(DecisionHistoryRepository.class);
        AiMemoryService memory = mock(AiMemoryService.class);
        AiConversationService conversation = mock(AiConversationService.class);
        PublicGameEventService events = mock(PublicGameEventService.class);
        GameStateService gameState = mock(GameStateService.class);
        ContextAssemblyService service = new ContextAssemblyService(active, new AiGameInformationService(active, gameState),
                history, memory, conversation, events, new ObjectMapper().findAndRegisterModules(),
                mock(AiLeaseService.class), mock(DiscardDecisionService.class), mock(CommanderReturnService.class),
                mock(LifeActionService.class), mock(CounterActionService.class));

        GameSession game = new GameSession();
        game.setId(1L);
        game.setSlotKey("save");
        PlayerGameState owner = player(2, "Owner", 31);
        PlayerGameState opponent = player(3, "Opponent", 27);
        game.getPlayers().addAll(List.of(owner, opponent));
        game.setCurrentPlayer(opponent);
        when(active.getActiveGame()).thenReturn(game);
        when(events.recent(1L)).thenReturn(List.of(new RecentEvent("Player 3 drew a card",
                "2026-01-01T00:00:00Z", 1, "UPKEEP", "ADMIN")));
        GameCardInstance ownCard = card("My private card", "Instant", "My oracle text");
        ownCard.setManaCostString("{1}{U}");
        ownCard.setPower("2");
        ownCard.setToughness("3");
        owner.getHand().add(ownCard);
        when(gameState.getPlayableCardsOnHand(1L, 2, false, true)).thenReturn(List.of(ownCard));
        GameCardInstance ownForetold = card("My foretold", "Sorcery", "My foretell text");
        ownForetold.setForetold(true);
        owner.getExiled().add(ownForetold);
        GameCardInstance hidden = card("Opponent secret", "Creature", "Hidden text");
        hidden.setForetold(true);
        opponent.getHand().add(card("Opponent hand", "Creature", "Hidden hand text"));
        opponent.getDeck().add(card("Opponent library", "Land", "Hidden library text"));
        opponent.getExiled().add(hidden);
        opponent.getBattlefield().add(hidden);
        GameCardInstance visible = card("Visible creature", "Creature", "Public oracle text");
        visible.setTapped(true);
        visible.getAttachedCards().add(hidden);
        opponent.getBattlefield().add(visible);
        opponent.getGraveyard().add(card("Public graveyard", "Sorcery", "Public graveyard text"));
        opponent.getLands().add(card("Public land", "Land", "Public land text"));
        owner.getLands().add(card("Forest Plains", "Land — Forest Plains", ""));
        owner.getBattlefield().add(card("Mana artifact", "Artifact", "{T}: Add {C}{C}."));
        when(memory.getNote(1L, 2)).thenReturn(new AiMemoryService.Note(1L, 2, "my note", null));
        when(memory.getRecentRevealedInformation(1L, 2)).thenReturn(List.of(
                new AiMemoryService.RevealedInformation(1L, 2, "Reveal source", 3, 5, "HAND", 7L,
                        "Previously revealed", "Observed text", "{U}", "Instant",
                        Instant.parse("2026-01-01T00:00:00Z"))));
        when(conversation.getSummary(1L, 2)).thenReturn("my summary");
        when(conversation.recentConversation(1L, 2)).thenReturn(List.of(
                new ConversationItem("Admin", "Your earlier message", Instant.parse("2026-01-01T00:00:00Z"))));
        DecisionHistory ownHistory = new DecisionHistory();
        ownHistory.setPlayerSeat(2);
        ownHistory.setDecisionReason("My earlier choice");
        ownHistory.setResult("REJECTED");
        ownHistory.setRejectionReason("Target is invalid");
        ownHistory.setResolvedAt(Instant.parse("2026-01-01T00:00:00Z"));
        when(history.findByGameSessionIdAndPlayerSeatOrderByResolvedAtDescIdDesc(1L, 2, PageRequest.of(0, 10)))
                .thenReturn(List.of(ownHistory));

        DecisionView selected = new DecisionView(2L, 1L, 2, "CARD_TRIGGER", "Choose an action",
                "PENDING", null, null, null);
        String prompt = service.assembleContext(selected);
        assertThat(prompt).contains("You are Player 2.", "Active Player: 3", "My private card", "My oracle text",
                "My foretold", "My foretell text", "Visible creature", "Public oracle text",
                "Public graveyard", "Public land", "\"lifePoints\":27", "\"tapped\":true",
                "Player 3: 1 creatures", "My earlier choice", "Target is invalid", "not evidence",
                "Previously revealed", "Observed text", "Historical observations only",
                "Player 3 drew a card", "not independently verified", "Playable Cards (mana estimate, independently assessed): ",
                "\"colouredMana\"", "\"type\":[\"Instant\"]", "\"power\":\"2\"", "Stack Size: Unknown",
                "\"name\":\"Forest Plains\"", "\"mana\":{\"W\":1}", "\"mana\":{\"G\":1}",
                "\"name\":\"Mana artifact\"", "\"mana\":{\"C\":2}",
                "its options are alternatives", "not legal-action checks", "Admin: Your earlier message",
                "Type: CARD_TRIGGER", "Reason: Choose an action");
        assertThat(prompt).doesNotContain("Opponent secret", "Hidden text", "Opponent hand",
                "Hidden hand text", "Opponent library", "Hidden library text");
        String messagePrompt = service.assembleMessage(1L, 2, "What should we do?");
        assertThat(messagePrompt).contains("My private card", "Visible creature", "Target is invalid",
                "\"mana\":{\"C\":2}", "Admin: Your earlier message",
                "Admin: What should we do?");
        assertThat(messagePrompt).doesNotContain("Opponent secret", "Opponent hand", "Opponent library",
                "=== CURRENT DECISION ===");
    }

    @Test
    void rejectsDecisionFromAnotherGame() {
        ActiveGameService active = mock(ActiveGameService.class);
        AiMemoryService memory = mock(AiMemoryService.class);
        ContextAssemblyService service = new ContextAssemblyService(active,
                new AiGameInformationService(active, mock(GameStateService.class)),
                mock(DecisionHistoryRepository.class), memory, mock(AiConversationService.class),
                mock(PublicGameEventService.class), new ObjectMapper(), mock(AiLeaseService.class),
                mock(DiscardDecisionService.class), mock(CommanderReturnService.class), mock(LifeActionService.class),
                mock(CounterActionService.class));
        GameSession game = new GameSession();
        game.setId(1L);
        when(active.getActiveGame()).thenReturn(game);
        DecisionView decision = new DecisionView(1L, 2L, 2, "CARD_TRIGGER", "Choose", "PENDING", null, null, null);
        assertThatThrownBy(() -> service.assembleContext(decision))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        assertThatThrownBy(() -> service.assembleMessage(2L, 2, "Hello"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void reportsUnsupportedManaRulesInsteadOfApplyingMtgEstimates() {
        ActiveGameService active = mock(ActiveGameService.class);
        GameStateService gameState = mock(GameStateService.class);
        AiMemoryService memory = mock(AiMemoryService.class);
        ContextAssemblyService service = new ContextAssemblyService(active,
                new AiGameInformationService(active, gameState), mock(DecisionHistoryRepository.class), memory,
                mock(AiConversationService.class), mock(PublicGameEventService.class), new ObjectMapper(),
                mock(AiLeaseService.class), mock(DiscardDecisionService.class), mock(CommanderReturnService.class),
                mock(LifeActionService.class), mock(CounterActionService.class));
        GameSession game = new GameSession();
        game.setId(1L);
        game.setManaRule("HEARTSTONE");
        game.getPlayers().add(player(2, "Owner", 40));
        when(active.getActiveGame()).thenReturn(game);
        when(memory.getNote(1L, 2)).thenReturn(new AiMemoryService.Note(1L, 2, "", null));

        assertThat(service.assembleMessage(1L, 2, "Choose"))
                .contains("Mana rule: HEARTSTONE", "Playable cards and mana availability: Unknown")
                .doesNotContain("Playable Cards (mana estimate", "Your estimated available mana sources");
        verify(gameState, never()).getPlayableCardsOnHand(1L, 2, false, false);
    }

    private static PlayerGameState player(int seat, String name, int life) {
        PlayerGameState state = new PlayerGameState();
        state.setPlayerId(seat);
        state.setDisplayName(name);
        state.setLifePoints(life);
        return state;
    }

    private static GameCardInstance card(String name, String type, String text) {
        GameCardInstance card = new GameCardInstance();
        card.setName(name);
        card.setTypeLine(type);
        card.setText(text);
        return card;
    }
}
