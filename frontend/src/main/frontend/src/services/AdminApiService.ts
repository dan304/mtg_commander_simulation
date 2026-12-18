import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { API_BASE_URL } from '../environments/api';

/** Calls /api/admin routes with the human session cookie and CSRF token. Login is triggered explicitly via login button only. */
@Injectable({ providedIn: 'root' })
export class AdminApiService {
  readonly baseUrl = `${API_BASE_URL}/admin`;

  constructor(private readonly http: HttpClient) {}

  get<T>(path: string): Observable<T> {
    return this.withLogin(() => this.http.get<T>(`${this.baseUrl}${path}`, this.options()));
  }

  put<T>(path: string, body: unknown): Observable<T> {
    return this.withLogin(() => this.http.put<T>(`${this.baseUrl}${path}`, body, this.options()));
  }

  post<T>(path: string, body: unknown = {}): Observable<T> {
    return this.withLogin(() => this.http.post<T>(`${this.baseUrl}${path}`, body, this.options()));
  }

  delete<T>(path: string): Observable<T> {
    return this.withLogin(() => this.http.delete<T>(`${this.baseUrl}${path}`, this.options()));
  }

  private options(): { withCredentials: true; headers: { 'X-XSRF-TOKEN': string } } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }

  private withLogin<T>(call: () => Observable<T>): Observable<T> {
    // Simply propagate the call - no automatic login prompt
    // Login should only be triggered explicitly via the login button
    return call();
  }

  /** Explicit login method - only called when user clicks the login button */
  login(password: string): Observable<unknown> {
    return this.http.post(`${this.baseUrl}/login`, { password }, { withCredentials: true }).pipe(
      catchError(error => {
        if (error?.status === 401) {
          return throwError(() => new Error('Invalid admin password.'));
        }
        return throwError(() => error);
      })
    );
  }
}
