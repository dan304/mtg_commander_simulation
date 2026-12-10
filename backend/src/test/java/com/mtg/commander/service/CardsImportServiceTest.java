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

        assertThat(new CardsImportService(batches, file.toString()).importCards(1001)).isEqualTo(1001);
        assertThat(savedBatches).extracting(List::size).containsExactly(1000, 1);
        assertThat(savedBatches.get(0).get(0).getName()).isEqualTo("\u00c9owyn");
        assertThat(savedBatches.get(0).get(0).getType()).extracting(CardType::getName)
                .containsExactlyInAnyOrder("Creature", "Human");

        savedBatches.clear();
        assertThat(new CardsImportService(batches, file.toString()).importCards(2)).isEqualTo(2);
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

        assertThatThrownBy(() -> new CardsImportService(batches, file.toString()).importCards(0))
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

        assertThatThrownBy(() -> new CardsImportService(batches, file.toString()).importCards(0))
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

        CardsImportService service = new CardsImportService(
                batches, cardRepository, file.toString(), file.toString());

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
        CardsImportService service = new CardsImportService(
                batches, cardRepository, file.toString(), file.toString());

        assertThatThrownBy(() -> service.importNormalImageUris(file))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("line 2");
        verifyNoInteractions(cardRepository);
    }
}
