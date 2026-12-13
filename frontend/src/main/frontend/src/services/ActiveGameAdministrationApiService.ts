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
