import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from '../services/AdminApiService';

export interface ImportStats {
  importDate: string | null;
  cardsImported: number;
  uniqueTypesImported: number;
}

export interface DatabaseOverview {
  cardCount: number;
  playerCount: number;
  potentialCommandersCount: number;
  uniqueSavedGamesCount: number;
  completeDecksCount: number;
  incompleteDecksCount: number;
  lastImportStats: ImportStats;
}

export interface TableInfo {
  tableName: string;
  sizePretty: string;
  sizeBytes: number;
  sizeMb: number;
  rowCount: number;
}

export interface CardArtSyncResult {
  downloaded: number;
  reused: number;
  skipped: number;
  unmatched: number;
  failed: number;
  persisted: number;
}

@Injectable({
  providedIn: 'root'
})
export class ImportService {
  private readonly baseUrl = `${API_BASE_URL}/import`;

  constructor(private http: HttpClient, private readonly adminApi: AdminApiService) { }

  importCards(lines: number): Observable<string> {
    const params = new HttpParams()
      .set('lines', lines);
    return this.http.post(`${this.baseUrl}/cards`, null, {
      params,
      responseType: 'text'
    });
  }

  importDeck(file: File): Observable<string> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.baseUrl}/deck`, formData, {
      responseType: 'text'
    });
  }

  importCardArtUris(file: File | null, configuredPath?: string): Observable<string> {
    let params = new HttpParams();
    if (configuredPath) {
      params = params.set('path', configuredPath);
    }
    if (file) {
      const formData = new FormData();
      formData.append('file', file);
      return this.http.post(`${this.baseUrl}/card-art-uris`, formData, {
        params,
        responseType: 'text'
      });
    }
    return this.http.post(`${this.baseUrl}/card-art-uris`, null, {
      params,
      responseType: 'text'
    });
  }

  syncCardArt(): Observable<CardArtSyncResult> {
    return this.http.post<CardArtSyncResult>(`${this.baseUrl}/card-art-sync`, null);
  }

  syncDeckCardArt(deckId: number): Observable<CardArtSyncResult> {
    return this.adminApi.post<CardArtSyncResult>(`/card-art-sync/${deckId}`);
  }

  getImportStats(deckImport: boolean): Observable<ImportStats> {
    return this.http.get<ImportStats>(`${this.baseUrl}/statistics`, {
      params: new HttpParams().set('deckImport', deckImport.toString())
    });
  }

  getDatabaseOverview(): Observable<DatabaseOverview> {
    return this.http.get<DatabaseOverview>(`${API_BASE_URL}/database/overview`);
  }

  getTableInfo(): Observable<TableInfo[]> {
    return this.http.get<TableInfo[]>(`${API_BASE_URL}/database/table-info`);
  }
}
