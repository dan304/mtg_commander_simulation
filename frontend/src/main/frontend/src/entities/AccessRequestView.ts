import { AccessRequestStatus } from '../enums/AccessRequestStatus';
import { AccessScope } from '../enums/AccessScope';

export interface AccessRequestView {
  id: number;
  requesterSeat: number;
  targetSeat: number;
  scope: AccessScope;
  sourceCardName: string;
  reason: string;
  requestedAmount: number;
  cardFilter: string | null;
  status: AccessRequestStatus;
  turnNumber: number;
  createdAt: string;
  expiresAt: string;
  decidedAt: string | null;
  decisionReason: string | null;
  searchSpec?: {
    mode: string;
    textFilter: string;
    types: string[];
    searchFirstHalf: boolean;
    destination: string;
    reveal: boolean;
    shuffle: boolean;
    tapped: boolean;
  } | null;
}
