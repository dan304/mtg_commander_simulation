import { AccessLeaseStatus } from '../enums/AccessLeaseStatus';
import { AccessScope } from '../enums/AccessScope';

export interface AccessLeaseView {
  id: number;
  requestId: number;
  gameSessionId: number;
  requesterSeat: number;
  targetSeat: number;
  scope: AccessScope;
  maxAmount: number;
  allowedZones: string | null;
  cardFilter: string | null;
  maxUses: number;
  usesConsumed: number;
  status: AccessLeaseStatus;
  createdAt: string;
  expiresAt: string;
}
