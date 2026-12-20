import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { PlayerDeckAssignment, PreparedDeckApiService, PreparedDeckSummary } from '../../services/PreparedDeckApiService';
import { PlayerSeat, PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { PlayerControlService } from '../../services/PlayerControlService';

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
  seats: PlayerSeat[] = [];
  ollamaModels: string[] = [];
  modelsLoading = false;
  modelListError = '';
  savingModels = new Set<number>();
  savingHumans = new Set<number>();
  savingControls = new Set<number>();
  keyDialog: { seat: number; apiKey: string; copied: boolean } | null = null;
  pinDialog: { seat: number; pin: string } | null = null;

  constructor(
    private readonly deckApi: PreparedDeckApiService,
    private readonly seatApi: PlayerSeatApiService,
    readonly playerControl: PlayerControlService
  ) {}

  onAdminControlChange(seat: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    this.savingControls.add(seat);
    this.errorMessage = '';
    this.playerControl.setControlled(seat, checkbox.checked).subscribe({
      next: () => this.savingControls.delete(seat),
      error: error => {
        checkbox.checked = this.playerControl.isControlled(seat);
        this.savingControls.delete(seat);
        this.errorMessage = this.getErrorMessage(error, 'Could not change admin control.');
      }
    });
  }

  isHuman(seat: number): boolean {
    return this.seats.find(entry => entry.seat === seat)?.human ?? true;
  }

  modelForSeat(seat: number): string {
    return this.seats.find(entry => entry.seat === seat)?.ollamaModel ?? '';
  }

  loadModels(): void {
    this.modelsLoading = true;
    this.modelListError = '';
    this.seatApi.listOllamaModels().subscribe({
      next: models => {
        this.ollamaModels = models;
        this.modelsLoading = false;
      },
      error: error => {
        this.modelListError = this.getErrorMessage(error, 'Could not load installed Ollama models.');
        this.modelsLoading = false;
      }
    });
  }

  onModelChange(seat: number, event: Event): void {
    const select = event.target as HTMLSelectElement;
    const previous = this.modelForSeat(seat);
    this.savingModels.add(seat);
    this.errorMessage = '';
    this.seatApi.setOllamaModel(seat, select.value || null).subscribe({
      next: updated => {
        this.seats = this.seats.map(entry => entry.seat === seat
          ? { ...entry, ollamaModel: updated.ollamaModel } : entry);
        this.savingModels.delete(seat);
      },
      error: error => {
        select.value = previous;
        this.savingModels.delete(seat);
        this.errorMessage = this.getErrorMessage(error, 'Could not save the Ollama model.');
      }
    });
  }

  onHumanChange(seat: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    const human = checkbox.checked;
    this.errorMessage = '';
    this.savingHumans.add(seat);
    this.seatApi.setHuman(seat, human).subscribe({
      next: updated => {
        this.seats = this.seats.map(entry => entry.seat === seat ? { ...entry, human: updated.human } : entry);
        if (!updated.human) {this.playerControl.forgetControlledSeat(seat);}
        this.savingHumans.delete(seat);
      },
      error: error => {
        checkbox.checked = !human;
        this.savingHumans.delete(seat);
        this.errorMessage = this.getErrorMessage(error, 'Could not save the human flag.');
      }
    });
  }

  regenerateKey(seat: number): void {
    if (!window.confirm(`Generate a new api key for player ${seat}? The old key stops working.`)) {
      return;
    }
    this.errorMessage = '';
    this.seatApi.regenerateApiKey(seat).subscribe({
      next: ({ apiKey }) => this.presentKey(seat, apiKey),
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not generate a new api key.')
    });
  }

  showKey(seat: number): void {
    this.errorMessage = '';
    this.seatApi.getApiKey(seat).subscribe({
      next: ({ apiKey }) => this.presentKey(seat, apiKey),
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not load the api key.')
    });
  }

  closeKeyDialog(): void {
    this.keyDialog = null;
  }

  pinEnabled(seat: number): boolean {
    return this.seats.find(entry => entry.seat === seat)?.pinEnabled ?? false;
  }

  onPinChange(seat: number, event: Event): void {
    const checkbox = event.target as HTMLInputElement;
    const enabled = checkbox.checked;
    this.errorMessage = '';
    this.savingHumans.add(seat);
    this.seatApi.setPin(seat, enabled).subscribe({
      next: updated => {
        this.seats = this.seats.map(entry => entry.seat === seat
          ? { ...entry, pinEnabled: updated.pinEnabled } : entry);
        this.savingHumans.delete(seat);
        if (updated.pin) {
          this.pinDialog = { seat, pin: updated.pin };
        }
      },
      error: error => {
        checkbox.checked = !enabled;
        this.savingHumans.delete(seat);
        this.errorMessage = this.getErrorMessage(error, 'Could not change the PIN setting.');
      }
    });
  }

  regeneratePin(seat: number): void {
    if (!window.confirm(`Generate a new PIN for player ${seat}? The old PIN stops working.`)) {
      return;
    }
    this.errorMessage = '';
    this.seatApi.regeneratePin(seat).subscribe({
      next: updated => {
        this.seats = this.seats.map(entry => entry.seat === seat
          ? { ...entry, pinEnabled: updated.pinEnabled } : entry);
        this.pinDialog = { seat, pin: updated.pin };
      },
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not generate a new PIN.')
    });
  }

  closePinDialog(): void {
    this.pinDialog = null;
  }

  private presentKey(seat: number, apiKey: string): void {
    this.keyDialog = { seat, apiKey, copied: false };
    navigator.clipboard?.writeText(apiKey).then(
      () => {
        if (this.keyDialog?.apiKey === apiKey) {
          this.keyDialog.copied = true;
        }
      },
      () => undefined
    );
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading = true;
    this.errorMessage = '';
    forkJoin({
      decks: this.deckApi.listDecks(),
      assignments: this.deckApi.getAssignments(),
      seats: this.seatApi.listSeats()
    }).subscribe({
      next: ({ decks, assignments, seats }) => {
        this.decks = decks;
        this.assignments = assignments;
        this.seats = seats;
        this.isLoading = false;
        this.loadModels();
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not load prepared decks and player assignments.');
        this.isLoading = false;
      }
    });
  }

  get canSave(): boolean {
    return !this.isLoading && !this.isSaving && this.assignments.length === 4;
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
