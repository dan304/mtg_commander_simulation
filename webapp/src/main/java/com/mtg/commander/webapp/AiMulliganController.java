package com.mtg.commander.webapp;

import com.mtg.commander.service.AiMulliganService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/v1/me/mulligan")
public class AiMulliganController {
    private final AiMulliganService mulligans;
    private final PlayerSeatService seats;

    public AiMulliganController(AiMulliganService mulligans, PlayerSeatService seats) {
        this.mulligans = mulligans;
        this.seats = seats;
    }

    public record BottomCards(List<Long> cardIds) {}

    @GetMapping
    public AiMulliganService.Status status(@RequestHeader(value = "X-Api-Key", required = false) String key) {
        return mulligans.status(requireSeat(key));
    }

    @PostMapping
    public AiMulliganService.Result request(@RequestHeader(value = "X-Api-Key", required = false) String key) {
        return mulligans.requestOrDraw(requireSeat(key));
    }

    @PostMapping("/bottom")
    public AiMulliganService.Result bottom(@RequestHeader(value = "X-Api-Key", required = false) String key,
                                            @RequestBody BottomCards body) {
        return mulligans.bottom(requireSeat(key), body.cardIds());
    }

    private int requireSeat(String key) {
        return seats.findSeatByApiKey(key).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }
}
