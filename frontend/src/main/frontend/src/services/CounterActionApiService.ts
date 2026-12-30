import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from './AdminApiService';

export interface CounterAction {
  id: number;
  seat: number;
  cardIds: number[];
  counterType: string;
  counterName: string;
  amount: number;
  version: number;
  state: string;
  mayAdd: boolean;
  result: string | null;
  messageId: number | null;
  leaseId: number | null;
  removal?: boolean;
  requesterSeat?: number | null;
  stacks?: CounterStack[];
}

export interface CounterStack {
  name: string;
  selected: number;
  total: number;
}

export interface CounterRevision {
  cardIds: number[];
  counterType: string;
  counterName: string;
  amount: number;
  reason: string;
}

export function counterStackSummary(action: CounterAction): string {
  return (action.stacks ?? []).map(stack => `${stack.selected} of ${stack.total} ${stack.name} tokens`).join('; ');
}

export const COUNTER_TYPES = ['+1/+1', '-1/-1', 'Charge', 'Loyalty', 'Poison', 'Energy', 'Stun', 'Saga', 'Quest',
  'Persist', 'Progress', 'Other'];

export interface CounterStart {
  slotKey: string;
  gameVersion: number;
  cardIds: number[];
  counterType: string;
  counterName: string;
  amount: number;
  mayAdd: boolean;
  removal?: boolean;
  recipientSeat?: number | null;
}

export interface CounterReview {
  action: CounterAction;
  requesterSeat: number;
  source: string;
  reason: string;
  expiresAt: string;
}

@Injectable({ providedIn: 'root' })
export class CounterActionApiService {
  constructor(private readonly http: HttpClient, private readonly admin: AdminApiService) {}

  start(request: CounterStart): Observable<CounterAction> {
    return this.admin.post<CounterAction>('/actions/counters', request);
  }

  request(request: CounterStart, seat: number): Observable<CounterAction> {
    return this.post<CounterAction>('/request', {
      slotKey: request.slotKey, gameVersion: request.gameVersion, cardIds: request.cardIds,
      counterType: request.counterType, counterName: request.counterName, amount: request.amount, seat,
      removal: !!request.removal, source: 'Player request',
      reason: `Player requested a counter ${request.removal ? 'removal' : 'addition'}.` });
  }

  pending(slotKey: string, seat: number): Observable<CounterAction[]> {
    return this.http.get<CounterAction[]>(`${API_BASE_URL}/player/counter-actions`, {
      withCredentials: true, params: new HttpParams().set('slotKey', slotKey).set('seat', seat)
    });
  }

  choose(slotKey: string, action: CounterAction, accept: boolean): Observable<CounterAction> {
    return this.post<CounterAction>(`/${action.id}/decision`, {
      slotKey, seat: action.seat, actionVersion: action.version, accept
    });
  }

  revise(slotKey: string, gameVersion: number, action: CounterAction,
         revision: CounterRevision): Observable<CounterAction> {
    return this.post<CounterAction>(`/${action.id}/revise`, {
      slotKey, gameVersion, seat: action.requesterSeat, actionVersion: action.version, ...revision
    });
  }

  acknowledge(slotKey: string, action: CounterAction): Observable<void> {
    return this.post<void>(`/${action.id}/ack`, { slotKey, seat: action.seat });
  }

  reviews(slotKey: string): Observable<CounterReview[]> {
    return this.admin.get<CounterReview[]>(`/actions/counters/reviews?slotKey=${encodeURIComponent(slotKey)}`);
  }

  review(slotKey: string, action: CounterAction, approve: boolean, reason: string, retry = false): Observable<void> {
    return this.admin.post<void>(`/actions/counters/${action.id}/review`, {
      slotKey, version: action.version, approve, reason, retry
    });
  }

  private post<T>(path: string, body: object): Observable<T> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<T>(`${API_BASE_URL}/player/counter-actions${path}`, body, {
      withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' }
    });
  }
}
