package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import java.util.function.LongSupplier;
import java.util.regex.Pattern;

@Service
public class CardArtDownloadService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CardArtDownloadService.class);
    private static final int BATCH_SIZE = 100;
    private static final Duration PROGRESS_INTERVAL = Duration.ofSeconds(30);
    // 20 reports of 30 seconds: progress logging stops after 10 minutes.
    private static final int MAX_PROGRESS_REPORTS = 20;
    private static final long MAX_IMAGE_BYTES = 20L * 1024 * 1024;
    private static final Duration REQUEST_INTERVAL = Duration.ofSeconds(2);
    private static final Duration MINIMUM_RATE_LIMIT_WAIT = Duration.ofSeconds(60);
    private static final Pattern SCRYFALL_ID =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    private final CardRepository cardRepository;
    private final CardImportBatchService batchService;
    private final Path directory;
    private final String userAgent;
    private final HttpClient httpClient;
    private final Clock clock;
    private final LongSupplier nanoTime;
    private final Sleeper sleeper;
    private boolean hasDeadline;
    private long nextRequestNanos;
    private boolean blocked;

    @Autowired
    public CardArtDownloadService(
            CardRepository cardRepository,
            CardImportBatchService batchService,
            @Value("${card-arts.directory:art-images}") String directory,
            @Value("${card-arts.user-agent:CommanderSimulator/0.8.5}") String userAgent) {
        this(cardRepository, batchService, Path.of(directory), userAgent,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
                        .followRedirects(HttpClient.Redirect.NEVER).build(),
                new Timing(Clock.systemUTC(), System::nanoTime, TimeUnit.NANOSECONDS::sleep));
    }

    CardArtDownloadService(CardRepository cardRepository, CardImportBatchService batchService,
            Path directory, String userAgent, HttpClient httpClient, Timing timing) {
        if (userAgent == null || userAgent.isBlank()) {
            throw new IllegalArgumentException("A descriptive card art User-Agent is required.");
        }
        this.cardRepository = cardRepository;
        this.batchService = batchService;
        this.directory = directory.toAbsolutePath().normalize();
        this.userAgent = userAgent;
        this.httpClient = httpClient;
        this.clock = timing.clock();
        this.nanoTime = timing.nanoTime();
        this.sleeper = timing.sleeper();
    }

    public synchronized SyncResult loadCardArtsForDecks() throws IOException, InterruptedException {
        return sync(cardRepository.findDistinctPreparedDeckCards());
    }

    public synchronized SyncResult loadCardArtsForDeck(long deckId) throws IOException, InterruptedException {
        return sync(cardRepository.findDistinctCardsByPreparedDeckId(deckId));
    }

    private SyncResult sync(List<Card> cards) throws IOException, InterruptedException {
        Files.createDirectories(directory);
        Path root = directory.toRealPath();
        Set<String> seen = new HashSet<>();
        Map<Long, String> pending = new LinkedHashMap<>();
        Map<Long, String> pendingBacks = new LinkedHashMap<>();
        AtomicInteger downloaded = new AtomicInteger();
        int reused = 0;
        int skipped = 0;
        int unmatched = 0;
        int failed = 0;
        int persisted = 0;
        LOGGER.info("Card art import from Scryfall started for {} deck cards", cards.size());
        ScheduledExecutorService progressReports = repeat(PROGRESS_INTERVAL, MAX_PROGRESS_REPORTS,
                (int report) -> LOGGER.info(
                        "Card art import still running after {} seconds: {} new images downloaded so far",
                        PROGRESS_INTERVAL.multipliedBy(report).toSeconds(), downloaded.get()));
        try {
            for (Card card : cards) {
                String id = card.getSfyllId();
                if (id == null || !SCRYFALL_ID.matcher(id).matches()) {
                    unmatched++;
                    LOGGER.warn("Skipping deck card {}: missing or invalid Scryfall ID", card.getId());
                    continue;
                }
                if (!seen.add(id.toLowerCase(Locale.ROOT))) {
                    skipped++;
                    continue;
                }
                for (boolean front : isBlank(card.getBackImageUri())
                        ? new boolean[] {true} : new boolean[] {true, false}) {
                    String imageUri = front ? card.getNormalImageUri() : card.getBackImageUri();
                    String savedPath = front ? card.getImagePath() : card.getBackImagePath();
                    if (isBlank(imageUri) || CardArtPaths.existingFilename(root, savedPath) != null) {
                        skipped++;
                        continue;
                    }
                    String targetName = isBlank(savedPath)
                            ? filename(card, front) : CardArtPaths.safeFilename(savedPath);
                    if (targetName == null) {
                        failed++;
                        LOGGER.warn("Skipping card {}: unsafe saved image path", card.getId());
                        continue;
                    }
                    Path target = root.resolve(targetName).normalize();
                    try {
                        if (!target.getParent().equals(root)) {
                            throw new IOException("Card art path is outside the configured directory");
                        }
                        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                            if (!validJpeg(target)) {
                                throw new IOException("Existing card art is not a valid JPEG: " + target);
                            }
                            reused++;
                        } else {
                            download(imageUri, root, target);
                            downloaded.incrementAndGet();
                        }
                    } catch (IOException | IllegalArgumentException error) {
                        failed++;
                        LOGGER.warn("Card art download failed for {} ({}): {}",
                                card.getName(), id, error.getMessage());
                        continue;
                    }
                    if (isBlank(savedPath)) {
                        (front ? pending : pendingBacks).put(card.getId(), target.getFileName().toString());
                    }
                }
                if (pending.size() >= BATCH_SIZE) {
                    Map<Long, String> batch = new LinkedHashMap<>(pending);
                    pending.clear();
                    persisted += batchService.persistImagePaths(batch);
                }
                if (pendingBacks.size() >= BATCH_SIZE) {
                    Map<Long, String> batch = new LinkedHashMap<>(pendingBacks);
                    pendingBacks.clear();
                    persisted += batchService.persistBackImagePaths(batch);
                }
            }
        } finally {
            progressReports.shutdownNow();
            if (!pending.isEmpty()) {
                persisted += batchService.persistImagePaths(pending);
            }
            if (!pendingBacks.isEmpty()) {
                persisted += batchService.persistBackImagePaths(pendingBacks);
            }
        }
        SyncResult result = new SyncResult(downloaded.get(), reused, skipped, unmatched, failed, persisted);
        LOGGER.info("Deck card art sync: {} downloaded, {} reused, {} skipped, {} unmatched, "
                        + "{} failed, {} paths saved",
                downloaded.get(), reused, skipped, unmatched, failed, persisted);
        return result;
    }

    /** Runs the report at every interval until it has run maxReports times or the executor is shut down. */
    static ScheduledExecutorService repeat(Duration interval, int maxReports, IntConsumer report) {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        AtomicInteger count = new AtomicInteger();
        executor.scheduleAtFixedRate(() -> {
            int current = count.incrementAndGet();
            report.accept(current);
            if (current >= maxReports) {
                executor.shutdown();
            }
        }, interval.toNanos(), interval.toNanos(), TimeUnit.NANOSECONDS);
        return executor;
    }

    private void download(String imageUri, Path root, Path target) throws IOException, InterruptedException {
        URI uri = URI.create(imageUri);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || !"cards.scryfall.io".equalsIgnoreCase(uri.getHost())
                || uri.getUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) {
            throw new IllegalArgumentException("Card art URL must use HTTPS on cards.scryfall.io");
        }
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", userAgent)
                .header("Accept", "image/jpeg")
                .GET().build();
        Path temporary = Files.createTempFile(root, ".card-art-", ".tmp");
        try {
            awaitRequestSlot();
            HttpResponse<Path> response;
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofFile(
                        temporary, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING));
            } finally {
                nextRequestNanos = nanoTime.getAsLong() + REQUEST_INTERVAL.toNanos();
                hasDeadline = true;
            }
            if (response.statusCode() == 429) {
                applyRateLimit(response.headers().firstValue("Retry-After").orElse(null));
            }
            if (response.statusCode() != 200) {
                throw new IOException("Scryfall returned HTTP " + response.statusCode());
            }
            if (!validJpeg(temporary)) {
                throw new IOException("Scryfall response is not a valid JPEG");
            }
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void awaitRequestSlot() throws IOException, InterruptedException {
        if (blocked) {
            throw new IOException("Card art requests are blocked by an unrepresentable Retry-After value");
        }
        if (hasDeadline) {
            long remaining;
            while ((remaining = nextRequestNanos - nanoTime.getAsLong()) > 0) {
                sleeper.sleep(remaining);
            }
        }
    }

    private void applyRateLimit(String retryAfter) throws IOException {
        Duration delay = MINIMUM_RATE_LIMIT_WAIT;
        if (retryAfter != null) {
            try {
                Duration requested;
                String value = retryAfter.trim();
                if (value.matches("\\d+")) {
                    try {
                        requested = Duration.ofSeconds(Long.parseLong(value));
                    } catch (NumberFormatException error) {
                        blocked = true;
                        throw new IOException("Scryfall Retry-After is too large; further requests are blocked", error);
                    }
                } else {
                    requested = Duration.between(clock.instant(),
                            ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant());
                }
                if (requested.compareTo(delay) > 0) {
                    delay = requested;
                }
            } catch (DateTimeParseException error) {
                LOGGER.warn("Invalid Retry-After header; using a 60-second cooldown");
            }
        }
        try {
            nextRequestNanos = nanoTime.getAsLong() + delay.toNanos();
        } catch (ArithmeticException error) {
            blocked = true;
            throw new IOException("Scryfall Retry-After is too large; further requests are blocked", error);
        }
        hasDeadline = true;
        LOGGER.warn("Scryfall returned HTTP 429; delaying the next image request for at least {}", delay);
    }

    private static boolean validJpeg(Path file) throws IOException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                || Files.size(file) < 5 || Files.size(file) > MAX_IMAGE_BYTES) {
            return false;
        }
        try (InputStream input = Files.newInputStream(file)) {
            byte[] header = input.readNBytes(3);
            if (header.length != 3 || (header[0] & 0xff) != 0xff
                    || (header[1] & 0xff) != 0xd8 || (header[2] & 0xff) != 0xff) {
                return false;
            }
        }
        try (RandomAccessFile input = new RandomAccessFile(file.toFile(), "r")) {
            input.seek(input.length() - 2);
            if (input.readUnsignedByte() != 0xff || input.readUnsignedByte() != 0xd9) {
                return false;
            }
        }
        return ImageIO.read(file.toFile()) != null;
    }

    private static String filename(Card card, boolean front) {
        String name = card.getName().replaceAll("[^\\p{L}\\p{N} _-]", "_").trim();
        if (name.length() > 100) {
            name = name.substring(0, 100);
        }
        if (name.isBlank()) {
            name = "card";
        }
        return name + "-" + card.getSfyllId() + (front ? ".jpg" : "-back.jpg");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @FunctionalInterface
    interface Sleeper {
        void sleep(long nanos) throws InterruptedException;
    }

    record Timing(Clock clock, LongSupplier nanoTime, Sleeper sleeper) {
    }

    public record SyncResult(int downloaded, int reused, int skipped, int unmatched, int failed, int persisted) {
    }
}
