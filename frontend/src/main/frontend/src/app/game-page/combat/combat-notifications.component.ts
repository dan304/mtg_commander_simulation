import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges }
  from '@angular/core';
import { EMPTY, Observable, Subscription, catchError, exhaustMap, forkJoin, map, of, switchMap, take, timer }
  from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { CombatAction, CombatActionApiService } from '../../../services/CombatActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { GameToastsModule } from '../../shared/game-toasts/game-toasts.module';
import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';
import { AttackDialogComponent } from './attack-dialog.component';
import { BlockDialogComponent } from './block-dialog.component';
import { combatError } from './combat-error';

@Component({
  selector: 'app-combat-notifications',
  standalone: true,
  imports: [CommonModule, GameToastsModule, AttackDialogComponent, BlockDialogComponent],
  templateUrl: './combat-notifications.component.html'
})
export class CombatNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  /** Persists unsaved board changes so the dialogs show the current cards. */
  @Input() saveBoard: () => Observable<unknown> = () => of(null);
  @Output() stateChanged = new EventEmitter<void>();
  actions: CombatAction[] = [];
  attack: { seat: number; actionId: number | null } | null = null;
  block: CombatAction | null = null;
  error = '';
  pollError = '';
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;

  constructor(private readonly api: CombatActionApiService, private readonly auth: AdminAuthService,
              private readonly control: PlayerControlService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    // A board save replaces the player objects, which must not close an open dialog.
    if (changes['slotKey']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.actions = [];
      this.attack = null;
      this.block = null;
      this.error = '';
      this.pollError = '';
      if (this.started) { this.startPolling(); }
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.requests.unsubscribe();
  }

  get openActions(): CombatAction[] {
    return this.actions.filter(action => action.state === 'LEASED');
  }

  openAttack(seat: number): void {
    const slot = this.slotKey;
    if (!slot) { return; }
    this.error = '';
    this.requests.add(this.saveBoard().pipe(take(1), switchMap(() => this.api.pending(slot, seat))).subscribe({
      next: actions => {
        if (slot !== this.slotKey) { return; }
        const existing = actions.find(action => action.type === 'DECLARE_ATTACKERS');
        if (existing && existing.state !== 'LEASED') {
          this.error = 'Your attack declaration already awaits the administrator.';
          return;
        }
        this.block = null;
        this.attack = { seat, actionId: existing?.id ?? null };
      },
      error: error => this.error = combatError(error, 'Could not open the attacker selection.')
    }));
  }

  open(action: CombatAction): void {
    if (action.type === 'DECLARE_ATTACKERS') {
      this.openAttack(action.seat);
      return;
    }
    const slot = this.slotKey;
    this.error = '';
    this.requests.add(this.saveBoard().pipe(take(1)).subscribe({
      next: () => {
        if (slot !== this.slotKey) { return; }
        this.attack = null;
        this.block = action;
      },
      error: error => this.error = combatError(error, 'Could not open the blocker selection.')
    }));
  }

  finish(): void {
    const finished = this.attack ? { seat: this.attack.seat, type: 'DECLARE_ATTACKERS' }
      : this.block ? { seat: this.block.seat, type: 'DECLARE_BLOCKERS' } : null;
    if (finished) {
      this.actions = this.actions.filter(action => action.seat !== finished.seat || action.type !== finished.type);
    }
    this.attack = null;
    this.block = null;
    this.startPolling();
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
          this.pollError = isExpectedEmptyNotificationError(error, this.actions.length > 0)
            ? '' : combatError(error, 'Could not load combat actions.');
        }
        return EMPTY;
      }));
    })).subscribe(actions => {
      if (slot !== this.slotKey) { return; }
      this.pollError = '';
      // An approved attack taps the attackers, so the board has to be reloaded.
      const resolved = this.actions.some(previous => previous.type === 'DECLARE_ATTACKERS'
        && previous.state === 'PROPOSED' && !actions.some(action => action.id === previous.id));
      this.actions = actions;
      if (resolved) { this.stateChanged.emit(); }
    }));
  }
}
