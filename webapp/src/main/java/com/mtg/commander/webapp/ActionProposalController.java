package com.mtg.commander.webapp;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST controller for action proposals from AI players.
 * Actions are proposed but require admin approval before execution.
 */
@RestController
@RequestMapping({"/api/actions", "/api/admin/actions"})
public class ActionProposalController {

    private final ActionProposalService actionProposalService;
    private final PlayerSeatService seats;

    public ActionProposalController(ActionProposalService actionProposalService, PlayerSeatService seats) {
        this.actionProposalService = actionProposalService;
        this.seats = seats;
    }

    /**
     * Propose casting a spell.
     */
    @PostMapping("/request-cast-spell")
    public ResponseEntity<ActionProposalResponse> proposeCastSpell(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody ProposeCastSpellRequest request) {
        
        int playerSeat = resolveSeatFromApiKey(apiKey);
        
        ActionProposalResponse response = actionProposalService.proposeCastSpell(playerSeat, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Propose an attack.
     */
    @PostMapping("/request-attack")
    public ResponseEntity<ActionProposalResponse> proposeAttack(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody ProposeAttackRequest request) {
        
        int playerSeat = resolveSeatFromApiKey(apiKey);
        
        ActionProposalResponse response = actionProposalService.proposeAttack(playerSeat, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Propose advancing to the next phase.
     */
    @PostMapping("/request-phase-advance")
    public ResponseEntity<ActionProposalResponse> proposePhaseAdvance(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody ProposePhaseAdvanceRequest request) {
        
        int playerSeat = resolveSeatFromApiKey(apiKey);
        
        ActionProposalResponse response = actionProposalService.proposePhaseAdvance(playerSeat, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Propose a choice (e.g., land from Path to Exile).
     */
    @PostMapping("/request-choice")
    public ResponseEntity<ActionProposalResponse> proposeChoice(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody ProposeChoiceRequest request) {
        
        int playerSeat = resolveSeatFromApiKey(apiKey);
        
        ActionProposalResponse response = actionProposalService.proposeChoice(playerSeat, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/request-tokens")
    public ResponseEntity<ActionProposalResponse> proposeTokens(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody ProposeTokenRequest request) {
        ActionProposalResponse response = actionProposalService.proposeTokens(resolveSeatFromApiKey(apiKey), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Approve an action proposal (admin only).
     */
    @PostMapping("/proposals/{id}/approve")
    public ResponseEntity<Void> approveProposal(@PathVariable long id) {
        actionProposalService.approveActionProposal(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Reject an action proposal (admin only).
     */
    @PostMapping("/proposals/{id}/reject")
    public ResponseEntity<Void> rejectProposal(
            @PathVariable long id,
            @RequestParam String reason) {
        actionProposalService.rejectActionProposal(id, reason);
        return ResponseEntity.noContent().build();
    }

    private int resolveSeatFromApiKey(String apiKey) {
        int seat = seats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "A valid player identity is required."));
        boolean aiControlled = seats.listSeats().stream()
                .anyMatch(entry -> entry.seat() == seat && !entry.human());
        if (!aiControlled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Action proposals require an AI-controlled player seat.");
        }
        return seat;
    }
}