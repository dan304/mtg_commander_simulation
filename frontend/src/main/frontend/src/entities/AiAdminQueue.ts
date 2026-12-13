import { AccessScope } from '../enums/AccessScope';
import { AccessRequestStatus } from '../enums/AccessRequestStatus';

export interface AiMoveCard {
  cardName: string;
  targets: string[];
}

export interface AiMove {
  cards: AiMoveCard[];
  comment: string;
}

export interface AiDecision {
  choice: string;
  reasoning: string;
}

export interface AiQueueReply {
  id: number;
  recipientSeats: number[];
  message: string;
  createdAt: string;
}

export interface AiQueueItem {
  id: number;
  senderSeat: number;
  kind: 'MOVE' | 'DECISION' | 'ACCESS_REQUEST';
  move: AiMove | null;
  decision: AiDecision | null;
  acknowledged: boolean;
  status: 'PENDING' | 'COMPLETED' | 'FAILED';
  errorMessage?: string | null;
  adminMessage?: string | null;
  accessRequest?: QueueAccessRequest | null;
  createdAt: string;
  replies: AiQueueReply[];
  turnNumber: number;
}

export interface AiAdminQueue {
  slotKey: string;
  currentTurn: number;
  items: AiQueueItem[];
}
export interface QueueAccessRequest {
  id: number;
  targetSeat: number;
  scope: AccessScope;
  sourceCardName: string;
  reason: string;
  requestedAmount: number;
  cardFilter: string | null;
  status: AccessRequestStatus;
  turnNumber: number;
  expiresAt: string;
  decisionReason: string | null;
}
