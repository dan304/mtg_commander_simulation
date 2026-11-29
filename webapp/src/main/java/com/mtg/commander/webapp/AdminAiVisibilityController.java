package com.mtg.commander.webapp;

import com.mtg.commander.service.AiVisibilityService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ai/visibility-grants")
public class AdminAiVisibilityController {
    private final AiVisibilityService visibility;

    public AdminAiVisibilityController(AiVisibilityService visibility) {
        this.visibility = visibility;
    }

    public record GrantBody(Integer viewerSeat, Integer targetSeat, Long sourcePermanentInstanceId,
                            Integer maxTopCards) {
    }

    @GetMapping
    public List<AiVisibilityService.GrantView> list() {
        return visibility.list();
    }

    @PostMapping
    public AiVisibilityService.GrantView create(@RequestBody GrantBody body) {
        if (body == null || body.viewerSeat() == null || body.targetSeat() == null
                || body.sourcePermanentInstanceId() == null || body.maxTopCards() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All grant fields are required.");
        }
        return visibility.create(new AiVisibilityService.GrantDefinition(body.viewerSeat(), body.targetSeat(),
                body.sourcePermanentInstanceId(), body.maxTopCards()));
    }

    @PostMapping("/{id}/revoke")
    public AiVisibilityService.GrantView revoke(@PathVariable long id) {
        return visibility.revoke(id);
    }
}
