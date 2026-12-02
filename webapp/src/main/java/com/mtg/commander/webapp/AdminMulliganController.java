package com.mtg.commander.webapp;

import com.mtg.commander.service.AiMulliganService;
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
@RequestMapping("/api/admin/ai/mulligans")
public class AdminMulliganController {
    private final AiMulliganService mulligans;

    public AdminMulliganController(AiMulliganService mulligans) {
        this.mulligans = mulligans;
    }

    public record Decision(Boolean approve) {}

    @GetMapping
    public List<AiMulliganService.Status> list() {
        return mulligans.list();
    }

    @PostMapping("/{seat}/decision")
    public AiMulliganService.Status decide(@PathVariable int seat, @RequestBody Decision body) {
        if (body.approve() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approve is required.");
        }
        return mulligans.decide(seat, body.approve());
    }
}
