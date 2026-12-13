package com.mtg.commander.webapp;

import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiConversationService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminAiSummaryControllerTest {
    @Test
    void doesNotShowUnverifiedLegacySummaryInEditor() {
        ActiveGameService active = mock(ActiveGameService.class);
        AiConversationSummaryRepository summaries = mock(AiConversationSummaryRepository.class);
        AdminAiSummaryController controller = new AdminAiSummaryController(
                mock(AiConversationService.class), active, summaries);
        GameSession game = new GameSession();
        game.setId(7L);
        AiConversationSummary summary = new AiConversationSummary();
        summary.setGameSessionId(7L);
        summary.setSeat(2);
        summary.setSummaryText("Legacy private data");
        when(active.getActiveGame()).thenReturn(game);
        when(summaries.findByGameSessionIdAndSeat(7L, 2)).thenReturn(Optional.of(summary));

        assertThat(controller.getSummary(2).summaryText()).isEmpty();
        summary.setSeatScoped(true);
        assertThat(controller.getSummary(2).summaryText()).isEqualTo("Legacy private data");
    }
}
