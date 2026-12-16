import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AdminApiService } from './AdminApiService';

export interface PlayerSeat {
  seat: number;
  human: boolean;
  ollamaModel?: string | null;
  pinEnabled?: boolean;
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

  listOllamaModels(): Observable<string[]> {
    return this.admin.get<string[]>('/seats/ollama-models');
  }

  setOllamaModel(seat: number, ollamaModel: string | null): Observable<PlayerSeat> {
    return this.admin.put<PlayerSeat>(`/seats/${seat}/ollama-model`, { ollamaModel });
  }

  getApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.admin.get<{ apiKey: string }>(`/seats/${seat}/api-key`);
  }

  regenerateApiKey(seat: number): Observable<{ apiKey: string }> {
    return this.admin.post<{ apiKey: string }>(`/seats/${seat}/api-key`);
  }

  setPin(seat: number, enabled: boolean): Observable<{ pinEnabled: boolean; pin?: string }> {
    return this.admin.put<{ pinEnabled: boolean; pin?: string }>(`/seats/${seat}/pin`, { enabled });
  }

  regeneratePin(seat: number): Observable<{ pinEnabled: boolean; pin: string }> {
    return this.admin.post<{ pinEnabled: boolean; pin: string }>(`/seats/${seat}/pin`);
  }
}
