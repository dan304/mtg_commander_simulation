import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, ViewChild } from '@angular/core';
import { finalize, switchMap } from 'rxjs';
import { AdminMessageTemplate } from '../../entities/AdminMessageTemplate';
import { ActiveGameAdministrationApiService, ActiveGameSummary } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat, PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AiMessageQueueComponent } from './ai-message-queue.component';

@Component({
  selector: 'app-active-game-administration',
  templateUrl: './active-game-administration.component.html',
  styleUrls: ['./active-game-administration.component.scss'],
  standalone: false
})
export class ActiveGameAdministrationComponent implements OnInit {
  @ViewChild(AiMessageQueueComponent) queueComponent?: AiMessageQueueComponent;

  templates: AdminMessageTemplate[] = [];
  aiSeats: PlayerSeat[] = [];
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
  private draftRevision = 0;

  constructor(
    private readonly api: ActiveGameAdministrationApiService,
    private readonly seats: PlayerSeatApiService
  ) {}

  ngOnInit(): void {
    this.loadAdministration();
  }

  loadAdministration(): void {
    this.loadError = '';
    this.seats.listSeats().pipe(
      switchMap(seats => {
        this.aiSeats = seats.filter(seat => !seat.human);
        this.administrationReady = true;
        this.refreshGame();
        if (!this.aiSeats.some(seat => seat.seat === this.targetSeat)) {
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
    this.api.getActiveGame().subscribe({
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
        !this.aiSeats.some(seat => seat.seat === this.targetSeat)) {
      this.sendError = 'Select an AI player and enter a message before sending.';
      return;
    }
    this.sendError = '';
    this.sendStatus = '';
    const draftMessage = this.message;
    const targetSeat = this.targetSeat;
    const draftRevision = this.draftRevision;
    this.sending = true;
    this.api.sendMessage(targetSeat, draftMessage).pipe(
      finalize(() => this.sending = false)
    ).subscribe({
      next: () => {
        if (this.draftRevision === draftRevision && this.message === draftMessage && this.targetSeat === targetSeat) {
          this.message = '';
        }
        this.sendStatus = `Message accepted for Player ${targetSeat}. See the queue for its status.`;
        this.queueComponent?.refresh();
      },
      error: error => {
        this.sendError = this.errorMessage(error, 'Could not send the message. Check the active game and retry.');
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
