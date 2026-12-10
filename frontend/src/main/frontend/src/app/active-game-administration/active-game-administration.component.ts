import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { switchMap } from 'rxjs';
import { AdminMessageTemplate } from '../../entities/AdminMessageTemplate';
import { ActiveGameAdministrationApiService, ActiveGameSummary } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat, PlayerSeatApiService } from '../../services/PlayerSeatApiService';

@Component({
  selector: 'app-active-game-administration',
  templateUrl: './active-game-administration.component.html',
  styleUrls: ['./active-game-administration.component.scss'],
  standalone: false
})
export class ActiveGameAdministrationComponent implements OnInit {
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
    }
  }

  send(): void {
    if (this.sending || this.targetSeat === null || !this.message.trim() ||
        !this.aiSeats.some(seat => seat.seat === this.targetSeat)) {
      this.sendError = 'Select an AI player and enter a message before sending.';
      return;
    }
    this.sending = true;
    this.sendError = '';
    this.sendStatus = '';
    this.api.sendMessage(this.targetSeat, this.message).subscribe({
      next: () => {
        this.sending = false;
        this.sendStatus = 'The endpoint accepted the request; AI delivery has not been verified.';
      },
      error: error => {
        this.sending = false;
        this.sendError = error instanceof HttpErrorResponse && error.status === 404
          ? 'Message delivery is not implemented yet. Your message was not sent.'
          : this.errorMessage(error, 'Could not send the message. Delivery was not confirmed.');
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
