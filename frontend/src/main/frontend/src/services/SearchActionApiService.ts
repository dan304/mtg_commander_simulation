import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../environments/api';

export interface SearchOptions {
  mode: 'ALL' | 'FILTERED' | 'SECTION';
  textFilter: string;
  types: string[];
  searchFirstHalf: boolean;
  destination: 'HAND' | 'BATTLEFIELD' | 'LIBRARY_TOP' | 'LIBRARY_BOTTOM';
  reveal: boolean;
  shuffle: boolean;
  tapped: boolean;
}

export interface SearchCard {
  id: number;
  name: string;
  imagePath: string | null;
  typeLine: string | null;
  text: string | null;
}

export interface SearchActionView {
  id: number;
  slotKey: string;
  seat: number;
  amount: number;
  version: number;
  options: SearchOptions;
  primary: SearchCard[];
  fallback: SearchCard[];
  selectedCards: SearchCard[];
  fallbackCandidateIds: number[];
  fallbackLimit: number;
  selected: number[];
  stale: boolean;
  state: string;
}

export interface SearchActionResult {
  previousGameVersion: number;
  gameVersion: number;
  seat: number;
  libraryIds: number[];
  handIds: number[];
  battlefieldIds: number[];
  landIds: number[];
}

export interface SearchActionStart {
  slotKey: string;
  gameVersion: number;
  seat: number;
  amount: number;
  options: SearchOptions;
  libraryIds: number[];
}

export interface SearchReview {
  action: SearchActionView;
  requestId: number | null;
  leaseId: number | null;
  messageId: number | null;
  responseMessageId: number | null;
  sourceCardName: string;
  reason: string;
  expiresAt: string | null;
  library: SearchCard[];
}

@Injectable({ providedIn: 'root' })
export class SearchActionApiService {
  constructor(private readonly http: HttpClient) {}

  session(): Observable<{ authenticated: boolean; seat?: number; hasProtectedSeats?: boolean }> {
    return this.http.get<{ authenticated: boolean; seat?: number; hasProtectedSeats?: boolean }>(
      `${API_BASE_URL}/player/session`, { withCredentials: true });
  }

  pending(slotKey: string, seat: number): Observable<SearchActionView[]> {
    return this.http.get<SearchActionView[]>(`${API_BASE_URL}/player/search-actions`, {
      ...this.options(), params: this.params(slotKey, seat)
    });
  }

  update(action: SearchActionView, cardIds: number[]): Observable<SearchActionView> {
    return this.http.put<SearchActionView>(`${API_BASE_URL}/player/search-actions/${action.id}`,
      { version: action.version, cardIds }, {
        ...this.options(), params: this.params(action.slotKey, action.seat)
      });
  }

  complete(action: SearchActionView): Observable<SearchActionView> {
    return this.http.post<SearchActionView>(
      `${API_BASE_URL}/player/search-actions/${action.id}/complete`, { version: action.version }, {
        ...this.options(), params: this.params(action.slotKey, action.seat)
      });
  }

  startAdmin(request: SearchActionStart): Observable<SearchActionView> {
    return this.http.post<SearchActionView>(`${API_BASE_URL}/admin/actions/search`, request,
      this.options());
  }

  request(request: SearchActionStart): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/player/search-actions`, {
      slotKey: request.slotKey, requesterSeat: request.seat, targetSeat: request.seat,
      amount: request.amount, sourceCardName: 'Human search request',
      reason: 'Search the library using the requested options.', options: request.options
    }, this.options());
  }

  reviews(slotKey: string): Observable<SearchReview[]> {
    return this.http.get<SearchReview[]>(`${API_BASE_URL}/admin/actions/search/reviews`, {
      ...this.options(), params: new HttpParams().set('slotKey', slotKey)
    });
  }

  review(review: SearchReview, outcome: 'APPROVE' | 'TRY_AGAIN' | 'DISMISS', reason: string,
    amount: number, validMinutes: number, cardIds: number[]): Observable<SearchActionResult | null> {
    return this.http.post<SearchActionResult | null>(
      `${API_BASE_URL}/admin/actions/search/${review.action.id}/review`, {
        slotKey: review.action.slotKey, version: review.action.version, outcome, reason,
        amount, validMinutes, typeIds: [], cardIds
      }, this.options());
  }

  private params(slotKey: string, seat: number): HttpParams {
    return new HttpParams().set('slotKey', slotKey).set('seat', seat);
  }

  private options(): { withCredentials: true; headers: { 'X-XSRF-TOKEN': string } } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }
}
