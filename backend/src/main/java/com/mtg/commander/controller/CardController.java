package com.mtg.commander.controller;

import com.mtg.commander.model.Card;
import com.mtg.commander.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@CrossOrigin(origins = "http://localhost:4201") // Allow frontend access
public class CardController {
    
    @Autowired
    private CardService cardService;
    
    @GetMapping
    public List<Card> getAllCards() {
        return cardService.getAllCards();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Card> getCardById(@PathVariable Long id) {
        Card card = cardService.getCardById(id);
        if (card != null) {
            return ResponseEntity.ok(card);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}