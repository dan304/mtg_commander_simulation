package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CardArtDownloadServiceTest {
    @Test
    void progressReportsRepeatUntilTheMaximum() throws Exception {
        List<Integer> reports = new java.util.concurrent.CopyOnWriteArrayList<>();

        var executor = CardArtDownloadService.repeat(Duration.ofMillis(5), 3, reports::add);

        assertThat(executor.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        assertThat(reports).containsExactly(1, 2, 3);
    }

    @TempDir
    Path directory;
    private final CardRepository repository = mock(CardRepository.class);
    private final CardImportBatchService batches = mock(CardImportBatchService.class);
    private final HttpClient client = mock(HttpClient.class);
    private final AtomicLong time = new AtomicLong();
    private final List<Long> waits = new ArrayList<>();
    private final List<Map<Long, String>> saved = new ArrayList<>();
    private byte[] jpeg;
    private CardArtDownloadService service;

    @BeforeEach
    void setUp() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "jpg", bytes);
        jpeg = bytes.toByteArray();
        service = new CardArtDownloadService(repository, batches, directory, "CommanderSimulator/test", client,
                new CardArtDownloadService.Timing(
                        Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC), time::get, nanos -> {
                    waits.add(nanos);
                    time.addAndGet(nanos);
                }));
        when(batches.persistImagePaths(any())).thenAnswer(invocation -> {
            Map<Long, String> paths = new LinkedHashMap<>(invocation.getArgument(0));
            saved.add(paths);
            return paths.size();
        });
    }

    @Test
    void downloadsUniqueEligibleCardsAndPersistsOnlySuccessfulPaths() throws Exception {
        Card first = card(1, "../Plains: test");
        Card duplicate = card(1, "duplicate");
        Card alreadySaved = card(2, "Existing");
        alreadySaved.setImagePath("existing.jpg");
        Files.write(directory.resolve("existing.jpg"), jpeg);
        Card missingUri = card(3, "Missing");
        missingUri.setNormalImageUri(null);
        Card unsafe = card(4, "Unsafe");
        unsafe.setNormalImageUri("https://example.com/image.jpg");
        when(repository.findDistinctPreparedDeckCards())
                .thenReturn(List.of(first, duplicate, alreadySaved, missingUri, unsafe));
        respond(200, Map.of(), jpeg);

        CardArtDownloadService.SyncResult result = service.loadCardArtsForDecks();

        assertThat(result).isEqualTo(new CardArtDownloadService.SyncResult(1, 0, 3, 0, 1, 1));
        assertThat(saved).hasSize(1);
        String path = saved.get(0).get(1L);
        assertThat(path).doesNotContain("/", "\\", ":").endsWith(first.getSfyllId() + ".jpg");
        assertThat(directory.resolve(path)).hasBinaryContent(jpeg);
        assertThat(first.getImagePath()).isNull();
        verify(client, times(1)).send(any(), any());
        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files.map(p -> p.getFileName().toString())).containsExactlyInAnyOrder(path, "existing.jpg");
        }
    }

    @Test
    void syncsOnlyTheSelectedDeckAndRestoresMissingSavedArt() throws Exception {
        Card selected = card(1, "Selected");
        selected.setImagePath("missing.jpg");
        when(repository.findDistinctCardsByPreparedDeckId(42L)).thenReturn(List.of(selected));
        respond(200, Map.of(), jpeg);

        assertThat(service.loadCardArtsForDeck(42))
                .isEqualTo(new CardArtDownloadService.SyncResult(1, 0, 0, 0, 0, 0));
        assertThat(directory.resolve("missing.jpg")).hasBinaryContent(jpeg);
        verify(repository).findDistinctCardsByPreparedDeckId(42L);
        verify(repository, never()).findDistinctPreparedDeckCards();
        assertThat(saved).isEmpty();
    }

    @Test
    void respects429CooldownAndTwoSecondPacingAcrossSyncs() throws Exception {
        Card first = card(1, "One");
        Card second = card(2, "Two");
        Card third = card(3, "Three");
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(first, second), List.of(third));
        respondSequence();

        assertThat(service.loadCardArtsForDecks()).isEqualTo(new CardArtDownloadService.SyncResult(1, 0, 0, 0, 1, 1));
        assertThat(service.loadCardArtsForDecks()).isEqualTo(new CardArtDownloadService.SyncResult(1, 0, 0, 0, 0, 1));
        assertThat(waits).containsExactly(TimeUnit.SECONDS.toNanos(120), TimeUnit.SECONDS.toNanos(2));
        assertThat(saved.get(0)).doesNotContainKey(1L).containsKey(2L);
    }

    @Test
    void persistsInBatchesOfOneHundredAndReusesCompletedFiles() throws Exception {
        List<Card> cards = new ArrayList<>();
        for (int i = 1; i <= 101; i++) {
            cards.add(card(i, "Card"));
        }
        when(repository.findDistinctPreparedDeckCards()).thenReturn(cards);
        respond(200, Map.of(), jpeg);

        CardArtDownloadService.SyncResult result = service.loadCardArtsForDecks();
        assertThat(result).isEqualTo(new CardArtDownloadService.SyncResult(101, 0, 0, 0, 0, 101));
        assertThat(saved).extracting(Map::size).containsExactly(100, 1);
        assertThat(waits).hasSize(100).allMatch(wait -> wait == TimeUnit.SECONDS.toNanos(2));

        saved.clear();
        result = service.loadCardArtsForDecks();
        assertThat(result).isEqualTo(new CardArtDownloadService.SyncResult(0, 101, 0, 0, 0, 101));
        verify(client, times(101)).send(any(), any());
    }

    @Test
    void rejectsInvalidImageAndRemovesTemporaryFile() throws Exception {
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(card(1, "Card")));
        respond(200, Map.of(), Arrays.copyOf(jpeg, jpeg.length - 2));

        assertThat(service.loadCardArtsForDecks()).isEqualTo(new CardArtDownloadService.SyncResult(0, 0, 0, 0, 1, 0));
        assertThat(saved).isEmpty();
        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files).isEmpty();
        }
    }

    @Test
    void persistsCompletedDownloadsAndCleansUpWhenInterrupted() throws Exception {
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(card(1, "One"), card(2, "Two")));
        AtomicLong count = new AtomicLong();
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation -> {
            if (count.getAndIncrement() == 0) {
                return response(invocation.getArgument(0), 200, Map.of(), jpeg);
            }
            throw new InterruptedException("interrupted");
        });

        assertThatThrownBy(() -> service.loadCardArtsForDecks()).isInstanceOf(InterruptedException.class);
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0)).containsOnlyKeys(1L);
        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files.map(path -> path.getFileName().toString())).containsExactly(saved.get(0).get(1L));
        }
    }

    @Test
    void defaultsToSixtySecondCooldownWhenRetryAfterIsMissing() throws Exception {
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(card(1, "One"), card(2, "Two")));
        AtomicLong count = new AtomicLong();
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation ->
                count.getAndIncrement() == 0
                        ? response(invocation.getArgument(0), 429, Map.of(), new byte[0])
                        : response(invocation.getArgument(0), 200, Map.of(), jpeg));

        assertThat(service.loadCardArtsForDecks()).isEqualTo(new CardArtDownloadService.SyncResult(1, 0, 0, 0, 1, 1));
        assertThat(waits).containsExactly(TimeUnit.SECONDS.toNanos(60));
    }

    @Test
    void usesHttpDateRetryAfterAndBlocksUnrepresentableCooldowns() throws Exception {
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(card(1, "One"), card(2, "Two")));
        AtomicLong count = new AtomicLong();
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation ->
                count.getAndIncrement() == 0
                        ? response(invocation.getArgument(0), 429,
                                Map.of("Retry-After", List.of("Thu, 1 Jan 2026 00:03:00 GMT")), new byte[0])
                        : response(invocation.getArgument(0), 429,
                                Map.of("Retry-After", List.of("9999999999999999999999999999")), new byte[0]));

        assertThat(service.loadCardArtsForDecks()).isEqualTo(new CardArtDownloadService.SyncResult(0, 0, 0, 0, 2, 0));
        assertThat(waits).containsExactly(TimeUnit.SECONDS.toNanos(180));
        service.loadCardArtsForDecks();
        verify(client, times(2)).send(any(), any());
    }

    @Test
    void serializesConcurrentSyncRequests() throws Exception {
        when(repository.findDistinctPreparedDeckCards()).thenReturn(List.of(card(1, "One")));
        CountDownLatch downloading = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch secondStarted = new CountDownLatch(1);
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation -> {
            downloading.countDown();
            if (!release.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to release download");
            }
            return response(invocation.getArgument(0), 200, Map.of(), jpeg);
        });
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<CardArtDownloadService.SyncResult> first = executor.submit(() -> service.loadCardArtsForDecks());
            assertThat(downloading.await(5, TimeUnit.SECONDS)).isTrue();
            Future<CardArtDownloadService.SyncResult> second = executor.submit(() -> {
                secondStarted.countDown();
                return service.loadCardArtsForDecks();
            });
            assertThat(secondStarted.await(5, TimeUnit.SECONDS)).isTrue();
            assertThatThrownBy(() -> second.get(200, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
            verify(repository, times(1)).findDistinctPreparedDeckCards();
            release.countDown();
            assertThat(first.get(5, TimeUnit.SECONDS).downloaded()).isEqualTo(1);
            assertThat(second.get(5, TimeUnit.SECONDS).reused()).isEqualTo(1);
            verify(client, times(1)).send(any(), any());
        } finally {
            release.countDown();
            executor.shutdownNow();
        }
    }

    private Card card(long id, String name) {
        Card card = new Card(name);
        card.setId(id);
        card.setSfyllId(new UUID(0, id).toString());
        card.setNormalImageUri("https://cards.scryfall.io/normal/front/" + id + ".jpg");
        return card;
    }

    private void respond(int status, Map<String, List<String>> headers, byte[] body) throws Exception {
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation ->
                response(invocation.getArgument(0), status, headers, body));
    }

    private void respondSequence() throws Exception {
        AtomicLong count = new AtomicLong();
        when(client.send(any(HttpRequest.class), any())).thenAnswer(invocation -> {
            HttpRequest request = invocation.getArgument(0);
            return count.getAndIncrement() == 0
                    ? response(request, 429, Map.of("Retry-After", List.of("120")), new byte[0])
                    : response(request, 200, Map.of(), jpeg);
        });
    }

    private HttpResponse<Path> response(HttpRequest request, int status,
            Map<String, List<String>> headers, byte[] body) throws Exception {
        assertThat(request.headers().firstValue("User-Agent")).hasValue("CommanderSimulator/test");
        assertThat(request.headers().firstValue("Accept")).hasValue("image/jpeg");
        assertThat(request.timeout()).hasValue(Duration.ofSeconds(30));
        try (Stream<Path> files = Files.list(directory)) {
            Path temporary = files.filter(path -> path.getFileName().toString().startsWith(".card-art-"))
                    .findFirst().orElseThrow();
            Files.write(temporary, body);
        }
        @SuppressWarnings("unchecked")
        HttpResponse<Path> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.headers()).thenReturn(HttpHeaders.of(headers, (name, value) -> true));
        return response;
    }
}
