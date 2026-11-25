import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { PlayerDeckAssignment, PreparedDeckApiService, PreparedDeckSummary } from '../../services/PreparedDeckApiService';

@Component({
  selector: 'app-deck-assignment-page',
  templateUrl: './deck-assignment-page.component.html',
  styleUrls: ['./deck-assignment-page.component.scss'],
  standalone: false
})
export class DeckAssignmentPageComponent implements OnInit {
  decks: PreparedDeckSummary[] = [];
  assignments: PlayerDeckAssignment[] = [];
  selectedDeckId: number | null = null;
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  statusMessage = '';
  readOnly = false;
  deckIdToEdit: number | null = null;

  constructor(private readonly deckApi: PreparedDeckApiService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading = true;
    this.errorMessage = '';
    forkJoin({
      decks: this.deckApi.listDecks(),
      assignments: this.deckApi.getAssignments()
    }).subscribe({
      next: ({ decks, assignments }) => {
        this.decks = decks;
        this.assignments = assignments;
        this.isLoading = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not load prepared decks and player assignments.');
        this.isLoading = false;
      }
    });
  }

  get canSave(): boolean {
    return !this.isLoading && !this.isSaving && this.assignments.length === 4 &&
      this.assignments.every(assignment =>
        this.decks.some(deck => deck.id === assignment.preparedDeckId));
  }

  save(): void {
    if (!this.canSave) {
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.deckApi.saveAssignments(this.assignments).subscribe({
      next: assignments => {
        this.assignments = assignments;
        this.statusMessage = 'Deck assignments saved for the next new game.';
        this.isSaving = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not save player deck assignments.');
        this.isSaving = false;
      }
    });
  }

  openDetails(deckId: number | null, readonly: boolean): void {
    if (deckId === null) {
      return;
    }
    this.selectedDeckId = deckId;
    this.readOnly = readonly;
  }

  closeDetails(): void {
    this.selectedDeckId = null;
  }

  onDeckDeleted(deletedId: number): void {
    this.selectedDeckId = null;
    if (this.deckIdToEdit === deletedId) {
      this.deckIdToEdit = null;
    }
    this.statusMessage = 'Deck deleted. Players that used it are now unassigned.';
    this.load();
  }

  commanderTitle(deckId: number | null): string {
    const name = this.decks.find(deck => deck.id === deckId)?.commanderName;
    return name ? 'Commander: ' + name : '';
  }

  updateDeckSummary(updated: PreparedDeckSummary): void {
    this.decks = this.decks.map(deck => deck.id === updated.id ? updated : deck);
  }

  private getErrorMessage(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }
}
