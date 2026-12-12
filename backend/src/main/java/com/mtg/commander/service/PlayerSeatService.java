package com.mtg.commander.service;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.PlayerSeat;
import com.mtg.commander.repository.PlayerSeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/** Human flag and api key per seat. Independent of game sessions, so they survive loading a save. */
@Service
public class PlayerSeatService {
    public static final int SEAT_COUNT = 4;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PlayerSeatRepository seats;

    public PlayerSeatService(PlayerSeatRepository seats) {
        this.seats = seats;
    }

    @Transactional
    public List<PlayerSeatDto> listSeats() {
        return ensureSeats().stream().map(PlayerSeatService::toDto).toList();
    }

    @Transactional
    public PlayerSeatDto setHuman(int seatNumber, boolean human) {
        PlayerSeat seat = requireSeat(seatNumber);
        seat.setHuman(human);
        return toDto(seats.save(seat));
    }

    @Transactional
    public PlayerSeatDto setOllamaModel(int seatNumber, String model) {
        PlayerSeat seat = requireSeat(seatNumber);
        String normalized = model == null ? null : model.trim();
        if (normalized != null && normalized.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model name is too long.");
        }
        seat.setOllamaModel(normalized == null || normalized.isEmpty() ? null : normalized);
        return toDto(seats.save(seat));
    }

    @Transactional
    public String getOllamaModel(int seatNumber) {
        return requireSeat(seatNumber).getOllamaModel();
    }

    @Transactional
    public String getApiKey(int seatNumber) {
        return requireSeat(seatNumber).getApiKey();
    }

    @Transactional
    public String regenerateApiKey(int seatNumber) {
        PlayerSeat seat = requireSeat(seatNumber);
        seat.setApiKey(generateKey());
        return seats.save(seat).getApiKey();
    }

    @Transactional(readOnly = true)
    public Optional<Integer> findSeatByApiKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            return Optional.empty();
        }
        return seats.findByApiKey(apiKey).map(PlayerSeat::getSeatNumber);
    }

    static String generateKey() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private PlayerSeat requireSeat(int seatNumber) {
        if (seatNumber < 1 || seatNumber > SEAT_COUNT) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown seat " + seatNumber);
        }
        return ensureSeats().stream()
                .filter(seat -> seat.getSeatNumber() == seatNumber)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown seat " + seatNumber));
    }

    private List<PlayerSeat> ensureSeats() {
        List<PlayerSeat> existing = new ArrayList<>(seats.findAll());
        for (int number = 1; number <= SEAT_COUNT; number++) {
            final int seatNumber = number;
            if (existing.stream().noneMatch(seat -> seat.getSeatNumber() == seatNumber)) {
                existing.add(seats.save(new PlayerSeat(seatNumber, generateKey())));
            }
        }
        existing.sort((a, b) -> Integer.compare(a.getSeatNumber(), b.getSeatNumber()));
        return existing;
    }

    private static PlayerSeatDto toDto(PlayerSeat seat) {
        return new PlayerSeatDto(seat.getSeatNumber(), seat.isHuman(), seat.getOllamaModel());
    }
}
