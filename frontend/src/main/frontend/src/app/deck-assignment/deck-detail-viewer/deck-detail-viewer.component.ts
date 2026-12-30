import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, OnDestroy, Output, SimpleChanges } from '@angular/core';
import { finalize, map, switchMap } from 'rxjs';
import { DeckCardEntry, PreparedDeckApiService, PreparedDeckDetails, PreparedDeckSummary, PreparedDeckUsage } from '../../../services/PreparedDeckApiService';
import { ImportService } from '../../import.service';
import { cardArtPreviewPosition, cardArtUrl } from '../../shared/card-art/card-art';
import { AdminAuthService } from '../../../services/AdminAuthService';

@Component({
  selector: 'app-deck-detail-viewer',
  templateUrl: './deck-detail-viewer.component.html',
  styleUrls: ['./deck-detail-viewer.component.scss'],
  standalone: false
})
export class DeckDetailViewerComponent implements OnChanges, OnDestroy {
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
  isSyncingArt = false;
  errorMessage = '';
  statusMessage = '';
  usage: PreparedDeckUsage | null = null;
  preview: { card: DeckCardEntry; urls: string[]; left: number; top: number } | null = null;
  private previewTimer: ReturnType<typeof setTimeout> | null = null;

  get isInUse(): boolean {
    return !!this.usage && (this.usage.assignedPlayers.length > 0 || this.usage.sessionTitles.length > 0);
  }

  get individualCardCount(): number {
    return this.cards.length;
  }

  get totalCardCount(): number {
    return this.cards.reduce((total, card) => total + card.amount, 0);
  }

  constructor(private readonly deckApi: PreparedDeckApiService, private readonly importService: ImportService,
              readonly adminAuth: AdminAuthService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['deckId']) {
      this.hidePreview();
      this.load();
    }
  }

  ngOnDestroy(): void {
    this.hidePreview();
  }

  close(): void {
    if (!this.isSyncingArt) {
      this.closed.emit();
    }
  }

  syncCardArt(): void {
    if (!this.adminAuth.isAdminAuthenticated || !this.deck || this.isSyncingArt || this.isSaving || this.isDeleting) {
      return;
    }
    const deckId = this.deck.id;
    this.isSyncingArt = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.importService.syncDeckCardArt(deckId).pipe(
      switchMap(result => this.deckApi.getDeckDetails(deckId).pipe(map(deck => ({ result, deck })))),
      finalize(() => this.isSyncingArt = false)
    ).subscribe({
      next: ({ result, deck }) => {
        if (this.deckId !== deckId) { return; }
        const refreshed = new Map(deck.cards.map(card => [card.id, card]));
        this.cards.forEach(card => {
          card.imagePath = refreshed.get(card.id)?.imagePath ?? null;
          card.backImagePath = refreshed.get(card.id)?.backImagePath ?? null;
        });
        this.statusMessage = `Card art sync: ${result.downloaded} downloaded, ${result.reused} reused, `
          + `${result.skipped} skipped, ${result.unmatched} unmatched, ${result.failed} failed, `
          + `${result.persisted} paths saved.`;
      },
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not sync or refresh card art.')
    });
  }

  showPreview(card: DeckCardEntry, event: Event): void {
    this.hidePreview();
    const target = event.currentTarget;
    const urls = [card.imagePath, card.backImagePath]
      .map(path => cardArtUrl(path ?? null))
      .filter((url): url is string => url !== null);
    if (!(target instanceof HTMLElement) || !urls.length) { return; }
    this.previewTimer = setTimeout(() => {
      const rect = target.getBoundingClientRect();
      const dialog = target.closest('.deck-dialog')?.getBoundingClientRect();
      const preferredLeft = Math.max(rect.right + 12, dialog ? dialog.left + dialog.width * 0.55 : 0);
      this.preview = {
        card, urls,
        ...cardArtPreviewPosition(target, preferredLeft, urls.length)
      };
      this.previewTimer = null;
    }, 2000);
  }

  hidePreview(): void {
    if (this.previewTimer !== null) {
      clearTimeout(this.previewTimer);
      this.previewTimer = null;
    }
    this.preview = null;
  }

  onPreviewError(card: DeckCardEntry, url: string): void {
    if (url === cardArtUrl(card.backImagePath ?? null)) {
      card.backImagePath = null;
    } else {
      card.imagePath = null;
    }
    this.hidePreview();
    this.errorMessage = `Could not load card art for ${card.cardName}.`;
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
    if (this.readOnly || !this.deck || !this.confirmDelete || this.isDeleting || this.isSyncingArt) {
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
    if (this.readOnly || !this.deck || this.name.trim().length === 0 || this.isSaving || this.isSyncingArt) {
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
