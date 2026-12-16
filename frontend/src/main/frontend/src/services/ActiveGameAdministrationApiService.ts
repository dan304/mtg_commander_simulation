import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AdminMessageTemplate } from '../entities/AdminMessageTemplate';
import { AiAdminQueue, AiQueueReply } from '../entities/AiAdminQueue';
import { AiConversationSummary, UpdateSummaryRequest } from '../entities/AiConversationSummary';
import { AdminApiService } from './AdminApiService';

export interface ActiveGameSummary {
  slotKey: string;
  turnNumber: number;
  currentPhase: string;
  currentPlayerId: number | null;
  version: number;
}

export interface OrchestratorDecision {
  id: number;
  gameSessionId: number;
  playerSeat: number;
  decisionType: string;
  decisionReason: string;
  status: 'PENDING' | 'WAITING';
  createdAt: string;
  expiresAt: string | null;
  messageQueueItemId: number | null;
}

@Injectable({ providedIn: 'root' })
export class ActiveGameAdministrationApiService {
  constructor(private readonly admin: AdminApiService) {}

  listTemplates(): Observable<AdminMessageTemplate[]> {
    return this.admin.get<AdminMessageTemplate[]>('/message-templates');
  }

  getActiveGame(): Observable<ActiveGameSummary> {
    return this.admin.get<ActiveGameSummary>('/active-game');
  }

  sendMessage(targetSeat: number, message: string): Observable<unknown> {
    return this.admin.post('/ai/messages', { targetSeat, message });
  }

  listQueue(): Observable<AiAdminQueue> {
    return this.admin.get<AiAdminQueue>('/ai/queue');
  }

  acknowledgeQueueItem(id: number): Observable<void> {
    return this.admin.post<void>(`/ai/queue/${id}/acknowledge`);
  }

  replyToQueueItem(id: number, recipientSeats: number[], message: string): Observable<AiQueueReply> {
    return this.admin.post<AiQueueReply>(`/ai/queue/${id}/replies`, { recipientSeats, message });
  }

  deleteAllQueueItems(): Observable<void> {
    return this.admin.delete<void>('/ai/queue');
  }

  listDecisions(slotKey: string): Observable<OrchestratorDecision[]> {
    return this.admin.get<OrchestratorDecision[]>(`/orchestrator/decisions/pending?slotKey=${encodeURIComponent(slotKey)}`);
  }

  createDecision(slotKey: string, playerSeat: number, decisionType: string, decisionReason: string): Observable<{ decisionId: number }> {
    return this.admin.post<{ decisionId: number }>(`/orchestrator/decisions?slotKey=${encodeURIComponent(slotKey)}`,
      { playerSeat, decisionType, decisionReason });
  }

  routeDecision(id: number): Observable<void> {
    return this.admin.post<void>(`/orchestrator/decisions/${id}/route`);
  }

  resolveDecision(id: number, result: 'APPROVED' | 'REJECTED', rejectionReason: string | null,
                  decisionText: string | null = null): Observable<void> {
    return this.admin.post<void>(`/orchestrator/decisions/${id}/resolve`,
      { result, rejectionReason, decisionText });
  }

  getSummary(seat: number): Observable<AiConversationSummary> {
    return this.admin.get<AiConversationSummary>(`/ai/summary/${seat}`);
  }

  updateSummary(seat: number, summaryText: string): Observable<void> {
    const request: UpdateSummaryRequest = { summaryText };
    return this.admin.put<void>(`/ai/summary/${seat}`, request);
  }

  generateSummary(seat: number): Observable<void> {
    return this.admin.post<void>(`/ai/summary/${seat}/generate`);
  }
}
