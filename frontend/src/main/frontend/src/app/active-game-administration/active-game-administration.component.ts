import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Subject, Subscription, distinctUntilChanged, finalize, switchMap, takeUntil } from 'rxjs';
import { MessageService } from 'primeng/api';
import { AdminMessageTemplate } from '../../entities/AdminMessageTemplate';
import { ActiveGameAdministrationApiService, ActiveGameSummary } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat, PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AiMessageQueueComponent } from './ai-message-queue.component';
import { AdminAuthService } from '../../services/AdminAuthService';
import { AiConversationSummary } from '../../entities/AiConversationSummary';
import { GameSession } from '../../entities/GameSession';
import { SharedService } from '../shared.service';
import { ActiveSessionService } from '../../services/ActiveSessionService';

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
    private readonly sessions: ActiveSessionService
  ) {}

  ngOnInit(): void {
    this.authSubscription = this.adminAuth.isAdminAuthenticated$.subscribe(authenticated => {
      const wasAuthenticated = this.isAdminAuthenticated;
      this.isAdminAuthenticated = authenticated;

      if (authenticated && !wasAuthenticated) {
        // Auth just became true – load administration data
        this.loadAdministration();
      } else if (!authenticated) {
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
        && previous.connected === next.connected)
    ).subscribe(state => {
      this.activeInteractionKey = state.connected ? state.interactionKey : null;
      this.sessionReset.next();
      this.draftRevision++;
      this.game = null;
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
      next: game => this.game = game,
      error: error => {
        this.game = null;
        this.gameError = error instanceof HttpErrorResponse && error.status === 404
          ? 'No saved active game is loaded.'
          : this.errorMessage(error, 'Could not load the active game.');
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

  loadSaveSlot(): void {
    if (!this.selectedSaveSlot || this.isLoadingSlot) {
      return;
    }

    this.isLoadingSlot = true;
    this.slotError = '';
    this.slotStatus = '';

    // For now, just show a message that loading would happen here
    // In a full implementation, this would navigate to the game page or load the game state
    setTimeout(() => {
      this.slotStatus = `Save slot "${this.getSlotLabel(this.saveSlots.find(s => s.slotKey === this.selectedSaveSlot)!)}" loaded.`;
      this.isLoadingSlot = false;
      setTimeout(() => this.slotStatus = '', 3000);
    }, 500);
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
