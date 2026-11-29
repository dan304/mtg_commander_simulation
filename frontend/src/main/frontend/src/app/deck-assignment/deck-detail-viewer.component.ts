import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { DeckCardEntry, PreparedDeckApiService, PreparedDeckDetails, PreparedDeckSummary, PreparedDeckUsage } from '../../services/PreparedDeckApiService';

@Component({
  selector: 'app-deck-detail-viewer',
  templateUrl: './deck-detail-viewer.component.html',
  styleUrls: ['./deck-detail-viewer.component.scss'],
  standalone: false
})
export class DeckDetailViewerComponent implements OnChanges {
  @Input() deckId!: number;
  @Input('readonly') readOnly = false;
  @Output() closed = new EventEmitter<void>();
  @Output() deckUpdated = new EventEmitter<PreparedDeckSummary>();
  @Output() deckDeleted = new EventEmitter<number>();

  deck: PreparedDeckDetails | null = null;
  cards: DeckCardEntry[] = [];
  editingCardId: number | null = null;
  cardsChanged = false;
  confirmDelete = false;
  isDeleting = false;
  name = '';
  description = '';
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  statusMessage = '';
  usage: PreparedDeckUsage | null = null;

  get isInUse(): boolean {
    return !!this.usage && (this.usage.assignedPlayers.length > 0 || this.usage.sessionTitles.length > 0);
  }

  get individualCardCount(): number {
    return this.cards.length;
  }

  get totalCardCount(): number {
    return this.cards.reduce((total, card) => total + card.amount, 0);
  }

  constructor(private readonly deckApi: PreparedDeckApiService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['deckId']) {
      this.load();
    }
  }

  load(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.usage = null;
    if (!this.readOnly) {
      this.deckApi.getDeckUsage(this.deckId).subscribe({
        next: usage => this.usage = usage,
        error: () => this.usage = null
      });
    }
    this.deckApi.getDeckDetails(this.deckId).subscribe({
      next: deck => {
        this.applyDeck(deck);
        this.isLoading = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not load deck details.');
        this.isLoading = false;
      }
    });
  }

  private applyDeck(deck: PreparedDeckDetails): void {
    this.deck = deck;
    this.cards = deck.cards
      .map(card => ({ ...card }))
      .sort((a, b) => Number(b.commander) - Number(a.commander));
    this.cardsChanged = false;
    this.editingCardId = null;
    this.confirmDelete = false;
    this.name = deck.name;
    this.description = deck.description ?? '';
  }

  removeCard(card: DeckCardEntry): void {
    if (this.readOnly) {
      return;
    }
    this.cards = this.cards.filter(entry => entry.id !== card.id);
    this.cardsChanged = true;
    this.statusMessage = '';
  }

  toggleAmountEdit(card: DeckCardEntry): void {
    if (this.readOnly) {
      return;
    }
    this.editingCardId = this.editingCardId === card.id ? null : card.id;
  }

  changeAmount(card: DeckCardEntry, value: number | string): void {
    const amount = Math.floor(Number(value));
    if (!this.readOnly && Number.isFinite(amount) && amount >= 1 && amount !== card.amount) {
      card.amount = amount;
      this.cardsChanged = true;
      this.statusMessage = '';
    }
  }

  deleteDeck(): void {
    if (this.readOnly || !this.deck || !this.confirmDelete || this.isDeleting) {
      return;
    }
    this.isDeleting = true;
    this.errorMessage = '';
    this.deckApi.deleteDeck(this.deck.id).subscribe({
      next: () => {
        this.isDeleting = false;
        this.deckDeleted.emit(this.deckId);
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not delete the deck.');
        this.isDeleting = false;
      }
    });
  }

  save(): void {
    if (this.readOnly || !this.deck || this.name.trim().length === 0 || this.isSaving) {
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.statusMessage = '';
    const cards = this.cardsChanged
      ? this.cards.map(card => ({ id: card.id, amount: card.amount }))
      : undefined;
    this.deckApi.updateDeckDetails(this.deck.id, this.name, this.description, cards).subscribe({
      next: deck => {
        this.applyDeck(deck);
        this.deckUpdated.emit({
          id: deck.id,
          name: deck.name,
          description: deck.description,
          commanderName: deck.cards.filter(card => card.commander).map(card => card.cardName).join(' / ') || null
        });
        this.statusMessage = 'Deck details saved.';
        this.isSaving = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not save deck details.');
        this.isSaving = false;
      }
    });
  }

  private getErrorMessage(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }
}
