package com.mtg.commander.webapp;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.service.DecisionRoutingService;
import com.mtg.commander.service.OrchestratorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for orchestrator decision queue management.
 * Handles creating, routing, and resolving decisions.
 */
@RestController
@RequestMapping({"/api/orchestrator", "/api/admin/orchestrator"})
public class OrchestratorController {

    private final OrchestratorService orchestratorService;
    private final DecisionRoutingService decisionRoutingService;

    public OrchestratorController(OrchestratorService orchestratorService,
                                  DecisionRoutingService decisionRoutingService) {
        this.orchestratorService = orchestratorService;
        this.decisionRoutingService = decisionRoutingService;
    }

    /**
     * Create a new decision request (admin only).
     */
    @PostMapping("/decisions")
    public ResponseEntity<CreateDecisionResponse> createDecision(
            @RequestBody CreateDecisionRequest request,
            @RequestParam(required = false) String slotKey) {
        CreateDecisionResponse response = orchestratorService.createDecision(request, slotKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all pending decisions for the active game.
     */
    @GetMapping("/decisions/pending")
    public ResponseEntity<List<DecisionView>> getAllPendingDecisions(
            @RequestParam(required = false) String slotKey) {
        List<DecisionView> decisions = orchestratorService.getAllPendingDecisions(slotKey);
        return ResponseEntity.ok(decisions);
    }

    /**
     * Get pending decisions for a specific player.
     */
    @GetMapping("/decisions/player/{seat}")
    public ResponseEntity<List<DecisionView>> getPlayerDecisions(@PathVariable int seat) {
        List<DecisionView> decisions = orchestratorService.getPendingDecisions(seat);
        return ResponseEntity.ok(decisions);
    }

    /**
     * Get the next pending decision for a player.
     */
    @GetMapping("/decisions/player/{seat}/next")
    public ResponseEntity<DecisionView> getNextPlayerDecision(@PathVariable int seat) {
        DecisionView decision = orchestratorService.getNextPendingDecision(seat);
        if (decision == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(decision);
    }

    /**
     * Resolve a decision (approve/reject/timeout) - admin only.
     */
    @PostMapping("/decisions/{id}/resolve")
    public ResponseEntity<Void> resolveDecision(
            @PathVariable long id,
            @RequestBody ResolveDecisionRequest request) {
        orchestratorService.resolveDecision(id, request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Route a decision to the appropriate controller (human or AI).
     */
    @PostMapping("/decisions/{id}/route")
    public ResponseEntity<Void> routeDecision(@PathVariable long id) {
        decisionRoutingService.routeDecision(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get decision history for a game session.
     */
    @GetMapping("/history/{gameSessionId}")
    public ResponseEntity<List<DecisionHistoryView>> getDecisionHistory(
            @PathVariable Long gameSessionId) {
        List<DecisionHistoryView> history = orchestratorService.getDecisionHistory(gameSessionId);
        return ResponseEntity.ok(history);
    }

    /**
     * Get recent decision history for a specific player.
     */
    @GetMapping("/history/player/{seat}")
    public ResponseEntity<List<DecisionHistoryView>> getPlayerDecisionHistory(
            @PathVariable int seat,
            @RequestParam(defaultValue = "10") int limit) {
        List<DecisionHistoryView> history = orchestratorService.getPlayerDecisionHistory(seat, limit);
        return ResponseEntity.ok(history);
    }

    /**
     * Check if a player has pending decisions.
     */
    @GetMapping("/decisions/player/{seat}/has-pending")
    public ResponseEntity<Boolean> hasPendingDecisions(@PathVariable int seat) {
        boolean hasPending = decisionRoutingService.hasPendingDecisions(seat);
        return ResponseEntity.ok(hasPending);
    }
}