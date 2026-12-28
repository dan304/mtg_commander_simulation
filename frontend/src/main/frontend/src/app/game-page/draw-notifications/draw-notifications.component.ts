import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, Subscription, catchError, exhaustMap, forkJoin, map, of, timer } from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { DrawActionApiService, DrawActionView } from '../../../services/DrawActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';

import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

@Component({
  selector: 'app-draw-notifications',
  standalone: false,
  templateUrl: './draw-notifications.component.html',
  styleUrls: ['./draw-notifications.component.scss']
})
export class DrawNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Output() stateChanged = new EventEmitter<void>();

  actions: DrawActionView[] = [];
  active: DrawActionView | null = null;
  busy = false;
  error = '';
  pollError = '';
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;

  constructor(private readonly api: DrawActionApiService, private readonly auth: AdminAuthService,
              readonly control: PlayerControlService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey'] || changes['players']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.actions = [];
      this.active = null;
      this.busy = false;
      this.error = '';
      this.pollError = '';
      if (this.started) {
        this.startPolling();
      }
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.requests.unsubscribe();
  }

  open(action: DrawActionView): void {
    if (this.busy || action.state === 'DISMISSED') { return; }
    this.active = action;
    this.error = '';
  }

  decide(draw: boolean): void {
    const active = this.active;
    if (!active || this.busy || active.state !== 'LEASED') { return; }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.decide(active, draw, this.slotKey).subscribe({
      next: result => {
        this.busy = false;
        if (result.state === 'COMPLETED') {
          this.replace(result);
          this.active = result;
          this.stateChanged.emit();
        } else {
          this.actions = this.actions.filter(item => item.id !== result.id);
          this.active = null;
        }
      },
      error: error => {
        this.busy = false;
        this.error = this.getError(error, 'Could not submit the draw choice.');
      }
    }));
  }

  closeResult(): void {
    const active = this.active;
    if (!active || active.state !== 'COMPLETED' || this.busy) { return; }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.acknowledge(active, this.slotKey).subscribe({
      next: () => {
        this.busy = false;
        this.actions = this.actions.filter(item => item.id !== active.id);
        this.active = null;
        this.stateChanged.emit();
      },
      error: error => {
        this.busy = false;
        this.error = this.getError(error, 'Could not close the draw result. Please retry.');
      }
    }));
  }

  playerName(seat: number): string {
    return this.players.find(player => player.playerId === seat)?.name ?? `Player ${seat}`;
  }

  private startPolling(): void {
    this.polling.unsubscribe();
    this.polling = new Subscription();
    if (!this.slotKey) { return; }
    const slot = this.slotKey;
    this.polling.add(timer(0, 4000).pipe(
      exhaustMap(() => this.authenticatedSeats().pipe(
        map(seats => seats.length ? forkJoin(seats.map(seat => this.api.pending(slot, seat))).pipe(
          map(results => results.flat())
        ) : of([])),
        exhaustMap(result => result),
        catchError(error => {
          if (slot === this.slotKey) {
            this.pollError = isExpectedEmptyNotificationError(error, this.actions.length > 0 || !!this.active)
              ? '' : this.getError(error, 'Could not load pending draw actions.');
          }
          return EMPTY;
        })
      ))
    ).subscribe(actions => {
      if (slot !== this.slotKey) { return; }
      this.pollError = '';
      this.actions = actions;
      if (this.active) {
        this.active = actions.find(action => action.id === this.active?.id) ?? null;
      } else {
        this.active = actions.find(action => action.state === 'LEASED' || action.state === 'COMPLETED') ?? null;
      }
    }));
  }

  private authenticatedSeats() {
    if (this.auth.isAdminAuthenticated) {
      return of(this.players.filter(player => player.humanPlayer).map(player => player.playerId));
    }
    if (this.control.playerSeat() !== null) {
      return of([this.control.playerSeat()!]);
    }
    return of(this.control.hasProtectedSeats() ? []
      : this.players.filter(player => player.humanPlayer).map(player => player.playerId));
  }

  private replace(action: DrawActionView): void {
    this.actions = [...this.actions.filter(item => item.id !== action.id), action];
  }

  private getError(error: unknown, fallback: string): string {
    const message = (error as { error?: { message?: string; detail?: string } })?.error;
    return message?.detail ?? message?.message ?? fallback;
  }
}
