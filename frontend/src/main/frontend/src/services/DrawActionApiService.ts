import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from './AdminApiService';

export interface DrawActionCard {
  id: number;
  name: string;
}

export interface DrawActionView {
  id: number;
  seat: number;
  amount: number;
  version: number;
  mayDraw: boolean;
  state: 'LEASED' | 'COMPLETED' | 'DISMISSED' | string;
  drawnCards: DrawActionCard[];
  result: string | null;
  gameMessageId: number | null;
}

export interface DrawActionStart {
  slotKey: string;
  gameVersion: number;
  seat: number;
  amount: number;
  mayDraw: boolean;
}

@Injectable({ providedIn: 'root' })
export class DrawActionApiService {
  constructor(private readonly http: HttpClient, private readonly admin: AdminApiService) {}

  startAdmin(request: DrawActionStart): Observable<DrawActionView> {
    return this.admin.post<DrawActionView>('/actions/draw', request);
  }

  requestLease(request: Pick<DrawActionStart, 'slotKey' | 'seat' | 'amount'>): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/player/draw-actions/request-lease`, request, {
      withCredentials: true,
      headers: this.csrfHeaders()
    });
  }

  drawDirectly(request: DrawActionStart): Observable<DrawActionView> {
    return this.http.post<DrawActionView>(`${API_BASE_URL}/player/draw-actions/direct`, request, {
      withCredentials: true,
      headers: this.csrfHeaders()
    });
  }

  pending(slotKey: string, seat: number): Observable<DrawActionView[]> {
    return this.http.get<DrawActionView[]>(`${API_BASE_URL}/player/draw-actions`, {
      withCredentials: true,
      params: new HttpParams().set('slotKey', slotKey).set('seat', seat)
    });
  }

  decide(action: DrawActionView, draw: boolean, slotKey: string): Observable<DrawActionView> {
    return this.http.post<DrawActionView>(`${API_BASE_URL}/player/draw-actions/${action.id}/decision`, {
      slotKey,
      seat: action.seat,
      actionVersion: action.version,
      draw
    }, {
      withCredentials: true,
      headers: this.csrfHeaders()
    });
  }

  acknowledge(action: DrawActionView, slotKey: string): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/player/draw-actions/${action.id}/ack`,
      { slotKey, seat: action.seat }, {
        withCredentials: true,
        headers: this.csrfHeaders()
      });
  }

  private csrfHeaders(): { 'X-XSRF-TOKEN': string } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' };
  }
}
