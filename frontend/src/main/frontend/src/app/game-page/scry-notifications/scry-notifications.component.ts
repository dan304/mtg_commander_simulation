import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, Observable, Subject, Subscription, catchError, exhaustMap, forkJoin, map, merge, of, switchMap, throwError, timer } from 'rxjs';
import { Card } from '../../../entities/Card';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { HumanScryApiService, LibraryActionResult, LibraryActionStartResult, ScryLayout, ScryView } from '../../../services/HumanScryApiService';
import { ScryCards } from '../searchable-card-stack/searchable-card-stack.component';

import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

@Component({
  selector: 'app-scry-notifications',
  standalone: false,
  templateUrl: './scry-notifications.component.html',
  styleUrls: ['./scry-notifications.component.scss']
})
export class ScryNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Input() action: 'scry' | 'surveil' = 'scry';
  @Output() completed = new EventEmitter<LibraryActionResult & { slotKey: string; seat: number }>();

  get actionName(): string { return this.action === 'surveil' ? 'Surveil' : 'Scry'; }
  get destinationName(): string { return this.action === 'surveil' ? 'graveyard' : 'bottom'; }
  get zoneLabels(): Record<'stack' | 'top' | 'bottom', string> {
    return { stack: 'Stack', top: 'Top', bottom: this.action === 'surveil' ? 'Graveyard' : 'Bottom' };
  }

  scries: ScryView[] = [];
  active: ScryView | null = null;
  cards: ScryCards = { stack: [], top: [], bottom: [] };
  busy = false;
  error = '';
  pollError = '';
  private polling = new Subscription();
  private requests = new Subscription();
  private readonly refresh = new Subject<void>();
  private started = false;

  constructor(private readonly api: HumanScryApiService, private readonly auth: AdminAuthService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.busy = false;
      this.scries = [];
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

  start(player: Player, amount: number, gameVersion: number): Observable<LibraryActionStartResult> {
    if (player.deck.some(card => card.gameInstanceId === null)) {
      return throwError(() => new Error(`Save the game before starting a ${this.action}.`));
    }
    return this.api.start(this.slotKey, gameVersion, player.playerId, amount,
      player.deck.map(card => card.gameInstanceId!), this.action, this.auth.isAdminAuthenticated).pipe(
      map(scry => {
        if ('slotKey' in scry && scry.slotKey === this.slotKey) {
          this.scries = [...this.scries.filter(existing => existing.id !== scry.id), scry];
        }
        return scry;
      })
    );
  }

  open(scry: ScryView): void {
    if (this.busy || scry.slotKey !== this.slotKey) {
      return;
    }
    this.error = '';
    this.active = scry;
    this.cards = this.toCards(scry);
  }

  showField(): void {
    if (!this.busy) {
      this.active = null;
      this.error = '';
    }
  }

  updateCards(cards: ScryCards): void {
    const active = this.active;
    if (!active || this.busy) {
      return;
    }
    this.busy = true;
    this.error = '';
    const request = this.action === 'scry' ? this.api.update(active, this.layout(active, cards))
      : this.api.update(active, this.layout(active, cards), this.action);
    this.requests.add(request.subscribe({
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
        this.error = this.message(error, `Could not save the ${this.action} arrangement.`);
        this.refresh.next();
      }
    }));
  }

  confirm(): void {
    const active = this.active;
    if (!active || this.busy || active.stale || this.cards.stack.length) {
      return;
    }
    this.busy = true;
    this.error = '';
    const request = this.action === 'scry' ? this.api.complete(active, this.layout(active, this.cards))
      : this.api.complete(active, this.layout(active, this.cards), this.action);
    this.requests.add(request.subscribe({
      next: result => {
        if (this.slotKey === active.slotKey) {
          this.scries = this.scries.filter(scry => scry.id !== active.id);
          this.active = null;
          this.completed.emit({ slotKey: active.slotKey, seat: active.seat, ...result });
        }
        this.busy = false;
      },
      error: error => {
        this.busy = false;
        this.error = this.message(error, `Could not complete the ${this.action}.`);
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
          const seats = this.auth.isAdminAuthenticated
            ? this.players.filter(player => player.humanPlayer).map(player => player.playerId)
            : session.authenticated && session.seat ? [session.seat]
              : this.action === 'surveil' && session.hasProtectedSeats === false
                ? this.players.filter(player => player.humanPlayer).map(player => player.playerId) : [];
          return seats.length ? forkJoin(seats.map(seat => this.action === 'scry'
            ? this.api.pending(slot, seat) : this.api.pending(slot, seat, this.action))).pipe(
            map(results => results.flat())
          ) : of([]);
        }),
        catchError(error => {
          if (slot === this.slotKey) {
            const expectedEmpty = isExpectedEmptyNotificationError(error, this.scries.length > 0 || !!this.active);
            if ([401, 403, 404, 409].includes(error?.status)) {
              this.scries = [];
              this.active = null;
            }
            const fallback = error?.status === 404
              ? `${this.actionName} notifications are unavailable. Check that the backend is up to date and a game is active.`
              : `Could not load pending ${this.action} actions.`;
            this.pollError = expectedEmpty ? '' : this.message(error, fallback);
          }
          return EMPTY;
        })
      ))
    ).subscribe(scries => {
      if (slot !== this.slotKey || this.busy) {
        return;
      }
      this.pollError = '';
      this.scries = scries;
      if (this.active) {
        const updated = scries.find(scry => scry.id === this.active?.id);
        if (updated) {
          if (updated.version !== this.active.version || updated.stale !== this.active.stale) {
            this.active = updated;
            this.cards = this.toCards(updated);
          }
        } else {
          this.active = null;
          this.error = `The ${this.action} is no longer pending. Reload the game if it was completed elsewhere.`;
        }
      }
    }));
  }

  private replace(updated: ScryView): void {
    this.scries = this.scries.map(scry => scry.id === updated.id ? updated : scry);
  }

  private toCards(scry: ScryView): ScryCards {
    const cards = new Map(scry.cards.map(data => {
      const card = new Card(data.name, '', '', []);
      card.gameInstanceId = data.id;
      card.imagePath = data.imagePath;
      return [data.id, card] as const;
    }));
    const zone = (ids: number[]) => ids.map(id => cards.get(id)).filter((card): card is Card => !!card);
    return { stack: zone(scry.stack), top: zone(scry.top),
      bottom: zone(this.action === 'surveil' ? scry.graveyard ?? [] : scry.bottom) };
  }

  private layout(scry: ScryView, cards: ScryCards): ScryLayout {
    const ids = (zone: Card[]) => zone.map(card => card.gameInstanceId!);
    return { version: scry.version, stack: ids(cards.stack), top: ids(cards.top), bottom: ids(cards.bottom) };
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
