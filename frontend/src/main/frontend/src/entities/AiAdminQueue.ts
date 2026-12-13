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
  kind: 'MOVE' | 'DECISION';
  move: AiMove | null;
  decision: AiDecision | null;
  acknowledged: boolean;
  status: 'PENDING' | 'COMPLETED' | 'FAILED';
  errorMessage?: string | null;
  createdAt: string;
  replies: AiQueueReply[];
  turnNumber: number;
}

export interface AiAdminQueue {
  slotKey: string;
  currentTurn: number;
  items: AiQueueItem[];
}
