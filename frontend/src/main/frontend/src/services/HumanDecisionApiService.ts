import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { OrchestratorDecision } from './ActiveGameAdministrationApiService';

export interface HumanMessage {
  id: number;
  slotKey: string;
  seat: number;
  message: string;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class HumanDecisionApiService {
  constructor(private readonly http: HttpClient) {}

  pending(seat: number): Observable<OrchestratorDecision[]> {
    return this.http.get<OrchestratorDecision[]>(`${API_BASE_URL}/player/decisions`, {
      withCredentials: true, params: new HttpParams().set('seat', seat)
    });
  }

  reply(id: number, seat: number, slotKey: string, message: string, optionNumber: number | null): Observable<void> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<void>(`${API_BASE_URL}/player/decisions/${id}/reply`,
      { seat, slotKey, message, optionNumber },
      { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } });
  }

  messages(seat: number): Observable<HumanMessage[]> {
    return this.http.get<HumanMessage[]>(`${API_BASE_URL}/player/messages`, {
      withCredentials: true, params: new HttpParams().set('seat', seat)
    });
  }

  acknowledge(message: HumanMessage): Observable<void> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<void>(`${API_BASE_URL}/player/messages/${message.id}/ack`,
      { seat: message.seat, slotKey: message.slotKey },
      { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } });
  }
}
