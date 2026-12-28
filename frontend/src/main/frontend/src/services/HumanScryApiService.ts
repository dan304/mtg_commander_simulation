import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, switchMap } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { PlayerInteractionResult } from './PlayerControlService';

export interface ScryView {
  id: number;
  slotKey: string;
  seat: number;
  amount: number;
  version: number;
  cards: { id: number; name: string; imagePath: string | null }[];
  stack: number[];
  top: number[];
  bottom: number[];
  graveyard?: number[];
  stale: boolean;
}

export interface ScryLayout {
  version: number;
  stack: number[];
  top: number[];
  bottom: number[];
}

export interface LibraryActionResult {
  previousGameVersion: number;
  gameVersion: number;
  libraryIds: number[];
  graveyardIds?: number[];
}

export type LibraryActionStartResult = ScryView | PlayerInteractionResult;

@Injectable({ providedIn: 'root' })
export class HumanScryApiService {
  constructor(private readonly http: HttpClient) {}

  session(): Observable<{ authenticated: boolean; seat?: number; hasProtectedSeats?: boolean }> {
    return this.http.get<{ authenticated: boolean; seat?: number; hasProtectedSeats?: boolean }>(`${API_BASE_URL}/player/session`,
      { withCredentials: true });
  }

  start(slotKey: string, gameVersion: number, seat: number, amount: number,
    libraryIds: number[], action: 'scry' | 'surveil' = 'scry', admin = false): Observable<LibraryActionStartResult> {
    if (action === 'surveil' && !admin) {
      return this.session().pipe(switchMap(session => session.authenticated
        ? this.http.post<PlayerInteractionResult>(`${API_BASE_URL}/player/interactions`,
          { slotKey, gameVersion, seat, amount, libraryIds, action: 'SURVEIL' }, this.options())
        : this.http.post<ScryView>(`${API_BASE_URL}/player/surveil`,
          { slotKey, gameVersion, seat, amount, libraryIds }, this.options())));
    }
    const path = action === 'surveil' ? (admin ? 'admin/actions/surveil' : 'player/surveil') : 'admin/scry';
    return this.http.post<ScryView>(`${API_BASE_URL}/${path}`,
      { slotKey, gameVersion, seat, amount, libraryIds }, this.options());
  }

  pending(slotKey: string, seat: number, action: 'scry' | 'surveil' = 'scry'): Observable<ScryView[]> {
    return this.http.get<ScryView[]>(`${API_BASE_URL}/player/${action}`, {
      ...this.options(), params: this.params(slotKey, seat)
    });
  }

  update(scry: ScryView, layout: ScryLayout, action: 'scry' | 'surveil' = 'scry'): Observable<ScryView> {
    return this.http.put<ScryView>(`${API_BASE_URL}/player/${action}/${scry.id}`, this.layout(layout, action), {
      ...this.options(), params: this.params(scry.slotKey, scry.seat)
    });
  }

  complete(scry: ScryView, layout: ScryLayout, action: 'scry' | 'surveil' = 'scry'): Observable<LibraryActionResult> {
    return this.http.post<LibraryActionResult>(
      `${API_BASE_URL}/player/${action}/${scry.id}/complete`, this.layout(layout, action), {
        ...this.options(), params: this.params(scry.slotKey, scry.seat)
      });
  }

  private layout(layout: ScryLayout, action: 'scry' | 'surveil'): ScryLayout & { graveyard?: number[] } {
    return action === 'surveil' ? { ...layout, bottom: [], graveyard: layout.bottom } : layout;
  }

  private params(slotKey: string, seat: number): HttpParams {
    return new HttpParams().set('slotKey', slotKey).set('seat', seat);
  }

  private options(): { withCredentials: true; headers: { 'X-XSRF-TOKEN': string } } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }
}
