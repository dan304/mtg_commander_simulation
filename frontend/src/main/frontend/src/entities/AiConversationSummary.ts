export interface AiConversationSummary {
  gameSessionId: number;
  seat: number;
  summaryText: string;
  updatedAt: string | null;
  summarizedMessageCount: number;
}

export interface UpdateSummaryRequest {
  summaryText: string;
}
