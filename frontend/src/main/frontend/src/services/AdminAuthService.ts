import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { AdminApiService } from './AdminApiService';

@Injectable({ providedIn: 'root' })
export class AdminAuthService {
  private readonly isAdminAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  readonly isAdminAuthenticated$: Observable<boolean> = this.isAdminAuthenticatedSubject.asObservable();

  constructor(private readonly adminApi: AdminApiService) {
    // Check authentication status on service initialization
    this.checkAuth();
  }

  get isAdminAuthenticated(): boolean {
    return this.isAdminAuthenticatedSubject.value;
  }

  checkAuth(): void {
    this.adminApi.get('/session').subscribe({
      next: () => this.isAdminAuthenticatedSubject.next(true),
      error: () => this.isAdminAuthenticatedSubject.next(false)
    });
  }

  setAuthenticated(authenticated: boolean): void {
    this.isAdminAuthenticatedSubject.next(authenticated);
  }
}