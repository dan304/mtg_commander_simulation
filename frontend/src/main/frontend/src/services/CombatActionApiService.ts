import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from './AdminApiService';

export interface CombatCard {
  id: number;
  name: string;
  power: number;
  toughness: number;
  imagePath: string | null;
  keywords: string[];
  manualReview: boolean;
  restriction: string | null;
}

export interface CombatAction {
  id: number;
  type: 'DECLARE_ATTACKERS' | 'DECLARE_BLOCKERS';
  seat: number;
  attackerSeat: number | null;
  state: string;
  version: number;
  attackerCount: number;
}

export interface BlockAssignment {
  attackerId: number;
  blockerIds: number[];
}

export interface AttackTarget {
  seat: number;
  cardIds: number[];
}

export interface AttackOptions {
  creatures: CombatCard[];
  opponents: number[];
}

export interface AttackerEstimate {
  attackerId: number;
  blockers: number;
  powerBlocked: number;
  blockerToughness: number;
  damageToAttacker: number;
}

export interface CombatEstimate {
  totalAttackPower: number;
  damageToDefender: number;
  attackerLifeGain: number;
  defenderLifeGain: number;
  attackers: AttackerEstimate[];
  damage: string[];
  incomplete: boolean;
}

export interface Blocking {
  action: CombatAction;
  attackers: CombatCard[];
  battlefield: CombatCard[];
  assignments: BlockAssignment[];
  estimate: CombatEstimate;
}

export interface CombatReview {
  action: CombatAction;
  detail: string;
}

@Injectable({ providedIn: 'root' })
export class CombatActionApiService {
  constructor(private readonly http: HttpClient, private readonly admin: AdminApiService) {}

  pending(slotKey: string, seat: number): Observable<CombatAction[]> {
    return this.get<CombatAction[]>('', slotKey, seat);
  }

  options(slotKey: string, seat: number): Observable<AttackOptions> {
    return this.get<AttackOptions>('/options', slotKey, seat);
  }

  /** An empty target list declines this combat. */
  declare(slotKey: string, seat: number, actionId: number | null, targets: AttackTarget[]): Observable<CombatAction> {
    return this.post<CombatAction>('/attack', { slotKey, seat, actionId, targets });
  }

  blocking(slotKey: string, seat: number, actionId: number): Observable<Blocking> {
    return this.get<Blocking>(`/${actionId}/blocking`, slotKey, seat);
  }

  saveBlocks(slotKey: string, seat: number, actionId: number, assignments: BlockAssignment[],
             confirm: boolean): Observable<Blocking> {
    return this.post<Blocking>(`/${actionId}/${confirm ? 'confirm' : 'draft'}`, { slotKey, seat, assignments });
  }

  reviews(slotKey: string): Observable<CombatReview[]> {
    return this.admin.get<CombatReview[]>(`/actions/combat/reviews?slotKey=${encodeURIComponent(slotKey)}`);
  }

  prompt(slotKey: string, seat: number): Observable<CombatAction> {
    return this.admin.post<CombatAction>('/actions/combat/prompt', { slotKey, seat });
  }

  review(slotKey: string, action: CombatAction, approve: boolean, reason: string): Observable<void> {
    return this.admin.post<void>(`/actions/combat/${action.id}/review`, {
      slotKey, version: action.version, approve, reason
    });
  }

  private get<T>(path: string, slotKey: string, seat: number): Observable<T> {
    return this.http.get<T>(`${API_BASE_URL}/player/combat${path}`, {
      withCredentials: true, params: new HttpParams().set('slotKey', slotKey).set('seat', seat)
    });
  }

  private post<T>(path: string, body: object): Observable<T> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<T>(`${API_BASE_URL}/player/combat${path}`, body, {
      withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' }
    });
  }
}
