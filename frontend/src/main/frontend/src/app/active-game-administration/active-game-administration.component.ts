import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Subject, Subscription, distinctUntilChanged, finalize, switchMap, takeUntil } from 'rxjs';
import { MessageService } from 'primeng/api';
import { AdminMessageTemplate } from '../../entities/AdminMessageTemplate';
import { ActiveGameAdministrationApiService, ActiveGameSummary, FloatingManaState } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat, PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AiMessageQueueComponent } from './ai-message-queue/ai-message-queue.component';
import { AdminAuthService } from '../../services/AdminAuthService';
import { AiConversationSummary } from '../../entities/AiConversationSummary';
import { GameSession } from '../../entities/GameSession';
import { SharedService } from '../shared.service';
import { ActiveSessionService } from '../../services/ActiveSessionService';
import { GameStateApiService } from '../../services/GameStateApiService';

@Component({
  selector: 'app-active-game-administration',
  templateUrl: './active-game-administration.component.html',
  styleUrls: ['./active-game-administration.component.scss'],
  standalone: false
})
export class ActiveGameAdministrationComponent implements OnInit, OnDestroy {
  @ViewChild(AiMessageQueueComponent) queueComponent?: AiMessageQueueComponent;

  templates: AdminMessageTemplate[] = [];
  aiSeats: PlayerSeat[] = [];
  seatConfigurations: PlayerSeat[] = [];
  selectedTemplateId: number | null = null;
  targetSeat: number | null = null;
  message = '';
  game: ActiveGameSummary | null = null;
  gameError = '';
  loadError = '';
  sendError = '';
  sendStatus = '';
  sending = false;
  administrationReady = false;
  isAdminAuthenticated = false;
  activeInteractionKey: string | null = null;
  readonly manaColours = ['W', 'U', 'B', 'R', 'G', 'C'];
  manaSeat: number | null = null;
  manaAmounts: Record<string, number> = { W: 0, U: 0, B: 0, R: 0, G: 0, C: 0 };
  manaState: FloatingManaState | null = null;
  manaBusy = false;
  manaError = '';
  manaStatus = '';

  // Summary panel state
  summaryExpanded = false;
  selectedSummarySeat: number | null = null;
  summaryText = '';
  summaryLoading = false;
  summarySaving = false;
  summaryGenerating = false;
  summaryError = '';
  summaryStatus = '';

  // Save slot management state
  saveSlots: GameSession[] = [];
  slotFilter = '';
  selectedSaveSlot: string | null = null;
  isLoadingSlot = false;
  isDeletingSlot = false;
  showDeleteDialog = false;
  slotError = '';
  slotStatus = '';

  private draftRevision = 0;
  private authSubscription?: Subscription;
  private readonly sessionReset = new Subject<void>();

  constructor(
    private readonly api: ActiveGameAdministrationApiService,
    private readonly seats: PlayerSeatApiService,
    private readonly adminAuth: AdminAuthService,
    private readonly messageService: MessageService,
    private readonly sharedService: SharedService,
    private readonly sessions: ActiveSessionService,
    private readonly gameStates: GameStateApiService
  ) {}

  ngOnInit(): void {
    this.authSubscription = this.adminAuth.isAdminAuthenticated$.subscribe(authenticated => {
      const wasAuthenticated = this.isAdminAuthenticated;
      this.isAdminAuthenticated = authenticated;

      if (authenticated && !wasAuthenticated) {
        // Auth just became true – load administration data
        this.loadAdministration();
      } else if (!authenticated) {
        this.sessionReset.next();
        this.manaState = null;
        this.manaBusy = false;
        this.administrationReady = false;
        this.messageService.add({
          severity: 'warn',
          summary: 'Admin Login Required',
          detail: 'Admin login required to access restricted information and buttons',
          life: 5000
        });
      }
    });
    this.authSubscription.add(this.sessions.changes.pipe(
      distinctUntilChanged((previous, next) => previous.interactionKey === next.interactionKey
        && previous.connected === next.connected && previous.gameVersion === next.gameVersion)
    ).subscribe(state => {
      if (state.connected && state.interactionKey && state.interactionKey === this.activeInteractionKey) {
        if (this.isAdminAuthenticated) { this.refreshGame(); }
        return;
      }
      this.activeInteractionKey = state.connected ? state.interactionKey : null;
      this.sessionReset.next();
      this.draftRevision++;
      this.game = null;
      this.manaState = null;
      this.manaBusy = false;
      this.manaStatus = '';
      this.manaError = '';
      this.message = '';
      this.summaryText = '';
      this.summaryStatus = '';
      this.summaryLoading = false;
      this.summarySaving = false;
      this.summaryGenerating = false;
      this.selectedSummarySeat = null;
      this.sending = false;
      this.showDeleteDialog = false;
      this.gameError = state.connected ? 'The active game changed.' : 'Session updates are disconnected.';
      if (state.connected && this.isAdminAuthenticated) {
        this.refreshGame();
        this.loadSaveSlots();
      }
    }));
  }

  ngOnDestroy(): void {
    this.authSubscription?.unsubscribe();
    this.sessionReset.next();
    this.sessionReset.complete();
  }

  loadAdministration(): void {
    this.loadError = '';
    this.seats.listSeats().pipe(
      switchMap(seats => {
        this.seatConfigurations = seats;
        this.aiSeats = seats.filter(seat => !seat.human);
        this.administrationReady = true;
        this.refreshGame();
        this.loadSaveSlots(); // Load save slots for the dropdown
        if (!this.seatConfigurations.some(seat => seat.seat === this.targetSeat)) {
          this.targetSeat = null;
        }
        return this.api.listTemplates();
      })
    ).subscribe({
      next: templates => this.templates = templates,
      error: error => this.loadError = this.errorMessage(error, 'Could not load seats or message templates.')
    });
  }

  refreshGame(): void {
    this.gameError = '';
    this.api.getActiveGame().pipe(takeUntil(this.sessionReset)).subscribe({
      next: game => {
        this.game = game;
        this.refreshFloatingMana();
      },
      error: error => {
        this.game = null;
        this.gameError = error instanceof HttpErrorResponse && error.status === 404
          ? 'No saved active game is loaded.'
          : this.errorMessage(error, 'Could not load the active game.');
      }
    });
  }

  refreshFloatingMana(): void {
    if (!this.game || !this.isAdminAuthenticated) { return; }
    const slot = this.game.slotKey;
    const key = this.activeInteractionKey;
    this.api.getFloatingMana().pipe(takeUntil(this.sessionReset)).subscribe({
      next: state => {
        if (this.game?.slotKey === slot && state.slotKey === slot && (!key || key === state.interactionKey)) {
          this.manaState = state;
        }
      },
      error: error => {
        if (this.game?.slotKey === slot) {
          this.manaState = null;
          this.manaError = this.errorMessage(error, 'Could not load floating mana.');
        }
      }
    });
  }

  floatingManaText(seat: number): string {
    return Object.entries(this.manaState?.pools[seat] ?? {}).filter(([, amount]) => amount > 0)
      .map(([colour, amount]) => `${colour}: ${amount}`).join(', ') || 'Empty';
  }

  setFloatingManaExpires(seat: number, checkbox: HTMLInputElement): void {
    const state = this.manaState;
    const key = this.activeInteractionKey;
    const expires = checkbox.checked;
    checkbox.checked = state?.floatingManaExpires[seat] ?? true;
    if (this.manaBusy) { return; }
    this.manaError = '';
    this.manaStatus = '';
    if (!this.isAdminAuthenticated || !state || !key || state.interactionKey !== key
        || this.game?.slotKey !== state.slotKey || !(seat in state.pools)) {
      this.manaError = 'Wait for the saved active game before changing mana expiration.';
      return;
    }
    this.manaBusy = true;
    this.api.setFloatingManaExpires(state.slotKey, state.gameVersion, key, seat, expires).pipe(
      takeUntil(this.sessionReset), finalize(() => this.manaBusy = false)
    ).subscribe({
      next: updated => {
        if (this.activeInteractionKey !== key || this.game?.slotKey !== updated.slotKey) { return; }
        this.manaState = updated;
        this.game = { ...this.game, version: updated.gameVersion };
        checkbox.checked = updated.floatingManaExpires[seat];
        this.manaStatus = `Player ${seat}: floating mana ${expires ? 'expires at End Turn' : 'is retained at End Turn'}.`;
      },
      error: error => this.manaError = this.errorMessage(error, 'Could not change floating mana expiration.')
    });
  }

  addFloatingMana(): void {
    if (this.manaBusy) { return; }
    const state = this.manaState;
    const key = this.activeInteractionKey;
    const seat = this.manaSeat;
    this.manaError = '';
    this.manaStatus = '';
    if (!this.isAdminAuthenticated || !state || !key || state.interactionKey !== key
        || this.game?.slotKey !== state.slotKey || seat === null || !(seat in state.pools)) {
      this.manaError = 'Select a player in the saved active game and wait for session updates.';
      return;
    }
    if (this.manaColours.some(colour => !Number.isSafeInteger(this.manaAmounts[colour])
        || this.manaAmounts[colour] < 0 || this.manaAmounts[colour] > 2147483647)) {
      this.manaError = 'Mana amounts must be nonnegative whole numbers no larger than 2147483647.';
      return;
    }
    const mana = Object.fromEntries(Object.entries(this.manaAmounts).filter(([, amount]) => amount > 0));
    if (!Object.keys(mana).length) {
      this.manaError = 'Add at least one mana.';
      return;
    }
    this.manaBusy = true;
    this.api.addFloatingMana(state.slotKey, state.gameVersion, key, seat, mana).pipe(
      takeUntil(this.sessionReset), finalize(() => this.manaBusy = false)
    ).subscribe({
      next: updated => {
        if (this.activeInteractionKey !== key || this.game?.slotKey !== updated.slotKey) { return; }
        this.manaState = updated;
        this.game = { ...this.game, version: updated.gameVersion };
        this.manaAmounts = { W: 0, U: 0, B: 0, R: 0, G: 0, C: 0 };
        this.manaStatus = `Mana added for Player ${seat}. An information-only message was sent; no response is required.`;
        this.queueComponent?.refresh();
      },
      error: error => {
        this.manaError = this.errorMessage(error, 'Could not add floating mana. Refresh the game and retry.');
      }
    });
  }

  selectTemplate(): void {
    const template = this.templates.find(item => item.id === this.selectedTemplateId);
    if (template) {
      this.message = template.content;
      this.markDraftEdited();
    }
  }

  markDraftEdited(): void {
    this.draftRevision++;
  }

  send(): void {
    if (this.sending) {
      return;
    }
    if (this.targetSeat === null || !this.message.trim() ||
        !this.seatConfigurations.some(seat => seat.seat === this.targetSeat)) {
      this.sendError = 'Select a player and enter a message before sending.';
      return;
    }
    if (!this.game) {
      this.sendError = 'Load an active game before sending a message.';
      return;
    }
    this.sendError = '';
    this.sendStatus = '';
    const draftMessage = this.message;
    const targetSeat = this.targetSeat;
    const slotKey = this.game.slotKey;
    const draftRevision = this.draftRevision;
    this.sending = true;
    this.api.sendTextMessage(slotKey, targetSeat, draftMessage, null).pipe(
      finalize(() => this.sending = false)
    ).subscribe({
      next: message => {
        if (this.game?.slotKey === slotKey && this.draftRevision === draftRevision
            && this.message === draftMessage && this.targetSeat === targetSeat) {
          this.message = '';
        }
        this.sendStatus = message.aiResponseStatus === 'FAILED'
          ? `Message saved for Player ${targetSeat}, but the AI response failed. Retry it in the queue.`
          : `Message accepted for Player ${targetSeat}. See the queue for its status.`;
        this.queueComponent?.refresh();
      },
      error: error => {
        this.sendError = this.errorMessage(error, 'Could not send the message. Check the active game and retry.');
      }
    });
  }

  toggleSummary(): void {
    this.summaryExpanded = !this.summaryExpanded;
    if (this.summaryExpanded && this.selectedSummarySeat === null && this.aiSeats.length > 0) {
      // Auto-select first AI seat when expanding
      this.selectedSummarySeat = this.aiSeats[0].seat;
      this.loadSummary();
    }
  }

  selectSummarySeat(seat: number | null): void {
    this.selectedSummarySeat = seat;
    this.summaryError = '';
    this.summaryStatus = '';
    if (seat !== null) {
      this.loadSummary();
    } else {
      this.summaryText = '';
    }
  }

  loadSummary(): void {
    if (this.selectedSummarySeat === null) {return;}

    this.summaryLoading = true;
    this.summaryError = '';
    this.api.getSummary(this.selectedSummarySeat).pipe(takeUntil(this.sessionReset)).subscribe({
      next: (summary: AiConversationSummary) => {
        this.summaryText = summary.summaryText || '';
        this.summaryLoading = false;
      },
      error: (error) => {
        this.summaryError = this.errorMessage(error, 'Could not load summary.');
        this.summaryLoading = false;
      }
    });
  }

  saveSummary(): void {
    if (this.selectedSummarySeat === null || !this.summaryText.trim()) {return;}

    this.summarySaving = true;
    this.summaryError = '';
    this.summaryStatus = '';

    this.api.updateSummary(this.selectedSummarySeat, this.summaryText).pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.summaryStatus = 'Summary saved successfully.';
        this.summarySaving = false;
        setTimeout(() => this.summaryStatus = '', 3000);
      },
      error: (error) => {
        this.summaryError = this.errorMessage(error, 'Could not save summary.');
        this.summarySaving = false;
      }
    });
  }

  generateSummary(): void {
    if (this.selectedSummarySeat === null) {return;}

    this.summaryGenerating = true;
    this.summaryError = '';
    this.summaryStatus = '';

    this.api.generateSummary(this.selectedSummarySeat).pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.summaryStatus = 'Summary generation started. Refresh in a few seconds.';
        this.summaryGenerating = false;
        // Auto-reload after a delay to get the new summary
        setTimeout(() => {
          this.loadSummary();
          this.summaryStatus = '';
        }, 5000);
      },
      error: (error) => {
        this.summaryError = this.errorMessage(error, 'Could not generate summary.');
        this.summaryGenerating = false;
      }
    });
  }

  // Save slot management methods
  loadSaveSlots(): void {
    this.sharedService.getSaveSlots().subscribe({
      next: slots => {
        this.saveSlots = slots;
      },
      error: error => {
        this.slotError = this.errorMessage(error, 'Could not load save slots.');
      }
    });
  }

  getSlotLabel(slot: GameSession): string {
    if (slot.defaultTemplate) {
      return 'Default';
    }
    if (slot.slotKey === 'last_saved') {
      return 'Latest';
    }
    const title = slot.sessionTitle?.trim();
    return title ? title : `Save-${slot.id}`;
  }

  /** Keeps the selected slot listed, so Delete never acts on a hidden slot. */
  get filteredSaveSlots(): GameSession[] {
    const query = this.slotFilter.trim().toLocaleLowerCase();
    return this.saveSlots.filter(slot => slot.slotKey === this.selectedSaveSlot
      || this.getSlotLabel(slot).toLocaleLowerCase().includes(query));
  }

  getSelectedSlotLabel(): string {
    if (!this.selectedSaveSlot) {
      return '';
    }
    const slot = this.saveSlots.find(s => s.slotKey === this.selectedSaveSlot);
    return slot ? this.getSlotLabel(slot) : '';
  }

  canDeleteSelectedSlot(): boolean {
    if (!this.selectedSaveSlot) {
      return false;
    }
    // Prevent deletion of default template and last_saved slots
    const slot = this.saveSlots.find(s => s.slotKey === this.selectedSaveSlot);
    if (!slot) {
      return false;
    }
    return !slot.defaultTemplate && slot.slotKey !== 'last_saved';
  }

  onSaveSlotChange(): void {
    this.slotError = '';
    this.slotStatus = '';
  }

  /** The default template starts a new game instead of selecting an ongoing one. */
  canLoadSelectedSlot(): boolean {
    return this.saveSlots.some(slot => slot.slotKey === this.selectedSaveSlot && !slot.defaultTemplate);
  }

  get activeSlotLabel(): string {
    const slot = this.saveSlots.find(entry => entry.slotKey === this.game?.slotKey);
    return slot ? this.getSlotLabel(slot) : this.game?.slotKey ?? '';
  }

  /** Makes the selected save the active game; every panel and its messages follow that game. */
  loadSaveSlot(): void {
    const slot = this.selectedSaveSlot;
    if (!slot || this.isLoadingSlot || !this.canLoadSelectedSlot()) {
      return;
    }

    const label = this.getSelectedSlotLabel();
    this.isLoadingSlot = true;
    this.slotError = '';
    this.slotStatus = '';

    this.gameStates.load(slot).pipe(finalize(() => this.isLoadingSlot = false)).subscribe({
      next: state => {
        // An auto save is loaded as a working copy with its own slot key.
        this.selectedSaveSlot = state.slotKey;
        this.slotStatus = `"${label}" is now the active game.`;
        this.loadSaveSlots();
        this.refreshGame();
        this.queueComponent?.refresh();
      },
      error: error => this.slotError = this.errorMessage(error, `Could not load "${label}".`)
    });
  }

  confirmDeleteSaveSlot(): void {
    if (!this.selectedSaveSlot || !this.canDeleteSelectedSlot()) {
      return;
    }
    this.showDeleteDialog = true;
  }

  cancelDelete(): void {
    this.showDeleteDialog = false;
  }

  confirmDelete(): void {
    if (!this.selectedSaveSlot || this.isDeletingSlot) {
      return;
    }

    this.isDeletingSlot = true;
    this.slotError = '';
    this.slotStatus = '';

    this.sharedService.deleteSaveSlot(this.selectedSaveSlot).subscribe({
      next: () => {
        this.slotStatus = `Save slot "${this.getSlotLabel(this.saveSlots.find(s => s.slotKey === this.selectedSaveSlot)!)}" deleted successfully.`;
        this.isDeletingSlot = false;
        this.showDeleteDialog = false;
        this.selectedSaveSlot = null;
        this.loadSaveSlots(); // Refresh the list

        setTimeout(() => this.slotStatus = '', 3000);
      },
      error: error => {
        this.slotError = this.errorMessage(error, 'Could not delete save slot.');
        this.isDeletingSlot = false;
        this.showDeleteDialog = false;
      }
    });
  }

  private errorMessage(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse && error.error?.message) {
      return `${fallback} ${error.error.message}`;
    }
    return error instanceof Error ? `${fallback} ${error.message}` : fallback;
  }
}
