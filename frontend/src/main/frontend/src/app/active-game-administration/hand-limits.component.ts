import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, OnDestroy, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription, forkJoin, map, of, switchMap } from 'rxjs';
import { DiscardDecisionApiService } from '../../services/DiscardDecisionApiService';
import { PlayerSeat } from '../../services/PlayerSeatApiService';

/** Administrator button and dialog for the maximum hand size of each player. */
@Component({
  selector: 'app-hand-limits',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hand-limits.component.html',
  styles: [`
    :host { display: block; margin-top: 0.5rem; }
    label { display: inline-block; margin: 4px 8px 4px 0; }
    button { margin: 4px; }
  `]
})
export class HandLimitsComponent implements OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() seats: PlayerSeat[] = [];
  @Output() stateChanged = new EventEmitter<void>();
  open = false;
  loading = false;
  saving = false;
  limits: { seat: number; draft: string }[] = [];
  error = '';
  private requests = new Subscription();

  constructor(private readonly api: DiscardDecisionApiService) {}

  ngOnChanges(changes: { slotKey?: unknown }): void {
    if (changes.slotKey) { this.close(); }
  }

  ngOnDestroy(): void {
    this.requests.unsubscribe();
  }

  show(): void {
    this.close();
    this.open = true;
    this.loading = true;
    const slot = this.slotKey;
    this.requests.add(this.api.seats(slot).pipe(
      switchMap(ids => {
        const players = this.seats.filter(seat => ids.includes(seat.seat));
        return players.length ? forkJoin(players.map(player => this.api.handLimit(slot, player.seat).pipe(
          map(limit => ({ seat: player.seat, draft: limit.maximum === null ? '' : String(limit.maximum) }))
        ))) : of([]);
      })
    ).subscribe({
      next: limits => {
        this.limits = limits;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'Could not load the hand limits. Check your session and reopen this dialog.';
      }
    }));
  }

  close(): void {
    this.requests.unsubscribe();
    this.requests = new Subscription();
    this.open = false;
    this.loading = false;
    this.saving = false;
    this.limits = [];
    this.error = '';
  }

  apply(limit: { seat: number; draft: string }): void {
    const draft = limit.draft.trim();
    if (draft && (!/^\d+$/.test(draft) || Number(draft) > 999)) {
      this.error = 'Use a whole number from 0 to 999, or leave blank for unlimited.';
      return;
    }
    if (this.saving) { return; }
    this.saving = true;
    this.error = '';
    this.requests.add(this.api.setHandLimit(this.slotKey, limit.seat, draft ? Number(draft) : null).subscribe({
      next: () => {
        this.saving = false;
        this.stateChanged.emit();
      },
      error: () => {
        this.saving = false;
        this.error = 'Could not update the hand limit. The hand, action, or session may have changed.';
      }
    }));
  }
}
