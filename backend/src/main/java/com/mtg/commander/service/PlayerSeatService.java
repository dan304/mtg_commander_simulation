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
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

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
        PlayerSeat seat = lockSeat(seatNumber);
        seat.setHuman(human);
        return toDto(seats.save(seat));
    }

    @Transactional
    public List<Integer> adminControlledSeats() {
        return ensureSeats().stream().filter(seat -> seat.isHuman() && seat.isAdminControlled())
                .map(PlayerSeat::getSeatNumber).toList();
    }

    @Transactional
    public void setAdminControlled(int seatNumber, boolean enabled) {
        PlayerSeat seat = lockSeat(seatNumber);
        if (enabled && !seat.isHuman()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only human seats can be controlled by an administrator.");
        }
        seat.setAdminControlled(enabled);
        seats.save(seat);
    }

    @Transactional
    public void validateInteractionSeat(int seatNumber, boolean requireAdminControl) {
        PlayerSeat seat = lockSeat(seatNumber);
        if (!seat.isHuman() || (requireAdminControl && !seat.isAdminControlled())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The human seat is not available for this interaction.");
        }
    }

    private PlayerSeat lockSeat(int seatNumber) {
        requireSeat(seatNumber);
        return seats.findLockedBySeatNumber(seatNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown seat " + seatNumber));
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

    @Transactional
    public String enablePin(int seatNumber) {
        PlayerSeat seat = requireSeat(seatNumber);
        if (!seat.isHuman()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PIN login is only available for human seats.");
        }
        String pin = generatePin();
        seat.setPinHash(hashPin(pin));
        seat.setPinEnabled(true);
        seats.save(seat);
        return pin;
    }

    @Transactional
    public void disablePin(int seatNumber) {
        PlayerSeat seat = requireSeat(seatNumber);
        seat.setPinEnabled(false);
        seat.setPinHash(null);
        seats.save(seat);
    }

    @Transactional
    public String regeneratePin(int seatNumber) {
        PlayerSeat seat = requireSeat(seatNumber);
        if (!seat.isHuman()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PIN login is only available for human seats.");
        }
        String pin = generatePin();
        seat.setPinHash(hashPin(pin));
        seat.setPinEnabled(true);
        seats.save(seat);
        return pin;
    }

    @Transactional(readOnly = true)
    public boolean verifyPin(int seatNumber, String pin) {
        PlayerSeat seat = requireSeat(seatNumber);
        if (!seat.isHuman() || !seat.isPinEnabled() || pin == null || !pin.matches("[0-9]{4}")
                || seat.getPinHash() == null) {
            return false;
        }
        return verifyPinHash(pin, seat.getPinHash());
    }

    @Transactional(readOnly = true)
    public boolean isPinProtected(int seatNumber) {
        return requireSeat(seatNumber).isHuman() && requireSeat(seatNumber).isPinEnabled();
    }

    @Transactional(readOnly = true)
    public boolean hasProtectedSeats() {
        return ensureSeats().stream().anyMatch(seat -> seat.isHuman() && seat.isPinEnabled());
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
        return new PlayerSeatDto(seat.getSeatNumber(), seat.isHuman(), seat.getOllamaModel(), seat.isPinEnabled());
    }

    private static String generatePin() {
        return String.format("%04d", RANDOM.nextInt(10000));
    }

    private static String hashPin(String pin) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = derivePin(pin, salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    private static boolean verifyPinHash(String pin, String stored) {
        String[] parts = stored.split(":", 2);
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            return MessageDigest.isEqual(expected, derivePin(pin, salt));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static byte[] derivePin(String pin, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 120000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Could not hash player PIN.", exception);
        }
    }
}
