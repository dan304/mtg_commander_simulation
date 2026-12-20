import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { AdminApiService } from './AdminApiService';

@Injectable({ providedIn: 'root' })
export class AdminAuthService {
  private readonly isAdminAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  readonly isAdminAuthenticated$: Observable<boolean> = this.isAdminAuthenticatedSubject.asObservable();
  private readonly authResolvedSubject = new BehaviorSubject<boolean>(false);
  readonly authResolved$: Observable<boolean> = this.authResolvedSubject.asObservable();

  constructor(private readonly adminApi: AdminApiService) {
    // Check authentication status on service initialization
    this.checkAuth();
  }

  get isAdminAuthenticated(): boolean {
    return this.isAdminAuthenticatedSubject.value;
  }

  checkAuth(): void {
    this.adminApi.get('/session').subscribe({
      next: () => {
        this.isAdminAuthenticatedSubject.next(true);
        this.authResolvedSubject.next(true);
      },
      error: () => {
        this.isAdminAuthenticatedSubject.next(false);
        this.authResolvedSubject.next(true);
      }
    });
  }

  setAuthenticated(authenticated: boolean): void {
    this.isAdminAuthenticatedSubject.next(authenticated);
    this.authResolvedSubject.next(true);
  }
}
