import { AccessActorType } from '../enums/AccessActorType';
import { AccessAuditEventType } from '../enums/AccessAuditEventType';
import { AccessScope } from '../enums/AccessScope';

export interface AccessAuditView {
  id: number;
  gameSessionId: number;
  turnNumber: number;
  eventType: AccessAuditEventType;
  requestId: number | null;
  leaseId: number | null;
  actorType: AccessActorType;
  actorSeat: number | null;
  targetSeat: number | null;
  scope: AccessScope | null;
  createdAt: string;
}
