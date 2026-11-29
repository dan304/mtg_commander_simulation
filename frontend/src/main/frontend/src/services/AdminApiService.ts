import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, switchMap, throwError } from 'rxjs';

/** Calls /api/admin routes with the human session cookie and CSRF token, prompting for a login on 401. */
@Injectable({ providedIn: 'root' })
export class AdminApiService {
  readonly baseUrl = 'http://localhost:8080/api/admin';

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

  private options(): { withCredentials: true; headers: { 'X-XSRF-TOKEN': string } } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }

  private withLogin<T>(call: () => Observable<T>): Observable<T> {
    return call().pipe(
      catchError(error => error?.status === 401
        ? this.login().pipe(switchMap(() => call()))
        : throwError(() => error))
    );
  }

  private login(): Observable<unknown> {
    const password = window.prompt('Admin password (see the backend log if app.admin.password is not set)');
    if (password === null) {
      return throwError(() => new Error('Admin login was cancelled.'));
    }
    return this.http.post(`${this.baseUrl}/login`, { password }, { withCredentials: true });
  }
}
