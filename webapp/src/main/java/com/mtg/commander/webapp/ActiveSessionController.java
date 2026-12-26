package com.mtg.commander.webapp;

import com.mtg.commander.service.ActiveSessionEvents;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.function.Consumer;

@RestController
public class ActiveSessionController {
    private final ActiveSessionEvents events;

    public ActiveSessionController(ActiveSessionEvents events) {
        this.events = events;
    }

    @GetMapping(value = "/api/game/session-events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        Consumer<ActiveSessionEvents.State> listener = state -> {
            try {
                emitter.send(SseEmitter.event().name("session").data(state));
            } catch (IOException | IllegalStateException exception) {
                emitter.completeWithError(exception);
            }
        };
        emitter.onCompletion(() -> events.unsubscribe(listener));
        emitter.onTimeout(() -> {
            events.unsubscribe(listener);
            emitter.complete();
        });
        emitter.onError(error -> events.unsubscribe(listener));
        events.subscribe(listener);
        return emitter;
    }
}
