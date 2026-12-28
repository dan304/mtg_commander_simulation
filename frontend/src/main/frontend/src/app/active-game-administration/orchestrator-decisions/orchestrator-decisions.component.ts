import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, merge, Subject, Subscription, timer } from 'rxjs';
import { catchError, switchMap, takeUntil } from 'rxjs/operators';
import { AiAdminQueue } from '../../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService, ChoiceKind, ChoiceOption, OrchestratorDecision, PublicGameEvent } from '../../../services/ActiveGameAdministrationApiService';
import { PlayerSeat } from '../../../services/PlayerSeatApiService';

interface ChoiceDraftRow {
  kind: ChoiceKind;
  amount: number;
  name: string;
  power: string;
  toughness: string;
  types: string;
  keywords: string;
  colours: string;
  counterType: string;
}

@Component({
  selector: 'app-orchestrator-decisions',
  templateUrl: './orchestrator-decisions.component.html',
  styleUrls: ['./orchestrator-decisions.component.scss'],
  standalone: false
})
export class OrchestratorDecisionsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey: string | null = null;
  @Input() interactionKey: string | null = null;
  @Input() aiSeats: PlayerSeat[] = [];
  @Input() seats: PlayerSeat[] = [];
  @Input() queue: AiAdminQueue | null = null;
  @Output() queueRefresh = new EventEmitter<void>();

  decisions: OrchestratorDecision[] = [];
  events: PublicGameEvent[] = [];
  eventDraft = '';
  eventError = '';
  eventStatus = '';
  eventBusy = false;
  playerSeat: number | null = null;
  decisionType = 'ADMIN_REQUEST';
  reason = '';
  readonly choiceKinds: ChoiceKind[] = ['DRAW', 'SCRY', 'SURVEIL', 'TOKENS', 'TREASURE', 'COUNTERS', 'SEARCH'];
  choiceDraft: ChoiceDraftRow[] = [this.newRow(), this.newRow()];
  rejectionReasons: Record<number, string> = {};
  error = '';
  loadError = '';
  status = '';
  busy = false;
  loaded = false;
  private readonly refreshRequests = new Subject<void>();
  private subscription?: Subscription;
  private eventSubscription?: Subscription;
  private readonly reset = new Subject<void>();

  constructor(private readonly api: ActiveGameAdministrationApiService) {}

  ngOnInit(): void {
    this.subscription = merge(timer(0, 10000), this.refreshRequests).pipe(
      switchMap(() => this.slotKey === null ? EMPTY : this.api.listDecisions(this.slotKey).pipe(
        catchError(() => {
          this.decisions = [];
          this.loaded = false;
          this.loadError = 'Could not load decisions. Refresh the active game and retry.';
          return EMPTY;
        })
      ))
    ).subscribe(decisions => {
      this.decisions = decisions;
      this.loaded = true;
      this.loadError = '';
    });
    this.eventSubscription = merge(timer(0, 10000), this.refreshRequests).pipe(
      switchMap(() => this.slotKey === null ? EMPTY : this.api.listPublicEvents(this.slotKey).pipe(
        catchError(() => {
          this.events = [];
          this.eventError = 'Could not load public events. Refresh the active game and retry.';
          return EMPTY;
        })
      ))
    ).subscribe(events => {
      this.events = events;
      this.eventError = '';
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey'] || changes['interactionKey']) {
      this.reset.next();
      this.decisions = [];
      this.events = [];
      this.eventDraft = '';
      this.eventError = '';
      this.eventStatus = '';
      this.rejectionReasons = {};
      this.reason = '';
      this.playerSeat = null;
      this.loaded = false;
      this.error = '';
      this.loadError = '';
      this.status = '';
      this.busy = false;
      this.eventBusy = false;
      this.refresh();
    }
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
    this.eventSubscription?.unsubscribe();
    this.reset.next();
    this.reset.complete();
    this.refreshRequests.complete();
  }

  refresh(): void {
    this.refreshRequests.next();
  }

  addEvent(): void {
    if (this.eventBusy || !this.slotKey || !this.eventDraft.trim() || this.eventDraft.trim().length > 1000) {
      return;
    }
    const slotKey = this.slotKey;
    const description = this.eventDraft;
    this.eventBusy = true;
    this.eventError = '';
    this.eventStatus = '';
    this.api.addPublicEvent(slotKey, description).pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        this.eventBusy = false;
        if (this.slotKey === slotKey) {
          if (this.eventDraft === description) {
            this.eventDraft = '';
          }
          this.eventStatus = 'Public event recorded.';
          this.refresh();
        }
      },
      error: () => {
        this.eventBusy = false;
        if (this.slotKey === slotKey) {this.eventError = 'Could not record the public event. Retry.';}
      }
    });
  }

  create(): void {
    if (this.busy || !this.slotKey || this.playerSeat === null || !this.reason.trim()
        || !this.seats.some(seat => seat.seat === this.playerSeat)) {
      return;
    }
    const slotKey = this.slotKey;
    const reason = this.reason;
    const isChoice = this.decisionType === 'CHOICE';
    if (isChoice && this.choiceDraftError()) {
      this.error = this.choiceDraftError();
      return;
    }
    this.busy = true;
    this.error = '';
    this.status = '';
    const request = isChoice
      ? this.api.createChoiceDecision(slotKey, this.playerSeat, reason, this.choiceDraft.map(row => this.toOption(row)))
      : this.api.createDecision(slotKey, this.playerSeat, this.decisionType, reason);
    request.pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          if (this.reason === reason) {this.reason = '';}
          if (isChoice) {this.choiceDraft = [this.newRow(), this.newRow()];}
          this.status = 'Decision created. Route it to the player below.';
          this.refresh();
        }
      },
      error: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          this.error = 'Could not create the decision. Refresh the active game and retry.';
        }
      }
    });
  }

  newRow(): ChoiceDraftRow {
    return { kind: 'DRAW', amount: 1, name: '', power: '', toughness: '', types: '', keywords: '',
      colours: '', counterType: '' };
  }

  addChoiceRow(): void {
    if (this.choiceDraft.length < 10) {this.choiceDraft.push(this.newRow());}
  }

  removeChoiceRow(index: number): void {
    if (this.choiceDraft.length > 2) {this.choiceDraft.splice(index, 1);}
  }

  choiceDraftError(): string {
    if (this.choiceDraft.length < 2) {return 'A choice needs at least two options.';}
    for (const row of this.choiceDraft) {
      if (!Number.isInteger(row.amount) || row.amount < 1 || row.amount > 99) {
        return 'Every option needs an amount from 1 to 99.';
      }
      if (row.kind === 'TOKENS' && (!row.name.trim() || !/^[0-9]{1,40}$/.test(row.power)
          || !/^[0-9]{1,40}$/.test(row.toughness) || this.split(row.types).length === 0)) {
        return 'Token options need a name, numeric power and toughness, and a type.';
      }
      if (row.kind === 'COUNTERS' && (!row.counterType.trim() || row.counterType.trim().length > 40)) {
        return 'Counter options need a counter type.';
      }
    }
    return '';
  }

  toOption(row: ChoiceDraftRow): ChoiceOption {
    const tokens = row.kind === 'TOKENS';
    return {
      kind: row.kind,
      amount: row.amount,
      name: tokens ? row.name.trim() : null,
      power: tokens ? row.power : null,
      toughness: tokens ? row.toughness : null,
      types: tokens || row.kind === 'SEARCH' ? this.split(row.types) : [],
      keywords: tokens ? this.split(row.keywords) : [],
      colours: tokens ? this.split(row.colours) : [],
      counterType: row.kind === 'COUNTERS' ? row.counterType.trim() : null
    };
  }

  describeOption(option: ChoiceOption): string {
    switch (option.kind) {
    case 'DRAW': return `Draw ${option.amount} card(s)`;
    case 'SCRY': return `Scry ${option.amount}`;
    case 'SURVEIL': return `Surveil ${option.amount}`;
    case 'TREASURE': return `Create ${option.amount} Treasure token(s)`;
    case 'TOKENS': return `Create ${option.amount} ${option.name} ${option.power}/${option.toughness} token(s)`;
    case 'COUNTERS': return `Add ${option.amount} ${option.counterType} counter(s)`;
    default: return `Search for ${option.amount} card(s)`
        + (option.types.length ? ` of type ${option.types.join(', ')}` : '');
    }
  }

  private split(value: string): string[] {
    return value.split(',').map(part => part.trim()).filter(part => part.length > 0);
  }

  route(decision: OrchestratorDecision): void {
    if (this.busy || decision.status !== 'PENDING') {return;}
    const slotKey = this.slotKey;
    this.busy = true;
    this.error = '';
    this.status = '';
    this.api.routeDecision(decision.id).pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {this.status = 'Decision sent. The AI response will appear in the message queue.';}
        this.refresh();
        this.queueRefresh.emit();
      },
      error: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {this.error = 'Could not route the decision. Check the AI seat and model, then retry.';}
        this.refresh();
        this.queueRefresh.emit();
      }
    });
  }

  responseReady(decision: OrchestratorDecision): boolean {
    return this.queue?.slotKey === this.slotKey && this.queue?.items.some(item =>
      item.id === decision.messageQueueItemId && item.status === 'COMPLETED') === true;
  }

  canRecordChoice(decision: OrchestratorDecision): boolean {
    return this.responseReady(decision) && (decision.structuredResponse === true
      || (decision.decisionType !== 'PLAYER_ACTION' && decision.decisionType !== 'PHASE_CHANGE'));
  }

  approveAction(decision: OrchestratorDecision): void {
    if (this.busy || decision.status !== 'PENDING') {
      return;
    }
    const slotKey = this.slotKey;
    this.busy = true;
    this.error = '';
    this.status = '';
    this.api.approveAction(decision.id).pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          this.status = 'Action recorded. Spell effects, mana payment, and combat require manual resolution.';
          this.refresh();
        }
      },
      error: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          this.error = 'Could not execute the action. It may be unsupported or the saved game may have changed.';
        }
        this.refresh();
      }
    });
  }

  resolve(decision: OrchestratorDecision, result: 'APPROVED' | 'REJECTED'): void {
    const rejectionReason = this.rejectionReasons[decision.id]?.trim() || null;
    if (this.busy || (result === 'REJECTED' && !rejectionReason)
        || (result === 'APPROVED' && !this.canRecordChoice(decision))
        || (decision.status === 'WAITING' && !this.responseReady(decision))) {return;}
    const slotKey = this.slotKey;
    this.busy = true;
    this.error = '';
    this.status = '';
    const responseItem = this.queue?.items.find(item => item.id === decision.messageQueueItemId);
    const decisionText = result === 'APPROVED'
      ? responseItem?.decision?.choice ?? responseItem?.move?.comment ?? null
      : null;
    const request = decision.actionProposal && result === 'REJECTED' && rejectionReason
      ? this.api.rejectAction(decision.id, rejectionReason)
      : this.api.resolveDecision(decision.id, result, result === 'REJECTED' ? rejectionReason : null, decisionText);
    request.pipe(takeUntil(this.reset)).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          this.status = result === 'APPROVED' ? 'Choice recorded; no game action was executed.' : 'Decision rejected.';
        }
        delete this.rejectionReasons[decision.id];
        this.refresh();
      },
      error: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {this.error = 'Could not resolve the decision. Refresh the queue and retry.';}
        this.refresh();
        this.queueRefresh.emit();
      }
    });
  }
}
