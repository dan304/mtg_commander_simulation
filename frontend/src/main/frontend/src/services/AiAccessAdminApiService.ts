import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AccessAuditFilter } from '../entities/AccessAuditFilter';
import { AccessAuditView } from '../entities/AccessAuditView';
import { AccessLeaseFilter } from '../entities/AccessLeaseFilter';
import { AccessLeaseView } from '../entities/AccessLeaseView';
import { AccessRequestView } from '../entities/AccessRequestView';
import { GrantDefinition } from '../entities/GrantDefinition';
import { AccessRequestFilter } from '../enums/AccessRequestFilter';
import { AdminApiService } from './AdminApiService';

export interface MulliganStatus {
  seat: number;
  status: string;
  mulliganCount: number;
  cardsToBottom: number;
  selectedCards: { id: number; name: string }[];
}

export interface SearchTypeOption {
  id: number;
  name: string;
  category: string;
}

export interface SearchCardOption {
  id: number;
  name: string;
  typeLine: string | null;
}

@Injectable({ providedIn: 'root' })
export class AiAccessAdminApiService {
  constructor(private readonly admin: AdminApiService) {}

  listMulligans(): Observable<MulliganStatus[]> {
    return this.admin.get<MulliganStatus[]>('/ai/mulligans');
  }

  decideMulligan(seat: number, approve: boolean): Observable<MulliganStatus> {
    return this.admin.post<MulliganStatus>(`/ai/mulligans/${seat}/decision`, { approve });
  }

  listRequests(status: AccessRequestFilter): Observable<AccessRequestView[]> {
    return this.admin.get<AccessRequestView[]>(
      `/ai/access-requests?status=${encodeURIComponent(status)}`
    );
  }

  listSearchTypes(): Observable<SearchTypeOption[]> {
    return this.admin.get<SearchTypeOption[]>('/ai/search-types');
  }

  listSearchLibrary(requestId: number): Observable<SearchCardOption[]> {
    return this.admin.get<SearchCardOption[]>(`/ai/access-requests/${requestId}/search-library`);
  }

  approve(id: number, grants: GrantDefinition[]): Observable<AccessLeaseView[]> {
    return this.admin.post<AccessLeaseView[]>(`/ai/access-requests/${id}/decision`, { approve: true, grants });
  }

  deny(id: number, reason: string): Observable<AccessLeaseView[]> {
    return this.admin.post<AccessLeaseView[]>(`/ai/access-requests/${id}/decision`, { approve: false, reason });
  }

  decideFromQueue(id: number, approve: boolean, amount: number | null, reason: string): Observable<void> {
    return this.admin.post<void>(`/ai/access-requests/${id}/queue-decision`, { approve, amount, reason });
  }

  listLeases(filters: AccessLeaseFilter = {}): Observable<AccessLeaseView[]> {
    const query = this.query({
      gameSessionId: filters.gameSessionId,
      seat: filters.seat
    });
    return this.admin.get<AccessLeaseView[]>(`/ai/access-leases${query}`);
  }

  revokeLease(id: number): Observable<AccessLeaseView> {
    return this.admin.post<AccessLeaseView>(`/ai/access-leases/${id}/revoke`);
  }

  listAudit(filters: AccessAuditFilter = {}): Observable<AccessAuditView[]> {
    const query = this.query({
      gameSessionId: filters.gameSessionId,
      turnNumber: filters.turnNumber,
      seat: filters.seat,
      from: filters.from,
      to: filters.to
    });
    return this.admin.get<AccessAuditView[]>(`/ai/access-audit${query}`);
  }

  private query(filters: Record<string, number | string | undefined>): string {
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== undefined && value !== '') {
        params.set(key, String(value));
      }
    });
    const encoded = params.toString();
    return encoded ? `?${encoded}` : '';
  }
}
