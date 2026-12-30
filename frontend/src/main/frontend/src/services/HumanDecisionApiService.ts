import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { GameMessage, GameMessageList, OrchestratorDecision } from './ActiveGameAdministrationApiService';

export interface HumanMessage {
  id: number;
  slotKey: string;
  seat: number;
  message: string;
  createdAt: string;
  /** An administrator conversation message; its id can collide with a queue message id. */
  notice?: boolean;
}

@Injectable({ providedIn: 'root' })
export class HumanDecisionApiService {
  constructor(private readonly http: HttpClient) {}

  pending(seat: number, slotKey: string): Observable<OrchestratorDecision[]> {
    return this.http.get<OrchestratorDecision[]>(`${API_BASE_URL}/player/decisions`, {
      withCredentials: true, params: new HttpParams().set('seat', seat).set('slotKey', slotKey)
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

  notices(seat: number): Observable<HumanMessage[]> {
    return this.http.get<Omit<HumanMessage, 'notice'>[]>(`${API_BASE_URL}/player/messages/notices`, {
      withCredentials: true, params: new HttpParams().set('seat', seat)
    }).pipe(map(items => items.map(item => ({ ...item, notice: true }))));
  }

  conversation(seat: number): Observable<GameMessageList> {
    return this.http.get<GameMessageList>(`${API_BASE_URL}/player/messages/conversation`, {
      withCredentials: true, params: new HttpParams().set('seat', seat)
    });
  }

  sendConversation(seat: number, slotKey: string, text: string, parentId: number | null): Observable<GameMessage> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<GameMessage>(`${API_BASE_URL}/player/messages/conversation`,
      { seat, slotKey, text, parentId },
      { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } });
  }

  acknowledge(message: HumanMessage): Observable<void> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    const path = message.notice ? 'notices/' : '';
    return this.http.post<void>(`${API_BASE_URL}/player/messages/${path}${message.id}/ack`,
      { seat: message.seat, slotKey: message.slotKey },
      { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } });
  }
}
