package com.mtg.commander.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_stats")
public class ImportStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private LocalDateTime importDate;
    private int cardsImported;
    private int uniqueTypesImported;
    private String statusMessage; // For cases like 'never' when no import happened
    private Instant importedAt
    
    // Constructors
    public ImportStats() {}
    
    public ImportStats(LocalDateTime importDate, int cardsImported, int uniqueTypesImported) {
        this.importDate = importDate;
        this.cardsImported = cardsImported;
        this.uniqueTypesImported = uniqueTypesImported;
        this.importedAt = Instant.now();
        this.statusMessage = "Import completed";
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
}