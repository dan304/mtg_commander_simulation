import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AdminApiService } from './AdminApiService';

export interface PlayerSeat {
  seat: number;
  human: boolean;
}

@Injectable({ providedIn: 'root' })
export class PlayerSeatApiService {
  constructor(private readonly admin: AdminApiService) {}

  listSeats(): Observable<PlayerSeat[]> {
    return this.admin.get<PlayerSeat[]>('/seats');
  }

  setHuman(seat: number, human: boolean): Observable<PlayerSeat> {
    return this.admin.put<PlayerSeat>(`/seats/${seat}/human`, { human });
  }

  getApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.admin.get<{ apiKey: string }>(`/seats/${seat}/api-key`);
  }

  regenerateApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.admin.post<{ apiKey: string }>(`/seats/${seat}/api-key`);
  }
}
