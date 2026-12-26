package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.OrchestratorDtos;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/player/decisions")
public class PlayerDecisionController {
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final HumanDecisionController decisions;

    public PlayerDecisionController(SeatAccessService access, PlayerSeatService seats,
                                    HumanDecisionController decisions) {
        this.access = access;
        this.seats = seats;
        this.decisions = decisions;
    }

    public record StructuredResponse(int seat, String slotKey, String response) { }
    public record Reply(int seat, String slotKey, String message, Integer optionNumber) { }

    @GetMapping
    public List<OrchestratorDtos.DecisionView> pending(@RequestParam int seat, @RequestParam String slotKey) {
        requireSeat(seat);
        return decisions.pendingForSeat(seat, slotKey).stream()
                .filter(item -> DecisionQueueItem.STATUS_WAITING.equals(item.status())
                        && item.messageQueueItemId() != null && !item.actionProposal())
                .toList();
    }

    @PostMapping("/{decisionId}/respond")
    public void respond(@PathVariable long decisionId, @RequestBody(required = false) StructuredResponse body) {
        if (body == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A response is required.");
        }
        requireSeat(body.seat());
        decisions.respondStructured(body.seat(), decisionId, body.slotKey(), body.response());
    }

    @PostMapping("/{decisionId}/reply")
        public void reply(@PathVariable long decisionId, @RequestBody(required = false) Reply body) {
            if (body == null || body.message() == null || body.message().isBlank() || body.message().length() > 4000) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A message of at most 4000 characters is required.");
            }
            requireSeat(body.seat());
            OrchestratorDtos.DecisionView decision = decisions.pendingForSeat(body.seat(), body.slotKey()).stream()
                    .filter(item -> item.id() == decisionId && DecisionQueueItem.STATUS_WAITING.equals(item.status())
                            && item.messageQueueItemId() != null && !item.actionProposal())
                    .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Decision not found."));
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode response = mapper.createObjectNode();
            response.put("message", body.message());
            ArrayNode actions = response.putArray("actions");
            if (DecisionQueueItem.TYPE_CHOICE.equals(decision.decisionType())) {
                List<OrchestratorDtos.ChoiceOption> options = decision.choiceOptions();
                if (body.optionNumber() == null || body.optionNumber() < 1 || body.optionNumber() > options.size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid option number is required.");
                }
                OrchestratorDtos.ChoiceOption option = options.get(body.optionNumber() - 1);
                ObjectNode selected = actions.addObject();
                selected.put("type", "CHOOSE_OPTION");
                selected.putObject("data").put("optionNumber", body.optionNumber()).put("reasoning", body.message());
                ObjectNode action = actions.addObject();
                ObjectNode data = action.putObject("data");
                switch (option.kind()) {
                    case "DRAW", "SCRY", "SURVEIL" -> {
                        action.put("type", option.kind() + "_REQUEST");
                        data.put("targetSeat", body.seat()).put("amount", option.amount())
                                .put("sourceCardName", "Administrator choice").put("reason", "Selected option " + body.optionNumber());
                    }
                    case "TOKENS", "TREASURE" -> {
                        action.put("type", "CREATE_TOKENS");
                        ObjectNode token = data.putObject("token");
                        token.put("playerSeatId", body.seat()).putNull("copySourceInstanceId");
                        token.put("legendary", false).put("name", option.name()).put("power", option.power())
                                .put("toughness", option.toughness()).put("temporary", false).put("quantity", option.amount());
                        token.set("colours", mapper.valueToTree(option.colours()));
                        token.set("keywords", mapper.valueToTree(option.keywords()));
                        token.set("types", mapper.valueToTree(option.types()));
                        data.put("reasoning", body.message());
                    }
                    default -> throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                            "This choice needs additional target or search details.");
                }
            } else if (body.optionNumber() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This decision does not offer options.");
            }
            decisions.respondStructured(body.seat(), decisionId, body.slotKey(), response.toString());
        }
    private void requireSeat(int seat) {
        Integer authenticatedSeat = access.authenticatedPlayerSeat();
        boolean admin = access.authenticatedAsHumanAdmin();
        if (!admin && (authenticatedSeat == null || authenticatedSeat != seat)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Log in as the target player or as an administrator.");
        }
        if (admin && !seats.adminControlledSeats().contains(seat)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The administrator does not control this seat.");
        }
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human()
                && (admin || entry.pinEnabled()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }
}
