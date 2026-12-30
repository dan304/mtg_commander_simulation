import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, inject }
  from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EMPTY, Observable, Subscription, catchError, exhaustMap, timer } from 'rxjs';
import { CombatActionApiService, CombatReview } from '../../../services/CombatActionApiService';
import { combatError } from '../../game-page/combat/combat-error';

@Component({
  selector: 'app-combat-review',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './combat-review.component.html',
  styleUrls: ['./combat-review.component.scss']
})
export class CombatReviewComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() seats: { seat: number; human: boolean }[] = [];
  @Output() stateChanged = new EventEmitter<void>();
  private readonly api = inject(CombatActionApiService);
  reviews: CombatReview[] = [];
  promptSeat: number | null = null;
  reasons: Record<number, string> = {};
  busy = false;
  error = '';
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.reviews = [];
      this.reasons = {};
      this.busy = false;
      this.error = '';
      if (this.started) { this.startPolling(); }
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.requests.unsubscribe();
  }

  get humanSeats(): number[] {
    return this.seats.filter(seat => seat.human).map(seat => seat.seat);
  }

  heading(review: CombatReview): string {
    return `${review.action.type === 'DECLARE_ATTACKERS' ? 'Attack' : 'Blocks'}: Player ${review.action.seat}`;
  }

  ask(): void {
    if (this.busy || this.promptSeat === null) { return; }
    this.run(this.api.prompt(this.slotKey, this.promptSeat), 'Could not ask for attackers.');
  }

  decide(review: CombatReview, approve: boolean): void {
    if (this.busy) { return; }
    this.run(this.api.review(this.slotKey, review.action, approve, this.reasons[review.action.id] ?? ''),
      'Could not review the combat declaration.');
  }

  private run(request: Observable<unknown>, fallback: string): void {
    const slot = this.slotKey;
    this.busy = true;
    this.error = '';
    this.requests.add(request.subscribe({
      next: () => {
        this.busy = false;
        if (slot === this.slotKey) {
          this.startPolling();
          this.stateChanged.emit();
        }
      },
      error: error => {
        this.busy = false;
        this.error = combatError(error, fallback);
      }
    }));
  }

  private startPolling(): void {
    this.polling.unsubscribe();
    this.polling = new Subscription();
    if (!this.slotKey) { return; }
    const slot = this.slotKey;
    this.polling.add(timer(0, 4000).pipe(exhaustMap(() => this.api.reviews(slot).pipe(catchError(error => {
      this.error = combatError(error, 'Could not load combat declarations.');
      return EMPTY;
    })))).subscribe(reviews => this.reviews = reviews));
  }
}
