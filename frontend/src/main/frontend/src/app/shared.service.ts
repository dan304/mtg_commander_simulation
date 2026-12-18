import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { GameSession } from '../entities/GameSession';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL } from '../environments/api';

@Injectable({
  providedIn: 'root'
})
export class SharedService {

  private readonly baseUrl = `${API_BASE_URL}/game`;

  constructor(private http: HttpClient) { }

  getSaveSlots(): Observable<GameSession[]> {
    return this.http.get<GameSession[]>(this.baseUrl + '/slots');
  }

  deleteSaveSlot(slotKey: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${encodeURIComponent(slotKey)}`);
  }
}
