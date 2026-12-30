import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { Subscription } from 'rxjs';
import { AttackOptions, CombatActionApiService, CombatCard } from '../../../services/CombatActionApiService';
import { CombatCardAction, CombatCardAreaComponent } from './combat-card-area.component';
import { combatError } from './combat-error';

@Component({
  selector: 'app-attack-dialog',
  standalone: true,
  imports: [CommonModule, CombatCardAreaComponent],
  templateUrl: './attack-dialog.component.html',
  styleUrls: ['./combat-dialog.scss']
})
export class AttackDialogComponent implements OnInit, OnDestroy {
  @Input() slotKey = '';
  @Input() seat = 0;
  @Input() actionId: number | null = null;
  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<void>();
  options: AttackOptions | null = null;
  attacked: number[] = [];
  /** Attacker id to attacked seat. */
  targets = new Map<number, number>();
  busy = false;
  error = '';
  private subscriptions = new Subscription();

  constructor(private readonly api: CombatActionApiService) {}

  ngOnInit(): void {
    this.subscriptions.add(this.api.options(this.slotKey, this.seat).subscribe({
      next: options => this.options = options,
      error: error => this.error = combatError(error, 'Could not load your creatures.')
    }));
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  get unassigned(): CombatCard[] {
    return (this.options?.creatures ?? []).filter(card => !this.targets.has(card.id));
  }

  assignedTo(seat: number): CombatCard[] {
    return (this.options?.creatures ?? []).filter(card => this.targets.get(card.id) === seat);
  }

  get attackActions(): CombatCardAction[] {
    return this.attacked.map(seat => ({ id: String(seat), label: `→ Player ${seat}` }));
  }

  readonly removeActions: CombatCardAction[] = [{ id: 'remove', label: 'Remove' }];

  get totalPower(): number {
    return [...this.targets.keys()].reduce((total, id) => total + this.power(id), 0);
  }

  powerAgainst(seat: number): number {
    return this.assignedTo(seat).reduce((total, card) => total + Math.max(0, card.power), 0);
  }

  toggleOpponent(seat: number): void {
    if (this.attacked.includes(seat)) {
      this.attacked = this.attacked.filter(value => value !== seat);
      this.targets = new Map([...this.targets].filter(([, target]) => target !== seat));
    } else {
      this.attacked = [...this.attacked, seat].sort((left, right) => left - right);
    }
    this.error = '';
  }

  assign(cardId: number, seat: number): void {
    const card = this.options?.creatures.find(candidate => candidate.id === cardId);
    if (this.busy || !card || card.restriction || !this.attacked.includes(seat)) { return; }
    this.targets.set(cardId, seat);
    this.error = '';
  }

  remove(cardId: number): void {
    if (!this.busy) { this.targets.delete(cardId); }
  }

  submit(): void {
    if (this.busy || !this.options) { return; }
    if (this.attacked.length && !this.targets.size) {
      this.error = 'Assign at least one creature, or untick every player to decline combat.';
      return;
    }
    const targets = this.attacked.map(seat => ({ seat, cardIds: this.assignedTo(seat).map(card => card.id) }))
      .filter(target => target.cardIds.length);
    this.busy = true;
    this.error = '';
    this.subscriptions.add(this.api.declare(this.slotKey, this.seat, this.actionId, targets).subscribe({
      next: () => {
        this.busy = false;
        this.submitted.emit();
      },
      error: error => {
        this.busy = false;
        this.error = combatError(error, 'Could not declare the attack.');
      }
    }));
  }

  private power(id: number): number {
    return Math.max(0, this.options?.creatures.find(card => card.id === id)?.power ?? 0);
  }
}
