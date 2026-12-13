import { HttpErrorResponse } from '@angular/common/http';
import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { EMPTY, merge, Subject, Subscription, timer } from 'rxjs';
import { catchError, filter, switchMap } from 'rxjs/operators';
import { AiAdminQueue, AiQueueItem } from '../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeat } from '../../services/PlayerSeatApiService';

interface ReplyDraft {
  message: string;
  recipients: number[];
}

@Component({
  selector: 'app-ai-message-queue',
  templateUrl: './ai-message-queue.component.html',
  styleUrls: ['./ai-message-queue.component.scss'],
  standalone: false
})
export class AiMessageQueueComponent implements OnInit, OnDestroy {
  @Input() aiSeats: PlayerSeat[] = [];
  queue: AiAdminQueue | null = null;
  loadError = '';
  errors: Record<number, string> = {};
  pending = new Set<number>();
  private drafts = new Map<number, ReplyDraft>();
  private expandedMessages = new Map<number, { admin: boolean; ai: boolean }>();
  private lastSlotKey: string | null = null;
  private readonly refreshRequests = new Subject<void>();
  private subscription?: Subscription;

  constructor(private readonly api: ActiveGameAdministrationApiService) {}

  ngOnInit(): void {
    this.subscription = merge(timer(0, 10000).pipe(filter(() => !this.loadError)), this.refreshRequests).pipe(
      switchMap(() => this.api.listQueue().pipe(
        catchError(error => {
          this.queue = null;
          this.loadError = error instanceof HttpErrorResponse && error.status === 404
            ? 'No saved active game is loaded.'
            : 'Could not load the queue. Retry or check the admin session.';
          return EMPTY;
        })
      ))
    ).subscribe(queue => {
      if (this.lastSlotKey !== null && this.lastSlotKey !== queue.slotKey) {
        this.drafts.clear();
        this.errors = {};
      }
      this.lastSlotKey = queue.slotKey;
      this.queue = queue;
      this.loadError = '';
    });
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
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
    this.api.acknowledgeQueueItem(item.id).subscribe({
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
    this.api.replyToQueueItem(item.id, draft.recipients, draft.message).subscribe({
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
    const confirmed = window.confirm('Are you sure you wish to delete all messages of this queue?');
    if (confirmed) {
      this.deleteAllMessages();
    }
  }

  private deleteAllMessages(): void {
    this.api.deleteAllQueueItems().subscribe({
      next: () => {
        this.refresh();
      },
      error: () => {
        // Handle error silently or add to a different error display mechanism
        console.error('Could not delete queue messages. Check the active game and retry.');
      }
    });
  }

  trackItem(_index: number, item: AiQueueItem): number { return item.id; }
}
