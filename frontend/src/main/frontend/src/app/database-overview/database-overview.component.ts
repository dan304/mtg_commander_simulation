import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ImportService, TableInfo } from '../import.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-database-overview',
  templateUrl: './database-overview.component.html',
  styleUrls: ['./database-overview.component.scss'],
  standalone: false
})
export class DatabaseOverviewComponent implements OnInit {
  cardCount = 0;
  playerCount = 0;
  potentialCommandersCount = 0;
  uniqueSavedGamesCount = 0;
  completeDecksCount = 0;
  incompleteDecksCount = 0;
  lastImportDate = 'never';
  cardsImported = 0;
  uniqueTypesImported = 0;
  importInProgress = false;
  importMessage = '';
  importError = '';
  preparedDeckFile: File | null = null;
  lastDeckImportDate = 'never';
  deckCardsImported = 0;
  deckUniqueTypesImported = 0;
  cardArtFile: File | null = null;
  tableInfo: TableInfo[] = [];

  constructor(private importService: ImportService) { }

  ngOnInit(): void {
    this.loadDatabaseStats();
  }

  loadDatabaseStats(): void {
    forkJoin({
      overview: this.importService.getDatabaseOverview(),
      deck: this.importService.getImportStats(true),
      tableInfo: this.importService.getTableInfo()
    }).subscribe({
      next: ({ overview, deck, tableInfo }) => {
        this.cardCount = overview.cardCount;
        this.playerCount = overview.playerCount;
        this.potentialCommandersCount = overview.potentialCommandersCount;
        this.uniqueSavedGamesCount = overview.uniqueSavedGamesCount;
        this.completeDecksCount = overview.completeDecksCount;
        this.incompleteDecksCount = overview.incompleteDecksCount;
        this.lastImportDate = overview.lastImportStats.importDate ?? 'never';
        this.cardsImported = overview.lastImportStats.cardsImported;
        this.uniqueTypesImported = overview.lastImportStats.uniqueTypesImported;
        this.lastDeckImportDate = deck.importDate ?? 'never';
        this.deckCardsImported = deck.cardsImported;
        this.deckUniqueTypesImported = deck.uniqueTypesImported;
        this.tableInfo = tableInfo;
      },
      error: error => this.importError = this.getErrorMessage(error)
    });
  }

  startImport(): void {
    this.importInProgress = true;

    this.importMessage = '';
    this.importError = '';
    this.importService.importCards(0).subscribe({
      next: (response) => {
        this.importMessage = response;
        this.importInProgress = false;
        this.loadDatabaseStats();
      },
      error: (error) => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  onPrepareDeckFileChanged(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.preparedDeckFile = input.files[0];
    } else {
      this.preparedDeckFile = null;
    }
  }

  startDeckImport(): void {
    if (!this.preparedDeckFile) {
      this.importError = 'No prepared deck file selected.';
      return;
    }

    this.importInProgress = true;
    this.importMessage = '';
    this.importError = '';
    this.importService.importDeck(this.preparedDeckFile).subscribe({
      next: (response) => {
        this.importMessage = response;
        this.importInProgress = false;
        this.loadDatabaseStats();
      },
      error: (error) => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  onCardArtFileChanged(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.cardArtFile = input.files && input.files.length > 0 ? input.files[0] : null;
  }

  startCardArtUriImport(): void {
    this.importInProgress = true;
    this.importMessage = '';
    this.importError = '';
    this.importService.importCardArtUris(this.cardArtFile).subscribe({
      next: (response) => {
        this.importMessage = response;
        this.importInProgress = false;
        this.loadDatabaseStats();
      },
      error: (error) => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  startCardArtSync(): void {
    this.importInProgress = true;
    this.importMessage = '';
    this.importError = '';
    this.importService.syncCardArt().subscribe({
      next: result => {
        this.importMessage = `Card art sync: ${result.downloaded} downloaded, ${result.reused} reused, `
          + `${result.skipped} skipped, ${result.unmatched} unmatched, ${result.failed} failed, `
          + `${result.persisted} paths saved.`;
        this.importInProgress = false;
      },
      error: error => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  private getErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      return typeof error.error === 'string' ? error.error : error.message;
    }
    return error instanceof Error ? error.message : 'An unknown import error occurred.';
  }
}
