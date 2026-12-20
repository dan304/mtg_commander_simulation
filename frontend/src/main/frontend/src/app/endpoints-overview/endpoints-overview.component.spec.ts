import { of } from 'rxjs';
import { AccessRequestView } from '../../entities/AccessRequestView';
import { AccessRequestStatus } from '../../enums/AccessRequestStatus';
import { AccessScope } from '../../enums/AccessScope';
import { AiAccessAdminApiService } from '../../services/AiAccessAdminApiService';
import { EndpointsOverviewComponent } from './endpoints-overview.component';

describe('EndpointsOverviewComponent search review', () => {
  let api: jasmine.SpyObj<AiAccessAdminApiService>;
  let component: EndpointsOverviewComponent;
  const request: AccessRequestView = {
    id: 8, requesterSeat: 1, targetSeat: 2, scope: AccessScope.SEARCH_AND_MOVE,
    sourceCardName: 'Example', reason: 'Search', requestedAmount: 2, cardFilter: null,
    status: AccessRequestStatus.PENDING, turnNumber: 1, createdAt: '', expiresAt: '',
    decidedAt: null, decisionReason: null,
    searchSpec: { mode: 'SECTION', textFilter: '', types: [], searchFirstHalf: true,
      destination: 'HAND', reveal: false, shuffle: true, tapped: false }
  };

  beforeEach(() => {
    api = jasmine.createSpyObj('api', [
      'listMulligans', 'listRequests', 'listLeases', 'listAudit', 'listSearchTypes', 'approve'
    ]);
    api.listMulligans.and.returnValue(of([]));
    api.listRequests.and.returnValue(of([request]));
    api.listLeases.and.returnValue(of([]));
    api.listAudit.and.returnValue(of([]));
    api.listSearchTypes.and.returnValue(of([]));
    api.approve.and.returnValue(of([]));
    component = new EndpointsOverviewComponent(api);
    component.ngOnInit();
  });

  it('requires an explicit eligibility decision and submits selected type and card IDs', () => {
    component.approve(request);
    expect(api.approve).not.toHaveBeenCalled();
    const form = component.forms.get(request.id)!;
    form.searchEligibility = 'restricted';
    component.approve(request);
    expect(api.approve).not.toHaveBeenCalled();
    form.searchTypeIds = [3, 4];
    form.searchCardIds = [17];
    component.approve(request);
    expect(api.approve).toHaveBeenCalledOnceWith(8, [jasmine.objectContaining({
      searchTypeIds: [3, 4], searchCardIds: [17], allowedZones: 'LIBRARY', cardFilter: null
    })]);
  });

  it('submits empty restrictions only when all cards are explicitly allowed', () => {
    const form = component.forms.get(request.id)!;
    form.searchEligibility = 'all';
    component.approve(request);
    expect(api.approve).toHaveBeenCalledOnceWith(8, [jasmine.objectContaining({
      searchTypeIds: [], searchCardIds: []
    })]);
  });
});
