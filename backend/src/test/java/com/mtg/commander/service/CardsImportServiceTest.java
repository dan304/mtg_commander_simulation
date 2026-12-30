package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.model.Colour;
import com.mtg.commander.repository.CardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CardsImportServiceTest {
    @TempDir
    Path directory;

    @Test
    void streamsUtf8InBatchesAndHonorsLineLimit() throws IOException {
        Path file = directory.resolve("cards.jsonl");
        String line = "{\"id\":\"one\",\"name\":\"\u00c9owyn\",\"type_line\":\"Creature \u2014 Human\"}\n";
        Files.writeString(file, line.repeat(1001));
        CardImportBatchService batches = mock(CardImportBatchService.class);
        List<List<Card>> savedBatches = new ArrayList<>();
        when(batches.persistBatch(anyCollection())).thenAnswer(invocation -> {
            List<Card> batch = new ArrayList<>(invocation.getArgument(0));
            savedBatches.add(batch);
            return batch.size();
        });

        assertThat(service(batches, mock(CardRepository.class), file).importCards(1001)).isEqualTo(1001);
        assertThat(savedBatches).extracting(List::size).containsExactly(1000, 1);
        assertThat(savedBatches.get(0).get(0).getName()).isEqualTo("\u00c9owyn");
        assertThat(savedBatches.get(0).get(0).getType()).extracting(CardType::getName)
                .containsExactlyInAnyOrder("Creature", "Human");

        savedBatches.clear();
        assertThat(service(batches, mock(CardRepository.class), file).importCards(2)).isEqualTo(2);
        assertThat(savedBatches).extracting(List::size).containsExactly(2);
    }

    @Test
    void extractsTypesAndValuesFromBothFaces() throws IOException {
        String json = """
                {"id":"one","name":"Two Faces","card_faces":[
                  {"type_line":"Legendary Creature \u2014 Time Lord Doctor","oracle_text":"First","colors":["U"]},
                  {"type_line":"Artifact Creature \u2014 Robot","oracle_text":"Second","colors":["U","R"]}
                ]}
                """;
        Card card = CardsFromJsonParserFactory.parseCard(json, 1);
        assertThat(card.getType()).extracting(CardType::getName)
                .containsExactlyInAnyOrder("Legendary", "Creature", "Time Lord", "Doctor", "Artifact", "Robot");
        assertThat(card.getText()).isEqualTo("First // Second");
        assertThat(card.getColour()).containsExactly(Colour.BLUE, Colour.RED);
        assertThat(card.getTypeLine()).contains(" // ");
    }

    @Test
    void failsWithLineNumberInsteadOfSilentlySkippingInvalidCards() throws IOException {
        Path file = directory.resolve("invalid.jsonl");
        Files.writeString(file, "{\"id\":\"ok\",\"name\":\"Valid\"}\n{\"name\":\"No ID\"}\n");
        CardImportBatchService batches = mock(CardImportBatchService.class);

        assertThatThrownBy(() -> service(batches, mock(CardRepository.class), file).importCards(0))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("line 2").hasMessageContaining("Scryfall ID");
        verifyNoInteractions(batches);
    }

    @Test
    void reportsFailureAfterPreviouslyPersistedBatches() throws IOException {
        Path file = directory.resolve("partial.jsonl");
        Files.writeString(file, "{\"id\":\"ok\",\"name\":\"Valid\"}\n".repeat(1000) + "{invalid}\n");
        CardImportBatchService batches = mock(CardImportBatchService.class);
        when(batches.persistBatch(anyCollection())).thenReturn(1);

        assertThatThrownBy(() -> service(batches, mock(CardRepository.class), file).importCards(0))
                .isInstanceOf(IOException.class).hasMessageContaining("line 1001");
        verify(batches, times(1)).persistBatch(anyCollection());
    }

    @Test
    void importsNormalImageUrisAndSkipsMissingOrUnmatchedRecords() throws IOException {
        Path file = directory.resolve("card-art.jsonl");
        Files.writeString(file, """
                {"id":"found","image_uris":{"normal":"https://cards.scryfall.io/normal/found.jpg"}}
                {"id":"missing-image","image_uris":{"small":"https://cards.scryfall.io/small/missing.jpg"}}
                {"id":"unmatched","image_uris":{"normal":"https://cards.scryfall.io/normal/unmatched.jpg"}}
                """);
        CardImportBatchService batches = mock(CardImportBatchService.class);
        CardRepository cardRepository = mock(CardRepository.class);
        Card found = new Card("Found");
        found.setSfyllId("found");
        when(cardRepository.findAllBySfyllIdIn(anyCollection())).thenAnswer(invocation -> {
            Collection<String> ids = invocation.getArgument(0);
            return ids.contains("found") ? List.of(found) : List.of();
        });

        CardsImportService service = service(batches, cardRepository, file);

        assertThat(service.importNormalImageUris(file)).isEqualTo(1);
        assertThat(found.getNormalImageUri())
                .isEqualTo("https://cards.scryfall.io/normal/found.jpg");
        verify(cardRepository).saveAll(List.of(found));
    }

    @Test
    void reportsMalformedCardArtJsonlWithLineNumber() throws IOException {
        Path file = directory.resolve("malformed-card-art.jsonl");
        Files.writeString(file, "{\"id\":\"valid\",\"image_uris\":{\"normal\":\"https://example.test/card.jpg\"}}\n{invalid}\n");
        CardImportBatchService batches = mock(CardImportBatchService.class);
        CardRepository cardRepository = mock(CardRepository.class);
        CardsImportService service = service(batches, cardRepository, file);

        assertThatThrownBy(() -> service.importNormalImageUris(file))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("line 2");
        verifyNoInteractions(cardRepository);
    }

    @Test
    void skipsInvalidImageUrlsAndNullRecords() throws IOException {
        Path file = directory.resolve("invalid-urls.jsonl");
        Files.writeString(file, "\nnull\n"
                + "{\"id\":\"one\",\"image_uris\":{\"normal\":\"https://example.com/image.jpg\"}}\n"
                + "{\"id\":\"two\",\"image_uris\":{\"normal\":\"not a URI\"}}\n");
        CardRepository repository = mock(CardRepository.class);
        CardsImportService.NormalImageImportResult result =
                service(mock(CardImportBatchService.class), repository, file).importNormalImageUrisWithStats(file);
        assertThat(result).isEqualTo(new CardsImportService.NormalImageImportResult(4, 0, 3, 0, 0));
        verifyNoInteractions(repository);
    }

    @Test
    void batchesDistinctImageIdsAndUsesLastDuplicateWithinBatch() throws IOException {
        Path file = directory.resolve("batch.jsonl");
        StringBuilder json = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            json.append("{\"id\":\"").append(i)
                    .append("\",\"image_uris\":{\"normal\":\"https://cards.scryfall.io/normal/")
                    .append(i).append(".jpg\"}}\n");
            if (i == 0) {
                json.append("{\"id\":\"0\",\"image_uris\":{\"normal\":")
                        .append("\"https://cards.scryfall.io/normal/replacement.jpg\"}}\n");
            }
        }
        Files.writeString(file, json);
        Card found = new Card("Card");
        found.setSfyllId("0");
        CardRepository repository = mock(CardRepository.class);
        List<Integer> batchSizes = new ArrayList<>();
        when(repository.findAllBySfyllIdIn(anyCollection())).thenAnswer(invocation -> {
            Collection<String> ids = invocation.getArgument(0);
            batchSizes.add(ids.size());
            return ids.contains("0") ? List.of(found) : List.of();
        });
        CardsImportService.NormalImageImportResult result =
                service(mock(CardImportBatchService.class), repository, file).importNormalImageUrisWithStats(file);
        assertThat(batchSizes).containsExactly(1000, 1);
        assertThat(found.getNormalImageUri()).endsWith("/replacement.jpg");
        assertThat(result).isEqualTo(new CardsImportService.NormalImageImportResult(1002, 1002, 0, 1, 1000));
        verify(repository).saveAll(any());
    }

    @Test
    void backfillsBothSidesOfDoubleFacedCards() throws IOException {
        Path file = directory.resolve("double-faced.jsonl");
        Files.writeString(file, "{\"id\":\"serah\",\"layout\":\"transform\",\"card_faces\":["
                + "{\"name\":\"Serah Farron\",\"power\":\"2\",\"toughness\":\"2\","
                + "\"image_uris\":{\"normal\":\"https://cards.scryfall.io/normal/front.jpg\"}},"
                + "{\"name\":\"Crystallized Serah\",\"mana_cost\":\"\",\"type_line\":\"Legendary Artifact\","
                + "\"oracle_text\":\"Back text\","
                + "\"image_uris\":{\"normal\":\"https://cards.scryfall.io/normal/back.jpg\"}}]}\n");
        Card card = new Card("Serah Farron // Crystallized Serah");
        card.setSfyllId("serah");
        card.setText("Front text // Back text");
        card.setTypeLine("Legendary Creature — Human Citizen // Legendary Artifact");
        card.setManaAsString("{1}{G}{W}");
        CardRepository repository = mock(CardRepository.class);
        when(repository.findAllBySfyllIdIn(anyCollection())).thenReturn(List.of(card));

        service(mock(CardImportBatchService.class), repository, file).importNormalImageUris(file);

        assertThat(card.getNormalImageUri()).endsWith("/front.jpg");
        assertThat(card.getBackImageUri()).endsWith("/back.jpg");
        assertThat(card.face(true)).isEqualTo(new Card.Face("Serah Farron", "Front text", "{1}{G}{W}",
                "Legendary Creature — Human Citizen", "2", "2", null));
        assertThat(card.face(false)).isEqualTo(new Card.Face("Crystallized Serah", "Back text", "",
                "Legendary Artifact", null, null, null));
    }

    private CardsImportService service(CardImportBatchService batches, CardRepository repository, Path file) {
        return new CardsImportService(
                batches, repository, mock(CardArtDownloadService.class), mock(CardFaceSyncService.class),
                file.toString(), file.toString());
    }
}
