package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.service.AiAdminQueueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/ai/queue")
public class AdminAiQueueController {
    private final AiAdminQueueService queue;

    public AdminAiQueueController(AiAdminQueueService queue) {
        this.queue = queue;
    }

    @GetMapping
    public AiAdminQueueDtos.Queue list() {
        return queue.list();
    }

    @PostMapping("/{id}/acknowledge")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void acknowledge(@PathVariable long id) {
        queue.acknowledge(id);
    }

    @PostMapping("/{id}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public AiAdminQueueDtos.Reply reply(@PathVariable long id,
                                        @RequestBody(required = false) AiAdminQueueDtos.ReplyBody body) {
        return queue.reply(id, body);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAll() {
        queue.deleteAll();
    }
}
