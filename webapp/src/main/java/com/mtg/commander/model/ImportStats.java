package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_stats")
public class ImportStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "import_date", nullable = false)
    private LocalDateTime importDate;

    @Column(name = "cards_imported", nullable = false)
    private int cardsImported;

    @Column(name = "unique_types_imported", nullable = false)
    private int uniqueTypesImported;

    @Column(name = "status_message", nullable = false)
    private String statusMessage = "Import completed";

    @Column(name = "imported_at", nullable = false)
    private Instant importedAt;

    @Column(name = "type_deck", nullable = false)
    private boolean typeDeck = false;

    public ImportStats() {
    }

    public ImportStats(LocalDateTime importDate, int cardsImported, int uniqueTypesImported, boolean typeDeck) {
        this.importDate = importDate;
        this.cardsImported = cardsImported;
        this.uniqueTypesImported = uniqueTypesImported;
        this.typeDeck = typeDeck;
    }

    @PrePersist
    private void beforeInsert() {
        if (importDate == null) {
            importDate = LocalDateTime.now();
        }
        if (importedAt == null) {
            importedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getImportDate() {
        return importDate;
    }

    public void setImportDate(LocalDateTime importDate) {
        this.importDate = importDate;
    }

    public int getCardsImported() {
        return cardsImported;
    }

    public void setCardsImported(int cardsImported) {
        this.cardsImported = cardsImported;
    }

    public int getUniqueTypesImported() {
        return uniqueTypesImported;
    }

    public void setUniqueTypesImported(int uniqueTypesImported) {
        this.uniqueTypesImported = uniqueTypesImported;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public boolean isTypeDeck() {
        return typeDeck;
    }

    public void setTypeDeck(boolean typeDeck) {
        this.typeDeck = typeDeck;
    }
}
