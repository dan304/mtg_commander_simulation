package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.repository.PlayerGameStateRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContextAssemblyServiceTest {
    @Test
    void usesDecisionOwnersIdentityAndOnlyTheirPrivateHand() {
        ActiveGameService active = mock(ActiveGameService.class);
        PlayerGameStateRepository states = mock(PlayerGameStateRepository.class);
        AiMemoryService memory = mock(AiMemoryService.class);
        AiConversationService conversation = mock(AiConversationService.class);
        ContextAssemblyService service = new ContextAssemblyService(active, states, memory, conversation);

        GameSession game = new GameSession();
        game.setId(1L);
        game.setSlotKey("save");
        PlayerGameState turnPlayer = mock(PlayerGameState.class);
        when(turnPlayer.getPlayerId()).thenReturn(1);
        game.setCurrentPlayer(turnPlayer);
        when(active.getActiveGame()).thenReturn(game);

        PlayerGameState owner = mock(PlayerGameState.class);
        PlayerGameState opponent = mock(PlayerGameState.class);
        when(owner.getId()).thenReturn(2L);
        when(owner.getPlayerId()).thenReturn(2);
        when(opponent.getId()).thenReturn(3L);
        when(opponent.getPlayerId()).thenReturn(3);
        GameCardInstance ownCard = new GameCardInstance();
        ownCard.setName("My private card");
        GameCardInstance secret = new GameCardInstance();
        secret.setName("Opponent secret");
        secret.setTypeLine("Creature");
        secret.setFaceDown(true);
        when(owner.getHand()).thenReturn(List.of(ownCard));
        when(opponent.getHand()).thenReturn(List.of(secret));
        when(opponent.getBattlefield()).thenReturn(List.of(secret));
        when(states.findByGameSession_SlotKeyOrderBySeat("save")).thenReturn(List.of(owner, opponent));
        when(states.findById(2L)).thenReturn(Optional.of(owner));
        when(states.findById(3L)).thenReturn(Optional.of(opponent));
        when(memory.getNote(2)).thenReturn(new AiMemoryService.Note(1L, 2, "my note", null));
        when(conversation.getSummary(1L, 2)).thenReturn("my summary");

        DecisionView selected = new DecisionView(2L, 1L, 2, "CARD_TRIGGER", "Choose an action",
                "PENDING", null, null, null);
        String prompt = service.assembleContext(selected);
        assertThat(prompt).contains("You are Player 2.", "Active Player: 1", "My private card",
                "Player 3: 0 creatures", "Playable Cards: Unknown", "Stack Size: Unknown",
                "Type: CARD_TRIGGER", "Reason: Choose an action");
        assertThat(prompt).doesNotContain("Opponent secret");
    }
}
