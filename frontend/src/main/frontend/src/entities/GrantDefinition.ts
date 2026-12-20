import { AccessScope } from '../enums/AccessScope';

export interface GrantDefinition {
  scope: AccessScope;
  targetSeat: number;
  maxAmount: number;
  allowedZones: string | null;
  cardFilter: string | null;
  validMinutes: number;
  maxUses: number;
  searchTypeIds?: number[];
  searchCardIds?: number[];
}
