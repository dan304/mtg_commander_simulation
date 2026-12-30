import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { EMPTY, Subject, Subscription, catchError, concatMap, tap } from 'rxjs';
import { BlockAssignment, Blocking, CombatActionApiService, CombatCard }
  from '../../../services/CombatActionApiService';
import { CombatCardAction, CombatCardAreaComponent } from './combat-card-area.component';
import { combatError } from './combat-error';

@Component({
  selector: 'app-block-dialog',
  standalone: true,
  imports: [CommonModule, CombatCardAreaComponent],
  templateUrl: './block-dialog.component.html',
  styleUrls: ['./combat-dialog.scss']
})
export class BlockDialogComponent implements OnInit, OnDestroy {
  @Input() slotKey = '';
  @Input() seat = 0;
  @Input() actionId = 0;
  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<void>();
  view: Blocking | null = null;
  selectedAttacker: number | null = null;
  assignments: BlockAssignment[] = [];
  confirming = false;
  pendingSaves = 0;
  error = '';
  readonly blockActions: CombatCardAction[] = [{ id: 'block', label: 'Block' }];
  readonly removeActions: CombatCardAction[] = [{ id: 'remove', label: 'Remove' }];
  private readonly changes = new Subject<{ assignments: BlockAssignment[]; confirm: boolean }>();
  private subscriptions = new Subscription();

  constructor(private readonly api: CombatActionApiService) {}

  ngOnInit(): void {
    // Drafts are saved one after another so a slow reply never overwrites a newer assignment.
    this.subscriptions.add(this.changes.pipe(concatMap(change => this.api.saveBlocks(this.slotKey, this.seat,
      this.actionId, change.assignments, change.confirm).pipe(
      tap(view => this.saved(view, change.confirm)),
      catchError(error => {
        this.pendingSaves--;
        this.confirming = false;
        this.error = combatError(error, 'Could not save the blockers.');
        this.reload();
        return EMPTY;
      })))).subscribe());
    this.reload();
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  get attackers(): CombatCard[] {
    return this.view?.attackers ?? [];
  }

  get selected(): CombatCard | null {
    return this.attackers.find(card => card.id === this.selectedAttacker) ?? null;
  }

  get defenders(): CombatCard[] {
    return this.blockerIds(this.selectedAttacker).map(id => this.card(id))
      .filter((card): card is CombatCard => !!card);
  }

  get battlefield(): CombatCard[] {
    const assigned = new Set(this.assignments.flatMap(entry => entry.blockerIds));
    return (this.view?.battlefield ?? []).filter(card => !assigned.has(card.id));
  }

  get badges(): Map<number, string[]> {
    return new Map(this.assignments.map(entry => [entry.attackerId,
      entry.blockerIds.map(id => this.card(id)?.name ?? `#${id}`)]));
  }

  get selectedEstimate() {
    return this.view?.estimate.attackers.find(entry => entry.attackerId === this.selectedAttacker) ?? null;
  }

  block(cardId: number): void {
    const attacker = this.selectedAttacker;
    const card = this.card(cardId);
    if (this.confirming || attacker === null || !card || card.restriction) { return; }
    this.update([...this.without(cardId), { attackerId: attacker, blockerIds: [cardId] }]);
  }

  unblock(cardId: number): void {
    if (!this.confirming && this.assignments.some(entry => entry.blockerIds.includes(cardId))) {
      this.update(this.without(cardId));
    }
  }

  confirm(): void {
    if (this.confirming || !this.view) { return; }
    this.confirming = true;
    this.error = '';
    this.send(this.assignments, true);
  }

  private update(assignments: BlockAssignment[]): void {
    this.error = '';
    this.assignments = this.merge(assignments);
    this.send(this.assignments, false);
  }

  private send(assignments: BlockAssignment[], confirm: boolean): void {
    this.pendingSaves++;
    this.changes.next({ assignments, confirm });
  }

  private saved(view: Blocking, confirmed: boolean): void {
    this.pendingSaves--;
    if (confirmed) {
      this.submitted.emit();
    } else if (!this.pendingSaves) {
      this.apply(view);
    }
  }

  private reload(): void {
    this.subscriptions.add(this.api.blocking(this.slotKey, this.seat, this.actionId).subscribe({
      next: view => this.apply(view),
      error: error => this.error = combatError(error, 'Could not load the attack.')
    }));
  }

  private apply(view: Blocking): void {
    this.view = view;
    this.assignments = view.assignments.map(entry => ({ ...entry, blockerIds: [...entry.blockerIds] }));
    if (!view.attackers.some(card => card.id === this.selectedAttacker)) {
      this.selectedAttacker = view.attackers[0]?.id ?? null;
    }
  }

  private without(cardId: number): BlockAssignment[] {
    return this.assignments.map(entry => ({ ...entry,
      blockerIds: entry.blockerIds.filter(id => id !== cardId) }));
  }

  private merge(assignments: BlockAssignment[]): BlockAssignment[] {
    const merged = new Map<number, number[]>();
    assignments.forEach(entry => merged.set(entry.attackerId,
      [...(merged.get(entry.attackerId) ?? []), ...entry.blockerIds]));
    return [...merged].filter(([, ids]) => ids.length).map(([attackerId, blockerIds]) =>
      ({ attackerId, blockerIds }));
  }

  private blockerIds(attackerId: number | null): number[] {
    return this.assignments.find(entry => entry.attackerId === attackerId)?.blockerIds ?? [];
  }

  private card(id: number): CombatCard | undefined {
    return this.view?.battlefield.find(card => card.id === id);
  }
}
