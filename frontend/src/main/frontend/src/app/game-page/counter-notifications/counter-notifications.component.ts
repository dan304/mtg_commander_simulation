import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, Subscription, catchError, exhaustMap, forkJoin, map, of, timer } from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { COUNTER_TYPES, CounterAction, CounterActionApiService, counterStackSummary }
  from '../../../services/CounterActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

interface CounterRevisionDraft {
  counterType: string;
  counterName: string;
  amount: number;
  reason: string;
  cardIds: Set<number>;
}

@Component({
  selector: 'app-counter-notifications',
  standalone: false,
  templateUrl: './counter-notifications.component.html'
})
export class CounterNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Input() gameVersion = 0;
  @Output() stateChanged = new EventEmitter<void>();
  readonly counterTypes = COUNTER_TYPES;
  readonly stackSummary = counterStackSummary;
  actions: CounterAction[] = [];
  active: CounterAction | null = null;
  error = '';
  pollError = '';
  busy = false;
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;
  private drafts = new Map<string, CounterRevisionDraft>();
  private postponed = new Set<string>();

  constructor(private readonly api: CounterActionApiService, private readonly auth: AdminAuthService,
              private readonly control: PlayerControlService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.drafts.clear();
      this.postponed.clear();
    }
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

  draft(action: CounterAction): CounterRevisionDraft {
    const key = this.revisionKey(action);
    let draft = this.drafts.get(key);
    if (!draft) {
      draft = { counterType: action.counterType, counterName: action.counterName, amount: action.amount,
        reason: 'Revised as requested.', cardIds: new Set(action.cardIds) };
      this.drafts.set(key, draft);
    }
    return draft;
  }

  targetCards(): { id: number; label: string }[] {
    return this.players.flatMap(player => [...player.battlefield, ...player.lands]
      .filter(card => card.gameInstanceId !== null && card.gameInstanceId !== undefined)
      .map(card => ({ id: card.gameInstanceId!,
        label: `Player ${player.playerId}: ${card.getName()} (#${card.gameInstanceId})` })));
  }

  toggleTarget(action: CounterAction, id: number): void {
    const ids = this.draft(action).cardIds;
    if (!ids.delete(id)) { ids.add(id); }
  }

  postpone(): void {
    if (this.active) { this.postponed.add(this.revisionKey(this.active)); }
    this.active = null;
    this.error = '';
  }

  resubmit(): void {
    const action = this.active;
    const slot = this.slotKey;
    if (!action || this.busy || action.state !== 'TRY_AGAIN') { return; }
    const draft = this.draft(action);
    const cardIds = this.targetCards().map(card => card.id).filter(id => draft.cardIds.has(id));
    const counterName = (draft.counterType === 'Other' ? draft.counterName : draft.counterType).trim();
    if (!cardIds.length || !counterName || !draft.reason.trim()
        || !Number.isInteger(draft.amount) || draft.amount < 1 || draft.amount > 99) {
      this.error = 'Choose at least one card, a counter name, an amount from 1 to 99 and a reason.';
      return;
    }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.revise(slot, this.gameVersion, action, {
      cardIds, counterType: draft.counterType, counterName, amount: draft.amount, reason: draft.reason.trim()
    }).subscribe({
      next: () => {
        this.busy = false;
        if (slot !== this.slotKey) { return; }
        this.drafts.delete(this.revisionKey(action));
        this.actions = this.actions.filter(item => item.id !== action.id);
        this.active = null;
      },
      error: error => {
        this.busy = false;
        this.error = this.getError(error, 'Could not resubmit the counter request.');
      }
    }));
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
        this.error = this.getError(error, 'Could not submit the counter choice.');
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
        this.error = this.getError(error, 'Could not acknowledge the counter result.');
      }
    }));
  }

  cardNames(action: CounterAction): string {
    return action.cardIds.map(id => {
      const card = this.players.flatMap(player => [...player.battlefield, ...player.lands])
        .find(candidate => candidate.gameInstanceId === id);
      return card ? `${card.getName()} (#${id})` : `Card #${id}`;
    }).join(', ');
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
            ? '' : this.getError(error, 'Could not load counter actions.');
        }
        return EMPTY;
      }));
    })).subscribe(actions => {
      if (slot !== this.slotKey) { return; }
      this.pollError = '';
      this.actions = actions;
      this.active = this.active ? actions.find(action => action.id === this.active?.id) ?? null
        : actions.find(action => action.state === 'LEASED' || action.state === 'COMPLETED'
          || (action.state === 'TRY_AGAIN' && !this.postponed.has(this.revisionKey(action)))) ?? null;
    }));
  }

  private revisionKey(action: CounterAction): string {
    return `${action.id}:${action.version}`;
  }

  private getError(error: unknown, fallback: string): string {
    const message = (error as { error?: { message?: string; detail?: string } })?.error;
    return message?.detail ?? message?.message ?? fallback;
  }
}
