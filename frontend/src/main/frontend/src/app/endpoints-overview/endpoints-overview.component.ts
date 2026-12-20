import { Component, OnInit } from '@angular/core';
import { AccessAuditFilter } from '../../entities/AccessAuditFilter';
import { AccessAuditView } from '../../entities/AccessAuditView';
import { AccessLeaseFilter } from '../../entities/AccessLeaseFilter';
import { AccessLeaseView } from '../../entities/AccessLeaseView';
import { AccessRequestView } from '../../entities/AccessRequestView';
import { EndpointCategory } from '../../entities/EndpointCategory';
import { GrantDefinition } from '../../entities/GrantDefinition';
import { ReviewForm } from '../../entities/ReviewForm';
import { AccessLeaseStatus } from '../../enums/AccessLeaseStatus';
import { AccessRequestFilter } from '../../enums/AccessRequestFilter';
import { AccessScope } from '../../enums/AccessScope';
import { AccessZone } from '../../enums/AccessZone';
import { EndpointMethod } from '../../enums/EndpointMethod';
import { AiAccessAdminApiService, MulliganStatus } from '../../services/AiAccessAdminApiService';

@Component({
  selector: 'app-endpoints-overview',
  templateUrl: './endpoints-overview.component.html',
  styleUrls: ['./endpoints-overview.component.scss'],
  standalone: false
})
export class EndpointsOverviewComponent implements OnInit {
  readonly activeLeaseStatus = AccessLeaseStatus.ACTIVE;
  readonly allowedZoneValues = Object.values(AccessZone);
  readonly pendingRequestFilter = AccessRequestFilter.PENDING;
  readonly allRequestFilter = AccessRequestFilter.ALL;
  readonly searchScope = AccessScope.SEARCH_AND_MOVE;

  readonly categories: EndpointCategory[] = [
    {
      title: 'Public',
      summary: 'Readable by anyone; face-down cards are redacted and hidden zones expose counts only.',
      endpoints: [
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/state', description: 'Turn, phase, current player, version' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/players', description: 'Life, poison, commander damage, zone counts' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/battlefield', description: 'Battlefield cards of all seats' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/graveyards', description: 'Graveyards of all seats' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/command-zones', description: 'Command zones of all seats' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/exile', description: 'Exile; foretold cards appear as "Foretold"' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/lands', description: 'Lands of all seats' },
        { method: EndpointMethod.GET, path: '/availableAttackers/{playerId}', description: 'Untapped, not summoning sick creatures without Stun' }
      ]
    },
    {
      title: 'Private',
      summary: 'Needs the seat\'s X-Api-Key; only the key owner\'s own information is returned.',
      endpoints: [
        { method: EndpointMethod.GET, path: '/api/ai/v1/me/hand', description: 'Own hand' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/me/mulligan', description: 'Mulligan approval status and count' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/me/mulligan', description: 'Request approval, then draw a new hand after approval' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/me/mulligan/bottom', description: 'Submit a bottom-card choice for administrator approval' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/me/foretold-cards', description: 'Own foretold cards with identity' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/access-requests', description: 'Ask the human for a lease' },
        { method: EndpointMethod.GET, path: '/api/ai/v1/access-requests/{id}', description: 'Status of an own request' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/access-requests/{id}/cancel', description: 'Cancel an own pending request' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/leases/{leaseId}/consume', description: 'Spend a read lease once to reveal the approved cards' },
        { method: EndpointMethod.POST, path: '/api/ai/v1/leases/{leaseId}/resolve', description: 'Resolve draw or discard; library choices require separate admin review' }
      ]
    },
    {
      title: 'Hidden',
      summary: 'Other seats\' hidden information; only available through a human-approved, expiring lease.',
      endpoints: [
        { method: EndpointMethod.LEASE, path: AccessScope.HAND_VIEW, description: 'Look at an opponent\'s hand' },
        { method: EndpointMethod.LEASE, path: AccessScope.LIBRARY_TOP_N, description: 'Look at the top N cards of a library' },
        { method: EndpointMethod.LEASE, path: AccessScope.LIBRARY_SEARCH, description: 'Search a library with a filter' },
        { method: EndpointMethod.LEASE, path: `${AccessScope.DRAW} / ${AccessScope.DISCARD}`, description: 'Move cards between library, hand and graveyard' },
        { method: EndpointMethod.LEASE, path: `${AccessScope.SCRY} / ${AccessScope.SURVEIL} / ${AccessScope.SEARCH_AND_MOVE}`, description: 'Reorder or move library cards' }
      ]
    },
    {
      title: 'Additional information',
      summary: 'Derived game insights computed from public information.',
      endpoints: [
        { method: EndpointMethod.GET, path: '/api/ai/v1/game/insights', description: 'Biggest board, greatest threat, total artifacts, highest-power creature' }
      ]
    }
  ];

  pendingRequests: AccessRequestView[] = [];
  mulligans: MulliganStatus[] = [];
  historyRequests: AccessRequestView[] = [];
  leases: AccessLeaseView[] = [];
  audit: AccessAuditView[] = [];
  forms = new Map<number, ReviewForm>();
  searchTypes: { id: number; label: string }[] = [];
  searchCards = new Map<number, { id: number; label: string }[]>();
  error = '';
  leaseGameSessionId: number | null = null;
  leaseSeat: number | null = null;
  auditGameSessionId: number | null = null;
  auditTurnNumber: number | null = null;
  auditSeat: number | null = null;
  auditFrom = '';
  auditTo = '';

  constructor(private readonly api: AiAccessAdminApiService) {}

  ngOnInit(): void {
    this.reload();
    this.api.listSearchTypes().subscribe({
      next: types => this.searchTypes = types.map(type => ({ id: type.id, label: `${type.name} (${type.category})` })),
      error: error => this.fail(error)
    });
  }

  reload(): void {
    this.error = '';
    this.api.listMulligans().subscribe({ next: statuses => this.mulligans = statuses, error: error => this.fail(error) });
    this.api.listRequests(this.pendingRequestFilter).subscribe({
      next: requests => {
        this.pendingRequests = requests;
        requests.forEach(request => {
          if (!this.forms.has(request.id)) {
            this.forms.set(request.id, {
              maxAmount: request.requestedAmount,
              allowedZones: '',
              cardFilter: request.cardFilter ?? '',
              validMinutes: 10,
              maxUses: 1,
              denyReason: '',
              searchTypeIds: [],
              searchCardIds: [],
              searchEligibility: ''
            });
          }
        });
      },
      error: error => this.fail(error)
    });
    this.api.listRequests(this.allRequestFilter).subscribe({ next: requests => this.historyRequests = requests, error: error => this.fail(error) });
    this.refreshLeases();
    this.refreshAudit();
  }

  decideMulligan(seat: number, approve: boolean): void {
    this.api.decideMulligan(seat, approve).subscribe({ next: () => this.reload(), error: error => this.fail(error) });
  }

  refreshLeases(): void {
    if ((this.leaseGameSessionId !== null && !this.positiveNumber(this.leaseGameSessionId))
      || (this.leaseSeat !== null && !this.validSeat(this.leaseSeat))) {
      this.error = 'Game ID must be positive and seat must be between 1 and 4.';
      return;
    }
    const filters: AccessLeaseFilter = {
      gameSessionId: this.positiveNumber(this.leaseGameSessionId),
      seat: this.validSeat(this.leaseSeat)
    };
    this.api.listLeases(filters).subscribe({ next: leases => this.leases = leases, error: error => this.fail(error) });
  }

  refreshAudit(): void {
    const from = this.toIso(this.auditFrom);
    const to = this.toIso(this.auditTo);
    if ((this.auditFrom && !from) || (this.auditTo && !to)) {
      this.error = 'Enter a valid start and end date.';
      return;
    }
    if ((this.auditGameSessionId !== null && !this.positiveNumber(this.auditGameSessionId))
      || (this.auditTurnNumber !== null && !this.positiveNumber(this.auditTurnNumber))
      || (this.auditSeat !== null && !this.validSeat(this.auditSeat))) {
      this.error = 'Game ID and turn must be positive; seat must be between 1 and 4.';
      return;
    }
    const filters: AccessAuditFilter = {
      gameSessionId: this.positiveNumber(this.auditGameSessionId),
      turnNumber: this.positiveNumber(this.auditTurnNumber),
      seat: this.validSeat(this.auditSeat),
      from,
      to
    };
    this.api.listAudit(filters).subscribe({ next: audit => this.audit = audit, error: error => this.fail(error) });
  }

  approve(request: AccessRequestView): void {
    const form = this.forms.get(request.id);
    if (!form) {
      return;
    }
    if (request.scope === this.searchScope) {
      if (!request.searchSpec || !form.searchEligibility) {
        this.error = 'Review the search details and choose whether all cards are allowed.';
        return;
      }
      if (form.searchEligibility === 'restricted'
          && form.searchTypeIds.length === 0 && form.searchCardIds.length === 0) {
        this.error = 'Select at least one type or card for a restricted search.';
        return;
      }
      if (form.searchEligibility === 'all' && (form.searchTypeIds.length || form.searchCardIds.length)) {
        this.error = 'Clear the type and card selections before allowing all cards.';
        return;
      }
    }
    const grant: GrantDefinition = {
      scope: request.scope,
      targetSeat: request.targetSeat,
      maxAmount: form.maxAmount,
      allowedZones: request.scope === this.searchScope ? 'LIBRARY' : form.allowedZones.trim() || null,
      cardFilter: request.scope === this.searchScope ? null : form.cardFilter.trim() || null,
      validMinutes: form.validMinutes,
      maxUses: form.maxUses,
      ...(request.scope === this.searchScope
        ? { searchTypeIds: form.searchTypeIds, searchCardIds: form.searchCardIds } : {})
    };
    this.api.approve(request.id, [grant]).subscribe({ next: () => this.reload(), error: error => this.fail(error) });
  }

  loadSearchCards(request: AccessRequestView): void {
    this.api.listSearchLibrary(request.id).subscribe({
      next: cards => this.searchCards.set(request.id, cards.map(card => ({
        id: card.id, label: `${card.name} (${card.typeLine ?? 'unknown type'}, ${card.id})`
      }))),
      error: error => this.fail(error)
    });
  }

  deny(request: AccessRequestView): void {
    const reason = this.forms.get(request.id)?.denyReason ?? '';
    this.api.deny(request.id, reason).subscribe({ next: () => this.reload(), error: error => this.fail(error) });
  }

  revoke(lease: AccessLeaseView): void {
    this.api.revokeLease(lease.id).subscribe({ next: () => this.reload(), error: error => this.fail(error) });
  }

  private fail(error: { error?: { message?: string }; message?: string }): void {
    this.error = error?.error?.message || error?.message || 'The request failed.';
  }

  private positiveNumber(value: number | null): number | undefined {
    return value !== null && Number.isInteger(value) && value > 0 ? value : undefined;
  }

  private validSeat(value: number | null): number | undefined {
    return value !== null && Number.isInteger(value) && value >= 1 && value <= 4 ? value : undefined;
  }

  private toIso(value: string): string | undefined {
    if (!value) {
      return undefined;
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? undefined : date.toISOString();
  }
}
