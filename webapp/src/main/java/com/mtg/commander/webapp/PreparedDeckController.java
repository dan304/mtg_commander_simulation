package com.mtg.commander.webapp;

import com.mtg.commander.dto.PreparedDeckDetailsDto;
import com.mtg.commander.dto.PreparedDeckSummaryDto;
import com.mtg.commander.dto.PreparedDeckUpdateDto;
import com.mtg.commander.dto.PreparedDeckUsageDto;
import com.mtg.commander.service.PreparedDeckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prepared-decks")
@CrossOrigin(origins = "http://localhost:4201")
public class PreparedDeckController {
    private final PreparedDeckService service;

    public PreparedDeckController(PreparedDeckService service) {
        this.service = service;
    }

    @GetMapping
    public List<PreparedDeckSummaryDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PreparedDeckDetailsDto findDetails(@PathVariable Long id) {
        return service.findDetails(id);
    }

    @GetMapping("/{id}/usage")
    public PreparedDeckUsageDto findUsage(@PathVariable Long id) {
        return service.findUsage(id);
    }

    @PutMapping("/{id}")
    public PreparedDeckDetailsDto updateDetails(
            @PathVariable Long id,
            @RequestBody PreparedDeckUpdateDto request) {
        return service.updateDetails(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteDeck(id);
        return ResponseEntity.noContent().build();
    }
}
