export interface ReviewForm {
  maxAmount: number;
  allowedZones: string;
  cardFilter: string;
  validMinutes: number;
  maxUses: number;
  denyReason: string;
  searchTypeIds: number[];
  searchCardIds: number[];
  searchEligibility: '' | 'restricted' | 'all';
}
