package com.mtg.commander.controller;

import com.mtg.commander.service.AiAdminQueueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/ai")
public class AdminAiController {

    private final AiAdminQueueService queueService;

    public AdminAiController(AiAdminQueueService queueService) {
        this.queueService = queueService;
    }

    @DeleteMapping("/queue")
    public ResponseEntity<Void> deleteAllQueueItems() {
        queueService.deleteAll();
        return ResponseEntity.ok().build();
    }
}