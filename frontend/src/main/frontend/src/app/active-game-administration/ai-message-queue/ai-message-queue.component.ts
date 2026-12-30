import { HttpErrorResponse } from '@angular/common/http';
import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { EMPTY, forkJoin, map, merge, Subject, Subscription, timer } from 'rxjs';
import { catchError, distinctUntilChanged, filter, switchMap, takeUntil, tap } from 'rxjs/operators';
import { AiAdminQueue, AiQueueItem } from '../../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService, GameMessage } from '../../../services/ActiveGameAdministrationApiService';
import { PlayerSeat } from '../../../services/PlayerSeatApiService';
import { AiAccessAdminApiService } from '../../../services/AiAccessAdminApiService';
import { ActiveSessionService } from '../../../services/ActiveSessionService';
import { SearchActionApiService, SearchReview } from '../../../services/SearchActionApiService';
import { LifeActionApiService, LifeReview } from '../../../services/LifeActionApiService';
import { CounterActionApiService, CounterReview, counterStackSummary } from '../../../services/CounterActionApiService';

interface ReplyDraft {
  message: string;
  recipients: number[];
}

interface AccessDraft {
  decision: 'allow' | 'deny' | null;
  amount: number | null;
  reason: string;
}

interface MessageSegment {
  text: string;
  spoiler: boolean;
}

@Component({
  selector: 'app-ai-message-queue',
  templateUrl: './ai-message-queue.component.html',
  styleUrls: ['./ai-message-queue.component.scss'],
  standalone: false
})
export class AiMessageQueueComponent implements OnInit, OnDestroy {
  @Input() aiSeats: PlayerSeat[] = [];
  @Input() seats: PlayerSeat[] = [];
  queue: AiAdminQueue | null = null;
  threads: GameMessage[][] = [];
  searchReviews: SearchReview[] = [];
  lifeReviews: LifeReview[] = [];
  lifeErrors: Record<number, string> = {};
  lifeReasons: Record<number, string> = {};
  lifePending = new Set<number>();
  counterReviews: CounterReview[] = [];
  counterErrors: Record<number, string> = {};
  counterReasons: Record<number, string> = {};
  counterPending = new Set<number>();
  searchDrafts: Record<number, { amount: number; minutes: number; reason: string; cardIds: number[] }> = {};
  searchErrors: Record<number, string> = {};
  searchPending = new Set<number>();
  newSeat: number | null = null;
  newText = '';
  textDrafts: Record<number, string> = {};
  textError = '';
  textBusy = false;
  loadError = '';
  deleteError = '';
  errors: Record<number, string> = {};
  pending = new Set<number>();
  private drafts = new Map<number, ReplyDraft>();
  private accessDrafts = new Map<number, AccessDraft>();
  private expandedMessages = new Map<number, { admin: boolean; ai: boolean }>();
  private lastSlotKey: string | null = null;
  private readonly refreshRequests = new Subject<void>();
  private subscription?: Subscription;
  private readonly sessionReset = new Subject<void>();
  private sessionConnected = true;

  readonly stackSummary = counterStackSummary;

  constructor(private readonly api: ActiveGameAdministrationApiService,
              private readonly accessApi: AiAccessAdminApiService,
              private readonly sessions: ActiveSessionService,
              private readonly searches: SearchActionApiService,
              private readonly life: LifeActionApiService,
              private readonly counters: CounterActionApiService) {}

  ngOnInit(): void {
    const sessionChanges = this.sessions.changes.pipe(
      distinctUntilChanged((previous, next) => previous.interactionKey === next.interactionKey
        && previous.connected === next.connected),
      tap(state => {
        this.sessionConnected = state.connected;
        this.sessionReset.next();
        this.queue = null;
        this.threads = [];
        this.searchReviews = [];
        this.lifeReviews = [];
        this.lifeErrors = {};
        this.lifeReasons = {};
        this.lifePending.clear();
        this.counterReviews = [];
        this.counterErrors = {};
        this.counterReasons = {};
        this.counterPending.clear();
        this.searchDrafts = {};
        this.searchErrors = {};
        this.searchPending.clear();
        this.drafts.clear();
        this.accessDrafts.clear();
        this.expandedMessages.clear();
        this.errors = {};
        this.textDrafts = {};
        this.newText = '';
        this.newSeat = null;
        this.pending.clear();
        this.textBusy = false;
        this.textError = '';
        this.deleteError = '';
        this.loadError = state.connected ? '' : 'Session updates are disconnected. Waiting to reconnect.';
      })
    );
    this.subscription = merge(timer(0, 10000).pipe(filter(() => !this.loadError)), this.refreshRequests,
      sessionChanges).pipe(
      switchMap(() => this.sessionConnected
        ? forkJoin({ queue: this.api.listQueue(), text: this.api.listTextMessages() }).pipe(
          switchMap(result => forkJoin({
            search: this.searches.reviews(result.queue.slotKey), life: this.life.reviews(result.queue.slotKey),
            counters: this.counters.reviews(result.queue.slotKey)
          }).pipe(map(reviews => ({ ...result, ...reviews })))),
          catchError(error => {
            this.queue = null;
            this.threads = [];
            this.searchReviews = [];
            this.lifeReviews = [];
            this.counterReviews = [];
            this.loadError = error instanceof HttpErrorResponse && error.status === 404
              ? 'No saved active game is loaded.'
              : 'Could not load the queue. Retry or check the admin session.';
            return EMPTY;
          })
        ) : EMPTY)
    ).subscribe(({ queue, text, search, life, counters }) => {
      if (queue.slotKey !== text.slotKey) {
        this.queue = null;
        this.threads = [];
        this.loadError = 'The active game changed while loading the queue. Refresh to retry.';
        return;
      }
      if (this.lastSlotKey !== null && this.lastSlotKey !== queue.slotKey) {
        this.drafts.clear();
        this.accessDrafts.clear();
        this.errors = {};
        this.textDrafts = {};
        this.newText = '';
        this.newSeat = null;
        this.textError = '';
        this.searchDrafts = {};
        this.searchErrors = {};
        this.lifeReasons = {};
        this.lifeErrors = {};
        this.counterReasons = {};
        this.counterErrors = {};
      }
      this.lastSlotKey = queue.slotKey;
      this.queue = queue;
      this.threads = this.groupThreads(text.messages);
      this.searchReviews = search;
      this.lifeReviews = life;
      this.counterReviews = counters;
      this.loadError = '';
    });
  }

  reviewCounter(review: CounterReview, approve: boolean, retry = false): void {
    const slot = this.queue?.slotKey;
    const id = review.action.id;
    if (!slot || this.counterPending.has(id)) { return; }
    const reason = (this.counterReasons[id] ?? '').trim();
    if (retry && !reason) {
      this.counterErrors[id] = 'Enter a reason so the player knows what to change.';
      return;
    }
    this.counterPending.add(id);
    delete this.counterErrors[id];
    this.counters.review(slot, review.action, approve, reason, retry)
      .pipe(takeUntil(this.sessionReset)).subscribe({
        next: () => {
          this.counterPending.delete(id);
          delete this.counterReasons[id];
          this.refresh();
        },
        error: error => {
          this.counterPending.delete(id);
          this.counterErrors[id] = error instanceof HttpErrorResponse && typeof error.error?.message === 'string'
            ? error.error.message : 'Could not review the counter request. Refresh and retry.';
        }
      });
  }

  reviewLife(review: LifeReview, approve: boolean): void {
    const slot = this.queue?.slotKey;
    const id = review.action.id;
    if (!slot || this.lifePending.has(id)) { return; }
    this.lifePending.add(id);
    delete this.lifeErrors[id];
    this.life.review(slot, review.action, approve, (this.lifeReasons[id] ?? '').trim())
      .pipe(takeUntil(this.sessionReset)).subscribe({
        next: () => {
          this.lifePending.delete(id);
          delete this.lifeReasons[id];
          this.refresh();
        },
        error: error => {
          this.lifePending.delete(id);
          this.lifeErrors[id] = error instanceof HttpErrorResponse && typeof error.error?.message === 'string'
            ? error.error.message : 'Could not review the life request. Refresh and retry.';
        }
      });
  }

  searchDraft(review: SearchReview): { amount: number; minutes: number; reason: string; cardIds: number[] } {
    return this.searchDrafts[review.action.id] ??= {
      amount: review.action.amount, minutes: 10, reason: '', cardIds: []
    };
  }

  reviewSearch(review: SearchReview, outcome: 'APPROVE' | 'TRY_AGAIN' | 'DISMISS'): void {
    const slot = this.queue?.slotKey;
    const id = review.action.id;
    if (!slot || slot !== review.action.slotKey || this.searchPending.has(id)) {return;}
    const draft = this.searchDraft(review);
    this.searchPending.add(id);
    delete this.searchErrors[id];
    this.searches.review(review, outcome, draft.reason.trim(), draft.amount, draft.minutes, draft.cardIds)
      .pipe(takeUntil(this.sessionReset)).subscribe({
        next: () => {
          this.searchPending.delete(id);
          delete this.searchDrafts[id];
          this.refresh();
        },
        error: error => {
          this.searchPending.delete(id);
          this.searchErrors[id] = error instanceof HttpErrorResponse && typeof error.error?.message === 'string'
            ? error.error.message : 'Could not review the search. Refresh and retry.';
          this.refresh();
        }
      });
  }

  sendText(seat: number | null, text: string, parentId: number | null): void {
    const slot = this.queue?.slotKey;
    if (!slot || seat === null || !text.trim() || this.textBusy) { return; }
    this.textBusy = true;
    this.textError = '';
    this.api.sendTextMessage(slot, seat, text, parentId).pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.textBusy = false;
        if (this.queue?.slotKey !== slot) { return; }
        if (parentId === null) { this.newText = ''; }
        else { delete this.textDrafts[parentId]; }
        this.refresh();
      },
      error: () => {
        this.textBusy = false;
        if (this.queue?.slotKey === slot) {
          this.textError = 'Could not send the text message. Check the active game and retry.';
        }
      }
    });
  }

  retryText(message: GameMessage): void {
    const slot = this.queue?.slotKey;
    if (!slot || this.textBusy || message.aiResponseStatus !== 'FAILED') { return; }
    this.textBusy = true;
    this.textError = '';
    this.api.retryTextMessage(slot, message.id).pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.textBusy = false;
        if (this.queue?.slotKey === slot) { this.refresh(); }
      },
      error: () => {
        this.textBusy = false;
        if (this.queue?.slotKey === slot) {
          this.textError = 'Could not retry the AI response. Check the active game and retry.';
        }
      }
    });
  }

  playerSeat(message: GameMessage): number {
    return Number((message.sender === 'ADMIN' ? message.recipient : message.sender).slice(-1));
  }

  messageSegments(text: string): MessageSegment[] {
    const segments: MessageSegment[] = [];
    const spoilerPattern = /\|\|([\s\S]*?)\|\|/g;
    let start = 0;
    let match: RegExpExecArray | null;
    while ((match = spoilerPattern.exec(text)) !== null) {
      if (match.index > start) {
        segments.push({ text: text.slice(start, match.index), spoiler: false });
      }
      segments.push({ text: match[1], spoiler: true });
      start = spoilerPattern.lastIndex;
    }
    if (start < text.length || segments.length === 0) {
      segments.push({ text: text.slice(start), spoiler: false });
    }
    return segments;
  }

  private groupThreads(messages: GameMessage[]): GameMessage[][] {
    const threadByMessage = new Map<number, GameMessage[]>();
    const threads: GameMessage[][] = [];
    for (const message of messages) {
      const thread = message.parentId === null ? undefined : threadByMessage.get(message.parentId);
      if (thread) {
        thread.push(message);
        threadByMessage.set(message.id, thread);
      } else {
        const newThread = [message];
        threads.push(newThread);
        threadByMessage.set(message.id, newThread);
      }
    }
    return threads.reverse();
  }

  accessDraft(item: AiQueueItem): AccessDraft {
    let draft = this.accessDrafts.get(item.id);
    if (!draft) {
      const requested = item.accessRequest?.requestedAmount;
      draft = { decision: null, amount: requested && requested <= 99 ? requested : null, reason: '' };
      this.accessDrafts.set(item.id, draft);
    }
    return draft;
  }

  chooseAccess(item: AiQueueItem, decision: 'allow' | 'deny'): void {
    this.accessDraft(item).decision = decision;
    delete this.errors[item.id];
  }

  submitAccess(item: AiQueueItem): void {
    const request = item.accessRequest;
    const draft = this.accessDraft(item);
    if (!request || request.status !== 'PENDING' || this.pending.has(item.id) || !draft.decision) {
      return;
    }
    if (draft.decision === 'allow' && (!Number.isInteger(draft.amount)
        || draft.amount === null || draft.amount < 1 || draft.amount > 99)) {
      this.errors[item.id] = 'Enter a whole number between 1 and 99.';
      return;
    }
    this.pending.add(item.id);
    delete this.errors[item.id];
    const reason = draft.reason.trim();
    const result = this.accessApi.decideFromQueue(request.id, draft.decision === 'allow',
      draft.decision === 'allow' ? draft.amount : null, reason);
    result.pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.pending.delete(item.id);
        this.accessDrafts.delete(item.id);
        this.refresh();
      },
      error: () => {
        this.pending.delete(item.id);
        this.errors[item.id] = 'Could not submit the access decision. Check the active game and retry.';
        this.refresh();
      }
    });
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
    this.sessionReset.next();
    this.sessionReset.complete();
    this.refreshRequests.complete();
  }

  refresh(): void {
    this.refreshRequests.next();
  }

  draft(item: AiQueueItem): ReplyDraft {
    let draft = this.drafts.get(item.id);
    if (!draft) {
      draft = { message: '', recipients: this.aiSeats.some(seat => seat.seat === item.senderSeat) ? [item.senderSeat] : [] };
      this.drafts.set(item.id, draft);
    }
    return draft;
  }

  setRecipient(item: AiQueueItem, seat: number, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    const draft = this.draft(item);
    draft.recipients = checked ? [...draft.recipients, seat] : draft.recipients.filter(value => value !== seat);
  }

  acknowledge(item: AiQueueItem): void {
    if (item.acknowledged || this.pending.has(item.id)) {
      return;
    }
    this.pending.add(item.id);
    delete this.errors[item.id];
    this.api.acknowledgeQueueItem(item.id).pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        item.acknowledged = true;
        this.pending.delete(item.id);
        this.refresh();
      },
      error: () => {
        this.pending.delete(item.id);
        this.errors[item.id] = 'Could not acknowledge this message. Check the active game and retry.';
      }
    });
  }

  saveReply(item: AiQueueItem): void {
    const draft = this.draft(item);
    if (this.pending.has(item.id) || !draft.message.trim() || !draft.recipients.length) {
      this.errors[item.id] = 'Enter a reply and select at least one AI recipient.';
      return;
    }
    this.pending.add(item.id);
    delete this.errors[item.id];
    this.api.replyToQueueItem(item.id, draft.recipients, draft.message).pipe(takeUntil(this.sessionReset)).subscribe({
      next: reply => {
        item.replies.push(reply);
        item.acknowledged = true;
        draft.message = '';
        this.pending.delete(item.id);
        this.refresh();
      },
      error: () => {
        this.pending.delete(item.id);
        this.errors[item.id] = 'Could not save this reply. Check the active game and recipients, then retry.';
      }
    });
  }

  // Expand/collapse methods for admin message and AI response
  toggleAdminMessage(itemId: number): void {
    const state = this.expandedMessages.get(itemId) || { admin: false, ai: true };
    state.admin = !state.admin;
    this.expandedMessages.set(itemId, state);
  }

  toggleAiResponse(itemId: number): void {
    const state = this.expandedMessages.get(itemId) || { admin: false, ai: true };
    state.ai = !state.ai;
    this.expandedMessages.set(itemId, state);
  }

  isExpanded(itemId: number, type: 'admin' | 'ai'): boolean {
    const state = this.expandedMessages.get(itemId);
    if (!state) {
      // Default: admin collapsed, AI expanded
      return type === 'ai';
    }
    return state[type];
  }

  confirmDeleteAll(): void {
    // Simple confirmation using window.confirm for now
    const confirmed = window.confirm('Delete legacy queue messages? Text conversations and pending access requests will remain.');
    if (confirmed) {
      this.deleteAllMessages();
    }
  }

  private deleteAllMessages(): void {
    this.deleteError = '';
    this.api.deleteAllQueueItems().pipe(takeUntil(this.sessionReset)).subscribe({
      next: () => {
        this.refresh();
      },
      error: (error: unknown) => {
        this.deleteError = error instanceof HttpErrorResponse && error.status === 405
          ? 'The backend does not support queue deletion. Restart the backend and try again.'
          : 'Could not delete queue messages. Check the active game and admin session, then retry.';
        console.error('Could not delete queue messages.', error);
      }
    });
  }

  trackItem(_index: number, item: AiQueueItem): number { return item.id; }
}
