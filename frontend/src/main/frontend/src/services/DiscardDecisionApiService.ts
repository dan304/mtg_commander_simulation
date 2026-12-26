import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { API_BASE_URL } from '../environments/api';

export interface DiscardDecision {
  id: number;
  slotKey: string;
  seat: number;
  minimum: number;
  maximum: number;
  version: number;
  state: 'PROPOSED' | 'RESPONDED' | 'TRY_AGAIN' | 'COMPLETED' | 'DISMISSED';
  selected: number[];
  resolutionReason: string | null;
  cleanupTurn: number | null;
  hand: { id: number; name: string | null; text: string | null; manaCost: string | null; typeLine: string | null }[];
}

@Injectable({ providedIn: 'root' })
export class DiscardDecisionApiService {
  constructor(private readonly http: HttpClient) {}

  pending(slot: string, seat: number, admin: boolean) {
    return this.http.get<DiscardDecision[]>(`${API_BASE_URL}/${admin ? 'admin' : 'player'}/discards`,
      { params: this.params(slot, seat) });
  }

  select(decision: DiscardDecision, cardIds: number[]) {
    return this.http.post<DiscardDecision>(`${API_BASE_URL}/player/discards/${decision.id}/select`,
      { version: decision.version, cardIds }, { params: this.params(decision.slotKey, decision.seat) });
  }

  resolve(decision: DiscardDecision, command: 'approve' | 'deny' | 'resend', reason: string) {
    return this.http.post<DiscardDecision>(`${API_BASE_URL}/admin/discards/${decision.id}/${command}`,
      { version: decision.version, reason }, { params: this.params(decision.slotKey, decision.seat) });
  }

  handLimit(slot: string, seat: number) {
    return this.http.get<{ maximum: number | null }>(`${API_BASE_URL}/admin/discards/hand-limit`,
      { params: this.params(slot, seat) });
  }

  seats(slot: string) {
    return this.http.get<number[]>(`${API_BASE_URL}/admin/discards/seats`,
      { params: new HttpParams().set('slotKey', slot) });
  }

  setHandLimit(slot: string, seat: number, maximum: number | null) {
    return this.http.post<{ maximum: number | null }>(`${API_BASE_URL}/admin/discards/hand-limit`,
      { maximum }, { params: this.params(slot, seat) });
  }

  private params(slot: string, seat: number): HttpParams {
    return new HttpParams().set('slotKey', slot).set('seat', seat);
  }
}
