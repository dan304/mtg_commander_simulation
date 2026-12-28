import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EMPTY, Subject, Subscription, forkJoin, merge, of, timer } from 'rxjs';
import { catchError, map, switchMap, takeUntil } from 'rxjs/operators';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { DiscardDecision, DiscardDecisionApiService } from '../../../services/DiscardDecisionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { PlayerSeat } from '../../../services/PlayerSeatApiService';
import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';
import { GameToastsModule } from '../../shared/game-toasts/game-toasts.module';

@Component({
  selector: 'app-discard-notifications',
  standalone: true,
  imports: [CommonModule, FormsModule, GameToastsModule],
  templateUrl: './discard-notifications.component.html',
  styles: [`
    :host, .discard-notifications { display: contents; }
    article, details { margin: 8px 0; padding: 12px; border: 1px solid var(--theme-border); }
    .hand-choices { display: flex; flex-wrap: wrap; gap: 12px; }
    label { display: inline-block; margin: 4px 8px 4px 0; }
    button { margin: 4px; }
  `]
})
export class DiscardNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  @Input() seats: PlayerSeat[] = [];
  @Output() stateChanged = new EventEmitter<void>();
  decisions: DiscardDecision[] = [];
  selections: Record<number, number[]> = {};
  reasons: Record<number, string> = {};
  limitDrafts: Record<number, string> = {};
  error = '';
  busy = new Set<number>();
  availableSeats: PlayerSeat[] = [];
  activeId: number | null = null;
  limitsOpen = false;
  private readonly refresh = new Subject<void>();
  private readonly reset = new Subject<void>();
  private readonly subscriptions = new Subscription();

  constructor(private readonly api: DiscardDecisionApiService,
              readonly auth: AdminAuthService, private readonly control: PlayerControlService) {}

  get targets(): PlayerSeat[] {
    const seats = this.players.length
      ? this.players.map(player => ({ seat: player.playerId, human: player.humanPlayer }))
      : this.seats;
    return seats.filter(seat => this.auth.isAdminAuthenticated || (seat.human && this.control.canUseSeat(seat.seat)));
  }

  get active(): DiscardDecision | null {
    return this.decisions.find(decision => decision.id === this.activeId) ?? null;
  }

  ngOnInit(): void {
    this.subscriptions.add(merge(timer(0, 5000), this.refresh).pipe(
      switchMap(() => {
        const targets = this.targets;
        if (!this.slotKey || !targets.length) {return of([]);}
        const participants = this.players.length ? of(targets) : this.api.seats(this.slotKey).pipe(
          map(ids => targets.filter(seat => ids.includes(seat.seat)))
        );
        return participants.pipe(
          switchMap(seats => {
            this.availableSeats = seats;
            return seats.length ? forkJoin(seats.map(seat => forkJoin({
              decisions: this.api.pending(this.slotKey, seat.seat, this.auth.isAdminAuthenticated),
              limit: this.auth.isAdminAuthenticated ? this.api.handLimit(this.slotKey, seat.seat) : of({ maximum: null }),
              seat: of(seat.seat)
            }))) : of([]);
          }),
          takeUntil(this.reset),
          catchError(error => {
            const expectedEmpty = isExpectedEmptyNotificationError(error, this.decisions.length > 0);
            this.error = expectedEmpty ? '' : 'Could not load discards or hand limits. Check your session and refresh.';
            if (!expectedEmpty) {console.error(this.error, error);}
            return EMPTY;
          })
        );
      })
    ).subscribe(results => {
      const previous = new Map(this.decisions.map(decision => [decision.id, decision.version]));
      this.decisions = results.flatMap(result => result.decisions);
      if (!this.active) {this.activeId = null;}
      results.forEach(result => {
        if (this.limitDrafts[result.seat] === undefined) {
          this.limitDrafts[result.seat] = result.limit.maximum === null ? '' : String(result.limit.maximum);
        }
      });
      this.decisions.forEach(decision => {
        if (decision.state === 'RESPONDED' || previous.get(decision.id) !== decision.version) {
          this.selections[decision.id] = [...decision.selected];
        } else {
          this.selections[decision.id] ??= [...decision.selected];
        }
      });
      this.error = '';
    }));
    this.subscriptions.add(this.auth.isAdminAuthenticated$.subscribe(() => {
      this.reset.next();
      this.decisions = [];
      this.selections = {};
      this.reasons = {};
      this.busy.clear();
      this.availableSeats = [];
      this.activeId = null;
      this.limitsOpen = false;
      this.refresh.next();
    }));
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.reset.next();
      this.decisions = [];
      this.selections = {};
      this.reasons = {};
      this.limitDrafts = {};
      this.availableSeats = [];
      this.activeId = null;
      this.limitsOpen = false;
      this.busy.clear();
      this.error = '';
      this.refresh.next();
    }
  }

  ngOnDestroy(): void {
    this.reset.next();
    this.subscriptions.unsubscribe();
    this.reset.complete();
    this.refresh.complete();
  }

  canSelect(decision: DiscardDecision): boolean {
    return decision.state === 'PROPOSED' && this.targets.some(seat => seat.seat === decision.seat && seat.human)
      && this.control.canUseSeat(decision.seat);
  }

  toggle(decision: DiscardDecision, id: number): void {
    const selected = this.selections[decision.id] ?? [];
    this.selections[decision.id] = selected.includes(id) ? selected.filter(value => value !== id) : [...selected, id];
  }

  submit(decision: DiscardDecision): void {
    const selected = this.selections[decision.id] ?? [];
    if (!this.canSelect(decision) || this.busy.has(decision.id)) {return;}
    if (selected.length < decision.minimum || selected.length > decision.maximum) {
      this.error = `Select ${decision.minimum} to ${decision.maximum} cards.`;
      return;
    }
    this.busy.add(decision.id);
    this.subscriptions.add(this.api.select(decision, selected).pipe(takeUntil(this.reset)).subscribe({
      next: () => this.completed(decision.id),
      error: error => this.failed(decision.id, error)
    }));
  }

  resolve(decision: DiscardDecision, command: 'approve' | 'deny' | 'resend'): void {
    if (!this.auth.isAdminAuthenticated || this.busy.has(decision.id)) {return;}
    const reason = this.reasons[decision.id]?.trim() ?? '';
    if (command === 'deny' && !reason) {this.error = 'Enter a reason for denying the discard.'; return;}
    this.busy.add(decision.id);
    this.subscriptions.add(this.api.resolve(decision, command, reason).pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        delete this.selections[decision.id];
        this.completed(decision.id);
      },
      error: error => this.failed(decision.id, error)
    }));
  }

  setLimit(seat: number): void {
    const draft = this.limitDrafts[seat]?.trim() ?? '';
    if (draft && (!/^\d+$/.test(draft) || Number(draft) > 999)) {
      this.error = 'Use a whole number from 0 to 999, or leave blank for unlimited.';
      return;
    }
    if (!this.auth.isAdminAuthenticated || this.busy.has(-seat)) {return;}
    this.busy.add(-seat);
    this.subscriptions.add(this.api.setHandLimit(this.slotKey, seat, draft ? Number(draft) : null)
      .pipe(takeUntil(this.reset)).subscribe({
        next: () => this.completed(-seat),
        error: error => this.failed(-seat, error)
      }));
  }

  private completed(id: number): void {
    this.busy.delete(id);
    this.error = '';
    this.refresh.next();
    this.stateChanged.emit();
  }

  private failed(id: number, error: unknown): void {
    this.busy.delete(id);
    this.error = 'Could not update the discard or hand limit. Refresh; the hand, action, or session may have changed.';
    console.error(this.error, error);
  }
}
