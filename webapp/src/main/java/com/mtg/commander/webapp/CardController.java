package com.mtg.commander.webapp;

import com.mtg.commander.model.Card;
import com.mtg.commander.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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
        Optional<Card> card = cardService.getCardById(id);
        return card.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}