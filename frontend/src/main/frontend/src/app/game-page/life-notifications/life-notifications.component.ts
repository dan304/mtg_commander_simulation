import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, Subscription, catchError, exhaustMap, forkJoin, map, of, timer } from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { LifeAction, LifeActionApiService } from '../../../services/LifeActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

@Component({
  selector: 'app-life-notifications',
  standalone: false,
  templateUrl: './life-notifications.component.html'
})
export class LifeNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Output() stateChanged = new EventEmitter<void>();
  actions: LifeAction[] = [];
  active: LifeAction | null = null;
  error = '';
  pollError = '';
  busy = false;
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;

  constructor(private readonly api: LifeActionApiService, private readonly auth: AdminAuthService,
              private readonly control: PlayerControlService) {}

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
      this.error = '';
      this.pollError = '';
      this.busy = false;
      if (this.started) { this.startPolling(); }
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.requests.unsubscribe();
  }

  choose(accept: boolean): void {
    const action = this.active;
    const slot = this.slotKey;
    if (!action || this.busy || action.state !== 'LEASED') { return; }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.choose(slot, action, accept).subscribe({
      next: result => {
        this.busy = false;
        if (slot !== this.slotKey) { return; }
        if (result.state === 'COMPLETED') {
          this.actions = [...this.actions.filter(item => item.id !== result.id), result];
          this.active = result;
          this.stateChanged.emit();
        } else {
          this.actions = this.actions.filter(item => item.id !== action.id);
          this.active = null;
        }
      },
      error: error => {
        this.busy = false;
        this.error = this.getError(error, 'Could not submit the life choice.');
      }
    }));
  }

  closeResult(): void {
    const action = this.active;
    const slot = this.slotKey;
    if (!action || this.busy || action.state !== 'COMPLETED') { return; }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.acknowledge(slot, action).subscribe({
      next: () => {
        this.busy = false;
        if (slot !== this.slotKey) { return; }
        this.actions = this.actions.filter(item => item.id !== action.id);
        this.active = null;
        this.stateChanged.emit();
      },
      error: error => {
        this.busy = false;
        this.error = this.getError(error, 'Could not acknowledge the life result.');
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
    this.polling.add(timer(0, 4000).pipe(exhaustMap(() => {
      const seats = this.auth.isAdminAuthenticated
        ? this.players.filter(player => player.humanPlayer).map(player => player.playerId)
        : this.control.playerSeat() !== null ? [this.control.playerSeat()!]
          : this.control.hasProtectedSeats() ? []
            : this.players.filter(player => player.humanPlayer).map(player => player.playerId);
      return (seats.length ? forkJoin(seats.map(seat => this.api.pending(slot, seat))).pipe(
        map(results => results.flat())) : of([])).pipe(catchError(error => {
        if (slot === this.slotKey) {
          this.pollError = isExpectedEmptyNotificationError(error, this.actions.length > 0 || !!this.active)
            ? '' : this.getError(error, 'Could not load life actions.');
        }
        return EMPTY;
      }));
    })).subscribe(actions => {
      if (slot !== this.slotKey) { return; }
      this.pollError = '';
      this.actions = actions;
      this.active = this.active ? actions.find(action => action.id === this.active?.id) ?? null
        : actions.find(action => action.state === 'LEASED' || action.state === 'COMPLETED') ?? null;
    }));
  }

  private getError(error: unknown, fallback: string): string {
    const message = (error as { error?: { message?: string; detail?: string } })?.error;
    return message?.detail ?? message?.message ?? fallback;
  }
}
