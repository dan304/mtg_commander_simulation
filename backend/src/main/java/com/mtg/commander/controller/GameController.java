package com.mtg.commander.controller;

import com.mtg.commander.model.Card;
import com.mtg.commander.service.AccessControlService;
import com.mtg.commander.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:4201")
public class GameController {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private AccessControlService accessControlService;
    
    // READ endpoints - These are accessible to all (including AI players)
    @GetMapping("/read/players/{playerId}/battlefield")
    public ResponseEntity<List<Card>> getPlayerBattlefield(@PathVariable int playerId) {
        // Return battlefield cards for a player
        return ResponseEntity.ok(List.of()); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/graveyard")
    public ResponseEntity<List<Card>> getPlayerGraveyard(@PathVariable int playerId) {
        // Return graveyard cards for a player
        return ResponseEntity.ok(List.of()); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/resources")
    public ResponseEntity<String> getPlayerResources(@PathVariable int playerId) {
        // Return player resources info
        return ResponseEntity.ok("Resources info"); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/life")
    public ResponseEntity<Integer> getPlayerLife(@PathVariable int playerId) {
        // Return player life points
        return ResponseEntity.ok(40); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/hand-size")
    public ResponseEntity<Integer> getPlayerHandSize(@PathVariable int playerId) {
        // Return player hand size
        return ResponseEntity.ok(7); // Dummy value
    }
    
    @GetMapping("/read/phase")
    public ResponseEntity<String> getCurrentPhase() {
        // Return current game phase
        return ResponseEntity.ok("Draw"); // Dummy value
    }
    
    // Specific read endpoints for battlefield cards
    @GetMapping("/read/players/{playerId}/battlefield/getAllCreatures")
    public ResponseEntity<List<Card>> getAllCreatures(@PathVariable int playerId) {
        return ResponseEntity.ok(List.of()); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/battlefield/getAllArtifacts")
    public ResponseEntity<List<Card>> getAllArtifacts(@PathVariable int playerId) {
        return ResponseEntity.ok(List.of()); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/battlefield/get/{cardid}")
    public ResponseEntity<Card> getBattlefieldCard(@PathVariable int playerId, @PathVariable String cardid) {
        return ResponseEntity.ok(new Card()); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/resources/getManaAvailable")
    public ResponseEntity<String> getManaAvailable(@PathVariable int playerId) {
        return ResponseEntity.ok("Mana info"); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/resources/getLandsTapped")
    public ResponseEntity<Integer> getLandsTapped(@PathVariable int playerId) {
        return ResponseEntity.ok(0); // Dummy value
    }
    
    @GetMapping("/read/players/{playerId}/resources/getTreasuretokensAvailable")
    public ResponseEntity<Integer> getTreasureTokensAvailable(@PathVariable int playerId) {
        return ResponseEntity.ok(0); // Dummy value
    }
    
    // READ endpoints for hand (require access code)
    @GetMapping("/read/players/{playerId}/hand/getFullHand")
    public ResponseEntity<List<Card>> getFullHand(
            @PathVariable int playerId,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok(List.of()); // Dummy value
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/hand/getFullHand", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/hand/getFullHand", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    @GetMapping("/read/players/{playerId}/hand/getOneCardRandom")
    public ResponseEntity<Card> getOneCardRandom(
            @PathVariable int playerId,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok(new Card()); // Dummy value
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/hand/getOneCardRandom", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/hand/getOneCardRandom", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    @GetMapping("/read/players/{playerId}/deck/scry/{number}")
    public ResponseEntity<Card> scry(
            @PathVariable int playerId,
            @PathVariable int number,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok(new Card()); // Dummy value
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/deck/scry/{number}", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/read/players/{playerId}/deck/scry/{number}", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    // EDIT endpoints - These should be restricted to human player only
    @PostMapping("/edit/players/{playerId}/battlefield/removeTargetCard")
    public ResponseEntity<String> removeTargetCard(
            @PathVariable int playerId,
            @RequestBody String cardName) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card removed from battlefield");
    }
    
    @PostMapping("/edit/players/{playerId}/battlefield/exileTargetCard")
    public ResponseEntity<String> exileTargetCard(
            @PathVariable int playerId,
            @RequestBody String cardName) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card exiled from battlefield");
    }
    
    @PostMapping("/edit/players/{playerId}/battlefield/removeAll")
    public ResponseEntity<String> removeAllCards(
            @PathVariable int playerId) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("All cards removed from battlefield");
    }
    
    @PostMapping("/edit/players/{playerId}/graveyard/returntoHand")
    public ResponseEntity<String> returnToHand(
            @PathVariable int playerId,
            @RequestBody String cardName) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card returned to hand");
    }
    
    @PostMapping("/edit/players/{playerId}/graveyard/returnToBattlefield")
    public ResponseEntity<String> returnToBattlefield(
            @PathVariable int playerId,
            @RequestBody String cardName) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card returned to battlefield");
    }
    
    @PostMapping("/edit/players/{playerId}/graveyard/exile")
    public ResponseEntity<String> exileFromGraveyard(
            @PathVariable int playerId,
            @RequestBody String cardName) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card exiled from graveyard");
    }
    
    @PostMapping("/edit/players/{playerId}/hand/addCard")
    public ResponseEntity<String> addCardToHand(
            @PathVariable int playerId,
            @RequestParam String cardid) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card added to hand");
    }
    
    @PostMapping("/edit/players/{playerId}/hand/removeCard")
    public ResponseEntity<String> removeCardFromHand(
            @PathVariable int playerId,
            @RequestParam String cardid) {
        // This endpoint should only be callable by human player
        return ResponseEntity.ok("Card removed from hand");
    }
    
    // Special edit endpoints that require access codes
    @PostMapping("/edit/players/{playerId}/deck/search")
    public ResponseEntity<String> searchDeck(
            @PathVariable int playerId,
            @RequestBody String cardName,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok("Card found and added to hand");
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/search", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/search", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    @PostMapping("/edit/players/{playerId}/deck/mill/{number}")
    public ResponseEntity<String> millDeck(
            @PathVariable int playerId,
            @PathVariable int number,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok("Cards milled from deck");
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/mill/{number}", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/mill/{number}", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    @PostMapping("/edit/players/{playerId}/deck/draw/{number}")
    public ResponseEntity<String> drawFromDeck(
            @PathVariable int playerId,
            @PathVariable int number,
            @RequestHeader(value = "Access-Code", required = false) String accessCode) {
        if (accessCode != null && !accessCode.isEmpty()) {
            // Validate access code
            if (accessControlService.validateAccessCode(accessCode) != null) {
                // Mark as used after successful access
                accessControlService.markAsUsed(accessCode);
                return ResponseEntity.ok("Cards drawn from deck");
            } else {
                // Log unauthorized attempt
                accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/draw/{number}", "AI");
                return ResponseEntity.status(403).build();
            }
        } else {
            // No access code provided - deny access
            accessControlService.logUnauthorizedAttempt("/api/game/edit/players/{playerId}/deck/draw/{number}", "AI");
            return ResponseEntity.status(403).build();
        }
    }
    
    @PostMapping("/edit/players/{playerId}/deck/drawForTurn")
    public ResponseEntity<String> drawForTurn(
            @PathVariable int playerId) {
        // This endpoint should be automatically accessible for each player during their turn
        // Implementation would need to track turn state and allow access only during appropriate phases
        return ResponseEntity.ok("Card drawn for turn");
    }
    
    @PostMapping("/player/{playerId}/plan-turn")
    public ResponseEntity<String> planTurn(
            @PathVariable int playerId, 
            @RequestBody PlanTurnRequest request) {
        // This is the only endpoint AI players should be able to write to
        // Human player can post planned moves for AI to see
        return ResponseEntity.ok("Turn planned successfully");
    }
    
    // Inner class for plan turn request
    public static class PlanTurnRequest {
        private String phase;
        private String actionPlan;
        private List<String> intendedActions;
        
        // Getters and setters
        public String getPhase() { return phase; }
        public void setPhase(String phase) { this.phase = phase; }
        
        public String getActionPlan() { return actionPlan; }
        public void setActionPlan(String actionPlan) { this.actionPlan = actionPlan; }
        
        public List<String> getIntendedActions() { return intendedActions; }
        public void setIntendedActions(List<String> intendedActions) { this.intendedActions = intendedActions; }
    }
}