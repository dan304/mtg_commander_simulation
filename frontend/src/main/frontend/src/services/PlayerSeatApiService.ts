import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface PlayerSeat {
  seat: number;
  human: boolean;
}

@Injectable({ providedIn: 'root' })
export class PlayerSeatApiService {
  private readonly apiUrl = 'http://localhost:8080/api/seats';

  constructor(private readonly http: HttpClient) {}

  listSeats(): Observable<PlayerSeat[]> {
    return this.http.get<PlayerSeat[]>(this.apiUrl);
  }

  setHuman(seat: number, human: boolean): Observable<PlayerSeat> {
    return this.http.put<PlayerSeat>(`${this.apiUrl}/${seat}/human`, { human });
  }

  getApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.http.get<{ apiKey: string }>(`${this.apiUrl}/${seat}/api-key`);
  }

  regenerateApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.http.post<{ apiKey: string }>(`${this.apiUrl}/${seat}/api-key`, {});
  }
}
