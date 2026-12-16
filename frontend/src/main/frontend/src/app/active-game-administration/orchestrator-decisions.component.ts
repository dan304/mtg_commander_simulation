import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { EMPTY, merge, Subject, Subscription, timer } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { AiAdminQueue } from '../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService, OrchestratorDecision } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat } from '../../services/PlayerSeatApiService';

@Component({
  selector: 'app-orchestrator-decisions',
  templateUrl: './orchestrator-decisions.component.html',
  styleUrls: ['./orchestrator-decisions.component.scss'],
  standalone: false
})
export class OrchestratorDecisionsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey: string | null = null;
  @Input() aiSeats: PlayerSeat[] = [];
  @Input() seats: PlayerSeat[] = [];
  @Input() queue: AiAdminQueue | null = null;
  @Output() queueRefresh = new EventEmitter<void>();

  decisions: OrchestratorDecision[] = [];
  playerSeat: number | null = null;
  decisionType = 'ADMIN_REQUEST';
  reason = '';
  rejectionReasons: Record<number, string> = {};
  error = '';
  loadError = '';
  status = '';
  busy = false;
  loaded = false;
  private readonly refreshRequests = new Subject<void>();
  private subscription?: Subscription;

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
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.decisions = [];
      this.rejectionReasons = {};
      this.reason = '';
      this.playerSeat = null;
      this.loaded = false;
      this.error = '';
      this.loadError = '';
      this.status = '';
      this.refresh();
    }
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
    this.refreshRequests.complete();
  }

  refresh(): void {
    this.refreshRequests.next();
  }

  create(): void {
    if (this.busy || !this.slotKey || this.playerSeat === null || !this.reason.trim()
        || !this.seats.some(seat => seat.seat === this.playerSeat)) {
      return;
    }
    const slotKey = this.slotKey;
    const reason = this.reason;
    this.busy = true;
    this.error = '';
    this.status = '';
    this.api.createDecision(slotKey, this.playerSeat, this.decisionType, reason).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) {
          if (this.reason === reason) this.reason = '';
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

  route(decision: OrchestratorDecision): void {
    if (this.busy || decision.status !== 'PENDING') return;
    const slotKey = this.slotKey;
    this.busy = true;
    this.error = '';
    this.status = '';
    this.api.routeDecision(decision.id).subscribe({
      next: () => {
        this.busy = false;
        if (this.slotKey === slotKey) this.status = 'Decision sent. The AI response will appear in the message queue.';
        this.refresh();
        this.queueRefresh.emit();
      },
      error: () => {
        this.busy = false;
        if (this.slotKey === slotKey) this.error = 'Could not route the decision. Check the AI seat and model, then retry.';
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
    return this.responseReady(decision) && decision.decisionType !== 'PLAYER_ACTION'
      && decision.decisionType !== 'PHASE_CHANGE';
  }

  resolve(decision: OrchestratorDecision, result: 'APPROVED' | 'REJECTED'): void {
    const rejectionReason = this.rejectionReasons[decision.id]?.trim() || null;
    if (this.busy || (result === 'REJECTED' && !rejectionReason)
        || (result === 'APPROVED' && !this.canRecordChoice(decision))
        || (decision.status === 'WAITING' && !this.responseReady(decision))) return;
    const slotKey = this.slotKey;
    this.busy = true;
    this.error = '';
    this.status = '';
    const responseItem = this.queue?.items.find(item => item.id === decision.messageQueueItemId);
    const decisionText = result === 'APPROVED'
      ? responseItem?.decision?.choice ?? responseItem?.move?.comment ?? null
      : null;
    this.api.resolveDecision(decision.id, result, result === 'REJECTED' ? rejectionReason : null,
      decisionText).subscribe({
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
        if (this.slotKey === slotKey) this.error = 'Could not resolve the decision. Refresh the queue and retry.';
        this.refresh();
        this.queueRefresh.emit();
      }
    });
  }
}
