import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from './AdminApiService';

export type LifeDirection = 'GAIN' | 'LOSS';

export interface LifeAction {
  id: number;
  seat: number;
  amount: number;
  direction: LifeDirection;
  version: number;
  state: string;
  mayChange: boolean;
  lifeTotal: number | null;
  result: string | null;
  messageId: number | null;
  leaseId: number | null;
}

export interface LifeStart {
  slotKey: string;
  gameVersion: number;
  seat: number;
  amount: number;
  direction: LifeDirection;
  mayChange: boolean;
}

export interface LifeReview {
  action: LifeAction;
  source: string;
  reason: string;
  expiresAt: string;
}

@Injectable({ providedIn: 'root' })
export class LifeActionApiService {
  constructor(private readonly http: HttpClient, private readonly admin: AdminApiService) {}

  start(request: LifeStart): Observable<LifeAction> {
    return this.admin.post<LifeAction>('/actions/life', request);
  }

  direct(request: LifeStart): Observable<LifeAction> {
    return this.post<LifeAction>('/direct', request);
  }

  request(request: LifeStart): Observable<void> {
    return this.post<void>('/request', {
      slotKey: request.slotKey, gameVersion: request.gameVersion, seat: request.seat,
      amount: request.amount, direction: request.direction,
      source: 'Player request', reason: 'Player requested a life change.'
    });
  }

  pending(slotKey: string, seat: number): Observable<LifeAction[]> {
    return this.http.get<LifeAction[]>(`${API_BASE_URL}/player/life-actions`, {
      withCredentials: true, params: new HttpParams().set('slotKey', slotKey).set('seat', seat)
    });
  }

  choose(slotKey: string, action: LifeAction, accept: boolean): Observable<LifeAction> {
    return this.post<LifeAction>(`/${action.id}/decision`, {
      slotKey, seat: action.seat, actionVersion: action.version, accept
    });
  }

  acknowledge(slotKey: string, action: LifeAction): Observable<void> {
    return this.post<void>(`/${action.id}/ack`, { slotKey, seat: action.seat });
  }

  reviews(slotKey: string): Observable<LifeReview[]> {
    return this.admin.get<LifeReview[]>(`/actions/life/reviews?slotKey=${encodeURIComponent(slotKey)}`);
  }

  review(slotKey: string, action: LifeAction, approve: boolean, reason: string): Observable<void> {
    return this.admin.post<void>(`/actions/life/${action.id}/review`, {
      slotKey, version: action.version, approve, reason
    });
  }

  private post<T>(path: string, body: object): Observable<T> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<T>(`${API_BASE_URL}/player/life-actions${path}`, body, {
      withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' }
    });
  }
}
