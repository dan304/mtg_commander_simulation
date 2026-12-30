import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';

export interface PreparedDeckSummary {
  id: number;
  name: string;
  description: string | null;
  commanderName?: string | null;
}

export interface PreparedDeckDetails extends PreparedDeckSummary {
  cards: DeckCardEntry[];
}

export interface DeckCardEntry {
  id: number;
  cardName: string;
  amount: number;
  commander: boolean;
  basicLand: boolean;
  imagePath?: string | null;
  backImagePath?: string | null;
}

export interface PreparedDeckUsage {
  assignedPlayers: string[];
  sessionTitles: string[];
}

export interface PlayerDeckAssignment {
  playerId: number;
  playerName: string;
  preparedDeckId: number | null;
}

@Injectable({ providedIn: 'root' })
export class PreparedDeckApiService {
  private readonly apiUrl = API_BASE_URL;

  constructor(private readonly http: HttpClient) {}

  listDecks(): Observable<PreparedDeckSummary[]> {
    return this.http.get<PreparedDeckSummary[]>(`${this.apiUrl}/prepared-decks`);
  }

  getDeckDetails(id: number): Observable<PreparedDeckDetails> {
    return this.http.get<PreparedDeckDetails>(`${this.apiUrl}/prepared-decks/${id}`);
  }

  updateDeckDetails(
    id: number,
    name: string,
    description: string,
    cards?: Array<{ id: number; amount: number }>
  ): Observable<PreparedDeckDetails> {
    return this.http.put<PreparedDeckDetails>(`${this.apiUrl}/prepared-decks/${id}`, { name, description, cards });
  }

  getDeckUsage(id: number): Observable<PreparedDeckUsage> {
    return this.http.get<PreparedDeckUsage>(`${this.apiUrl}/prepared-decks/${id}/usage`);
  }

  deleteDeck(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/prepared-decks/${id}`);
  }

  getAssignments(): Observable<PlayerDeckAssignment[]> {
    return this.http.get<PlayerDeckAssignment[]>(`${this.apiUrl}/game/deck-assignments`);
  }

  saveAssignments(assignments: PlayerDeckAssignment[]): Observable<PlayerDeckAssignment[]> {
    const body = {
      assignments: assignments.map(({ playerId, preparedDeckId }) => ({ playerId, preparedDeckId }))
    };
    return this.http.put<PlayerDeckAssignment[]>(`${this.apiUrl}/game/deck-assignments`, body);
  }
}
