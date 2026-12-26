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
  actionProposal: boolean;
  structuredResponse?: boolean;
  choiceOptions?: ChoiceOption[];
}

export type ChoiceKind = 'DRAW' | 'SCRY' | 'SURVEIL' | 'TOKENS' | 'TREASURE' | 'COUNTERS' | 'SEARCH';

export interface ChoiceOption {
  kind: ChoiceKind;
  amount: number;
  name: string | null;
  power: string | null;
  toughness: string | null;
  types: string[];
  keywords: string[];
  colours: string[];
  counterType: string | null;
}

export interface PublicGameEvent {
  description: string;
  timestamp: string;
  turnNumber: number;
  phase: string;
  source: 'ADMIN' | 'AUTOMATIC';
}

export interface GameMessage {
  id: number;
  gameSessionId: number;
  text: string;
  sender: 'ADMIN' | 'PLAYER_1' | 'PLAYER_2' | 'PLAYER_3' | 'PLAYER_4';
  recipient: 'ADMIN' | 'PLAYER_1' | 'PLAYER_2' | 'PLAYER_3' | 'PLAYER_4';
  recipientPlayerId: number | null;
  sentAt: string;
  status: 'PENDING' | 'SENT' | 'ANSWERED';
  parentId: number | null;
  aiResponseStatus?: 'PENDING' | 'COMPLETED' | 'FAILED' | null;
  aiResponseError?: string | null;
  responseRequired?: boolean;
}

export interface FloatingManaState {
  slotKey: string;
  interactionKey: string;
  gameVersion: number;
  pools: Record<number, Record<string, number>>;
  floatingManaExpires: Record<number, boolean>;
  messageId: number | null;
}

export interface GameMessageList {
  slotKey: string;
  messages: GameMessage[];
}

@Injectable({ providedIn: 'root' })
export class ActiveGameAdministrationApiService {
  constructor(private readonly admin: AdminApiService) {}

  listTemplates(): Observable<AdminMessageTemplate[]> {
    return this.admin.get<AdminMessageTemplate[]>('/message-templates');
  }

  getFloatingMana(): Observable<FloatingManaState> {
    return this.admin.get<FloatingManaState>('/floating-mana');
  }

  addFloatingMana(slotKey: string, gameVersion: number, interactionKey: string, seat: number,
    mana: Record<string, number>): Observable<FloatingManaState> {
    return this.admin.post<FloatingManaState>('/floating-mana', { slotKey, gameVersion, interactionKey, seat, mana });
  }

  getActiveGame(): Observable<ActiveGameSummary> {
    return this.admin.get<ActiveGameSummary>('/active-game');
  }

  setFloatingManaExpires(slotKey: string, gameVersion: number, interactionKey: string, seat: number,
    floatingManaExpires: boolean): Observable<FloatingManaState> {
    return this.admin.post<FloatingManaState>('/floating-mana/expiration',
      { slotKey, gameVersion, interactionKey, seat, floatingManaExpires });
  }

  listQueue(): Observable<AiAdminQueue> {
    return this.admin.get<AiAdminQueue>('/ai/queue');
  }

  listTextMessages(): Observable<GameMessageList> {
    return this.admin.get<GameMessageList>('/messages');
  }

  sendTextMessage(slotKey: string, seat: number, text: string, parentId: number | null): Observable<GameMessage> {
    return this.admin.post<GameMessage>('/messages', { slotKey, seat, text, parentId });
  }

  retryTextMessage(slotKey: string, id: number): Observable<GameMessage> {
    return this.admin.post<GameMessage>(`/messages/${id}/retry`, { slotKey });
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

  listPublicEvents(slotKey: string): Observable<PublicGameEvent[]> {
    return this.admin.get<PublicGameEvent[]>(`/orchestrator/events?slotKey=${encodeURIComponent(slotKey)}`);
  }

  addPublicEvent(slotKey: string, description: string): Observable<void> {
    return this.admin.post<void>(`/orchestrator/events?slotKey=${encodeURIComponent(slotKey)}`, { description });
  }

  createDecision(slotKey: string, playerSeat: number, decisionType: string, decisionReason: string): Observable<{ decisionId: number }> {
    return this.admin.post<{ decisionId: number }>(`/orchestrator/decisions?slotKey=${encodeURIComponent(slotKey)}`,
      { playerSeat, decisionType, decisionReason });
  }

  createChoiceDecision(slotKey: string, playerSeat: number, decisionReason: string,
    options: ChoiceOption[]): Observable<{ decisionId: number }> {
    return this.admin.post<{ decisionId: number }>(
      `/orchestrator/decisions/choice?slotKey=${encodeURIComponent(slotKey)}`,
      { playerSeat, decisionReason, options });
  }

  routeDecision(id: number): Observable<void> {
    return this.admin.post<void>(`/orchestrator/decisions/${id}/route`);
  }

  approveAction(id: number): Observable<void> {
    return this.admin.post<void>(`/actions/proposals/${id}/approve`);
  }

  rejectAction(id: number, reason: string): Observable<void> {
    return this.admin.post<void>(`/actions/proposals/${id}/reject?reason=${encodeURIComponent(reason)}`);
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
