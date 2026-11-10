package com.mtg.commander.controller;

import com.mtg.commander.service.AccessControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/access")
@CrossOrigin(origins = "http://localhost:4201")
public class AccessController {
    
    @Autowired
    private AccessControlService accessControlService;
    
    // Available endpoints that can be accessed with special permissions
    private static final List<String> AVAILABLE_ENDPOINTS = Arrays.asList(
        "/api/game/player/{playerId}/hand", 
        "/api/game/player/{playerId}/fullHand",
        "/api/game/player/{playerId}/battlefield",
        "/api/game/player/{playerId}/graveyard",
        "/api/game/player/{playerId}/resources"
    );
    
    @GetMapping("/endpoints")
    public ResponseEntity<List<String>> getAvailableEndpoints() {
        return ResponseEntity.ok(AVAILABLE_ENDPOINTS);
    }
    
    @PostMapping("/generate")
    public ResponseEntity<String> generateAccessCode(
            @RequestParam String endpoint,
            @RequestParam int playerId,
            @RequestParam(required = false) String targetPlayerId) {
        
        // Validate endpoint
        if (!AVAILABLE_ENDPOINTS.contains(endpoint)) {
            return ResponseEntity.badRequest().body("Invalid endpoint");
        }
        
        // Generate access code
        String code = accessControlService.generateAccessCode(endpoint, playerId, targetPlayerId);
        return ResponseEntity.ok(code);
    }
    
    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateAccessCode(@RequestParam String code) {
        boolean valid = accessControlService.validateAccessCode(code) != null;
        return ResponseEntity.ok(valid);
    }
}