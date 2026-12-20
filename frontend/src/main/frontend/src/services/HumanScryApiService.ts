import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';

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
  stale: boolean;
}

export interface ScryLayout {
  version: number;
  stack: number[];
  top: number[];
  bottom: number[];
}

@Injectable({ providedIn: 'root' })
export class HumanScryApiService {
  constructor(private readonly http: HttpClient) {}

  session(): Observable<{ authenticated: boolean; seat?: number }> {
    return this.http.get<{ authenticated: boolean; seat?: number }>(`${API_BASE_URL}/player/session`,
      { withCredentials: true });
  }

  start(slotKey: string, gameVersion: number, seat: number, amount: number,
    libraryIds: number[]): Observable<ScryView> {
    return this.http.post<ScryView>(`${API_BASE_URL}/admin/scry`,
      { slotKey, gameVersion, seat, amount, libraryIds }, this.options());
  }

  pending(slotKey: string, seat: number): Observable<ScryView[]> {
    return this.http.get<ScryView[]>(`${API_BASE_URL}/player/scry`, {
      ...this.options(), params: this.params(slotKey, seat)
    });
  }

  update(scry: ScryView, layout: ScryLayout): Observable<ScryView> {
    return this.http.put<ScryView>(`${API_BASE_URL}/player/scry/${scry.id}`, layout, {
      ...this.options(), params: this.params(scry.slotKey, scry.seat)
    });
  }

  complete(scry: ScryView, layout: ScryLayout): Observable<{
    previousGameVersion: number; gameVersion: number; libraryIds: number[];
  }> {
    return this.http.post<{ previousGameVersion: number; gameVersion: number; libraryIds: number[] }>(
      `${API_BASE_URL}/player/scry/${scry.id}/complete`, layout, {
        ...this.options(), params: this.params(scry.slotKey, scry.seat)
      });
  }

  private params(slotKey: string, seat: number): HttpParams {
    return new HttpParams().set('slotKey', slotKey).set('seat', seat);
  }

  private options(): { withCredentials: true; headers: { 'X-XSRF-TOKEN': string } } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }
}
