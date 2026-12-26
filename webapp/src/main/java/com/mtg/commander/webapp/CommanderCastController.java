package com.mtg.commander.webapp;

import com.mtg.commander.dto.OrchestratorDtos.ActionProposalResponse;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CommanderCastController {
    public record Cast(String slotKey, long gameVersion, String interactionKey, int seat, long cardInstanceId) {}
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final ActiveGameService games;
    private final ActionProposalService actions;
    private final EntityManager entityManager;

    public CommanderCastController(SeatAccessService access, PlayerSeatService seats, ActiveGameService games,
            ActionProposalService actions, EntityManager entityManager) {
        this.access = access;
        this.seats = seats;
        this.games = games;
        this.actions = actions;
        this.entityManager = entityManager;
    }

    @PostMapping("/api/player/commander-casts")
    @Transactional
    public ActionProposalResponse cast(@RequestBody Cast request, HttpServletRequest servletRequest) {
        if (request == null || request.cardInstanceId() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A persisted commander is required.");
        }
        access.authorizeSeat(request.seat(), "cast this commander");
        boolean admin = access.authenticatedAsHumanAdmin();
        seats.validateInteractionSeat(request.seat(), admin);
        GameSession game = games.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        games.validateInteractionKey(game, request.interactionKey());
        if (!game.getSlotKey().equals(request.slotKey()) || game.getVersion() != request.gameVersion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game changed. Reload before casting.");
        }
        ActionProposalResponse proposal = actions.proposeCastSpell(request.seat(),
                new ProposeCastSpellRequest(null, null, "Human command-zone cast", request.cardInstanceId(), "COMMAND_ZONE"));
        HttpSession session = servletRequest.getSession(false);
        boolean shared = !admin && access.authenticatedPlayerSeat() == null && !seats.hasProtectedSeats();
        boolean skip = admin && seats.adminControlledSeats().contains(request.seat()) && session != null
                && Boolean.TRUE.equals(session.getAttribute(AdminControlController.SKIP_APPROVAL));
        if (shared || skip) {
            actions.approveActionProposal(proposal.decisionId());
            return new ActionProposalResponse(proposal.decisionId(), "COMPLETED", "Commander cast.", proposal.createdAt());
        }
        return proposal;
    }
}
