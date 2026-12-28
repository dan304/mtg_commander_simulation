import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, Subject, Subscription, catchError, exhaustMap, forkJoin, map, merge, of, switchMap, timer } from 'rxjs';
import { Card } from '../../../entities/Card';
import { Player } from '../../../entities/Player';
import { SearchActionApiService, SearchActionView } from '../../../services/SearchActionApiService';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { ScryCards } from '../searchable-card-stack/searchable-card-stack.component';

import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

@Component({
  selector: 'app-search-notifications',
  standalone: false,
  templateUrl: './search-notifications.component.html',
  styleUrls: ['./search-notifications.component.scss']
})
export class SearchNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Output() stateChanged = new EventEmitter<void>();

  readonly zones: ('stack' | 'top' | 'bottom')[] = ['stack', 'top', 'bottom'];
  readonly labels = { stack: 'Primary candidates', top: 'Selected cards', bottom: 'Fallback candidates' };
  actions: SearchActionView[] = [];
  active: SearchActionView | null = null;
  cards: ScryCards = { stack: [], top: [], bottom: [] };
  busy = false;
  error = '';
  pollError = '';

  private polling = new Subscription();
  private requests = new Subscription();
  private readonly refresh = new Subject<void>();
  private started = false;

  constructor(private readonly api: SearchActionApiService, private readonly adminAuth: AdminAuthService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.busy = false;
      this.actions = [];
      this.active = null;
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

  open(action: SearchActionView): void {
    if (this.busy || action.slotKey !== this.slotKey) {
      return;
    }
    this.error = '';
    this.active = action;
    this.cards = this.toCards(action);
  }

  showField(): void {
    if (!this.busy) {
      this.active = null;
      this.error = '';
    }
  }

  updateCards(cards: ScryCards): void {
    const active = this.active;
    if (!active || this.busy || active.state === 'RESPONDED') {
      return;
    }
    const selected = cards.top.map(card => card.gameInstanceId);
    if (selected.some(id => id === null) || selected.length > active.amount) {
      this.error = 'Choose distinct eligible cards up to the permitted amount.';
      return;
    }
    const fallbackIds = new Set(active.fallbackCandidateIds);
    if (selected.filter(id => id !== null && fallbackIds.has(id)).length > active.fallbackLimit) {
      this.error = `Choose no more than ${active.fallbackLimit} fallback candidate(s).`;
      return;
    }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.update(active, selected as number[]).subscribe({
      next: updated => {
        if (this.active?.id === active.id && this.slotKey === active.slotKey) {
          this.active = updated;
          this.cards = this.toCards(updated);
          this.replace(updated);
        }
        this.busy = false;
      },
      error: error => {
        this.busy = false;
        this.error = this.message(error, 'Could not save the search selection.');
        this.refresh.next();
      }
    }));
  }

  confirm(): void {
    const active = this.active;
    if (!active || this.busy || active.stale || active.state === 'RESPONDED'
        || this.cards.top.length > active.amount) {
      return;
    }
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.complete(active).subscribe({
      next: result => {
        if (this.slotKey === active.slotKey) {
          this.replace(result);
          this.active = null;
        }
        this.busy = false;
      },
      error: error => {
        this.busy = false;
        this.error = this.message(error, 'Could not complete the search.');
        this.refresh.next();
      }
    }));
  }

  playerName(seat: number): string {
    return this.players.find(player => player.playerId === seat)?.name ?? `Player ${seat}`;
  }

  private startPolling(): void {
    this.polling.unsubscribe();
    this.polling = new Subscription();
    const slot = this.slotKey;
    if (!slot) {
      return;
    }
    this.polling.add(merge(timer(0, 5000), this.refresh).pipe(
      exhaustMap(() => this.api.session().pipe(
        switchMap(session => {
          const seats = this.adminAuth.isAdminAuthenticated || session.hasProtectedSeats === false
            ? this.players.filter(player => player.humanPlayer).map(player => player.playerId)
            : session.authenticated && session.seat ? [session.seat] : [];
          return seats.length ? forkJoin(seats.map(seat => this.api.pending(slot, seat))).pipe(
            map(results => results.flat())
          ) : of([]);
        }),
        catchError(error => {
          if (slot === this.slotKey) {
            const expectedEmpty = isExpectedEmptyNotificationError(error, this.actions.length > 0 || !!this.active);
            if ([401, 403, 404, 409].includes(error?.status)) {
              this.actions = [];
              this.active = null;
            }
            this.pollError = expectedEmpty ? '' : this.message(error, 'Could not load pending search actions.');
          }
          return EMPTY;
        })
      ))
    ).subscribe(actions => {
      if (slot !== this.slotKey || this.busy) {
        return;
      }
      this.pollError = '';
      if (this.actions.some(previous => previous.state === 'RESPONDED'
          && !actions.some(action => action.id === previous.id))) {
        this.stateChanged.emit();
      }
      this.actions = actions;
      if (this.active) {
        const updated = actions.find(action => action.id === this.active?.id);
        if (updated) {
          if (updated.version !== this.active.version || updated.stale !== this.active.stale) {
            this.active = updated;
            this.cards = this.toCards(updated);
          }
        } else {
          this.active = null;
          this.error = 'The search is no longer pending. Reload the game if it was completed elsewhere.';
        }
      }
    }));
  }

  private replace(updated: SearchActionView): void {
    this.actions = this.actions.map(action => action.id === updated.id ? updated : action);
  }

  private toCards(action: SearchActionView): ScryCards {
    const all = [...action.primary, ...action.fallback, ...action.selectedCards];
    const cards = new Map(all.map(data => {
      const card = new Card(data.name, data.text ?? '', '', []);
      card.gameInstanceId = data.id;
      card.imagePath = data.imagePath;
      return [data.id, card] as const;
    }));
    const zone = (values: { id: number }[]) => values.map(value => cards.get(value.id))
      .filter((card): card is Card => !!card);
    return { stack: zone(action.primary), top: zone(action.selectedCards), bottom: zone(action.fallback) };
  }

  private message(error: unknown, fallback: string): string {
    if (error && typeof error === 'object' && 'error' in error) {
      const body = error.error;
      if (body && typeof body === 'object' && 'message' in body && typeof body.message === 'string') {
        return body.message;
      }
    }
    return fallback;
  }
}
