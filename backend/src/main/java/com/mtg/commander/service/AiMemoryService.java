package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.AiPrivateNote;
import com.mtg.commander.model.AiRevealedObservation;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiPrivateNoteRepository;
import com.mtg.commander.repository.AiRevealedObservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class AiMemoryService {
    public static final int MAX_NOTE_LENGTH = 4096;
    public static final int OUTDATED_AFTER_TURNS = 4;

    private final ActiveGameService activeGameService;
    private final AiPrivateNoteRepository notes;
    private final AiRevealedObservationRepository observations;
    private final Clock clock;

    public AiMemoryService(ActiveGameService activeGameService, AiPrivateNoteRepository notes,
                           AiRevealedObservationRepository observations, Clock clock) {
        this.activeGameService = activeGameService;
        this.notes = notes;
        this.observations = observations;
        this.clock = clock;
    }

    public record Note(Long gameSessionId, int seat, String content, Instant updatedAt) {
    }

    public record RevealedInformation(Long gameSessionId, int recipientSeat, String sourceCardName,
                                      int targetSeat, int turnNumber, String zone, Long cardInstanceId,
                                      String cardName, String cardText, String manaCost, String typeLine,
                                      Instant observedAt, boolean outdated) {
        public RevealedInformation(Long gameSessionId, int recipientSeat, String sourceCardName,
                                   int targetSeat, int turnNumber, String zone, Long cardInstanceId,
                                   String cardName, String cardText, String manaCost, String typeLine,
                                   Instant observedAt) {
            this(gameSessionId, recipientSeat, sourceCardName, targetSeat, turnNumber, zone, cardInstanceId,
                    cardName, cardText, manaCost, typeLine, observedAt, false);
        }
    }

    @Transactional(readOnly = true)
    public Note getNote(int seat) {
        GameSession game = activeGameService.getActiveGame();
        return getNote(game.getId(), seat);
    }

    @Transactional(readOnly = true)
    public Note getNote(long gameId, int seat) {
        return notes.findByGameSessionIdAndSeat(gameId, seat)
                .map(AiMemoryService::toNote)
                .orElse(new Note(gameId, seat, "", null));
    }

    @Transactional
    public Note putNote(int seat, String content) {
        if (content == null || content.length() > MAX_NOTE_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Note content is required and must be at most " + MAX_NOTE_LENGTH + " characters.");
        }
        GameSession game = activeGameService.getActiveGame();
        AiPrivateNote note = notes.findByGameSessionIdAndSeat(game.getId(), seat).orElseGet(AiPrivateNote::new);
        note.setGameSessionId(game.getId());
        note.setSeat(seat);
        note.setContent(content);
        note.setUpdatedAt(clock.instant());
        return toNote(notes.save(note));
    }

    @Transactional(readOnly = true)
    public List<RevealedInformation> getRevealedInformation(int seat) {
        GameSession game = activeGameService.getActiveGame();
        return observations.findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(game.getId(), seat).stream()
                .map(AiMemoryService::toRevealedInformation)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RevealedInformation> getRevealedInformation(int seat, boolean includeOutdated) {
        if (includeOutdated) {
            return getRevealedInformation(seat);
        }
        GameSession game = activeGameService.getActiveGame();
        return observations.findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtAsc(
                        game.getId(), seat).stream()
                .map(AiMemoryService::toRevealedInformation)
                .toList();
    }

    /** Only current memories; observations older than {@link #OUTDATED_AFTER_TURNS} turns are excluded. */
    @Transactional(readOnly = true)
    public List<RevealedInformation> getRecentRevealedInformation(long gameId, int seat) {
        return observations.findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtDescIdDesc(
                        gameId, seat, PageRequest.of(0, 20)).stream()
                .map(AiMemoryService::toRevealedInformation)
                .toList();
    }

    /** Marks memories recorded at least four turns before {@code currentTurn} as outdated. */
    @Transactional
    public int markOutdated(long gameId, int currentTurn) {
        return observations.markOutdated(gameId, currentTurn - OUTDATED_AFTER_TURNS);
    }

    @Transactional
    public void recordObservation(GameSession game, int recipientSeat, int targetSeat, String sourceCardName,
                                  String zone, List<AiGameDtos.PrivateCard> cards) {
        Instant observedAt = clock.instant();
        List<AiRevealedObservation> records = cards.stream().map(card -> {
            AiRevealedObservation observation = new AiRevealedObservation();
            observation.setGameSessionId(game.getId());
            observation.setRecipientSeat(recipientSeat);
            observation.setSourceCardName(sourceCardName);
            observation.setTargetSeat(targetSeat);
            observation.setTurnNumber(game.getTurnNumber());
            observation.setZone(zone);
            observation.setCardInstanceId(card.instanceId());
            observation.setCardName(card.name());
            observation.setCardText(card.text());
            observation.setManaCost(card.manaCost());
            observation.setTypeLine(card.typeLine());
            observation.setObservedAt(observedAt);
            return observation;
        }).toList();
        observations.saveAll(records);
    }

    private static Note toNote(AiPrivateNote note) {
        return new Note(note.getGameSessionId(), note.getSeat(), note.getContent(), note.getUpdatedAt());
    }

    private static RevealedInformation toRevealedInformation(AiRevealedObservation observation) {
        return new RevealedInformation(observation.getGameSessionId(), observation.getRecipientSeat(),
                observation.getSourceCardName(), observation.getTargetSeat(), observation.getTurnNumber(),
                observation.getZone(), observation.getCardInstanceId(), observation.getCardName(),
                observation.getCardText(), observation.getManaCost(), observation.getTypeLine(),
                observation.getObservedAt(), observation.isOutdated());
    }
}
