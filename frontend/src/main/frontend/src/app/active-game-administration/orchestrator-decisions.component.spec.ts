import { SimpleChange } from '@angular/core';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { ActiveGameAdministrationApiService, OrchestratorDecision } from '../../services/ActiveGameAdministrationApiService';
import { OrchestratorDecisionsComponent } from './orchestrator-decisions.component';
import { ActiveGameAdministrationModule } from './active-game-administration.module';

describe('OrchestratorDecisionsComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let component: OrchestratorDecisionsComponent;
  const pending: OrchestratorDecision = {
    id: 1, gameSessionId: 7, playerSeat: 2, decisionType: 'CARD_TRIGGER',
    decisionReason: 'Choose a land', status: 'PENDING', createdAt: '', expiresAt: null, messageQueueItemId: null
  };

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listDecisions', 'createDecision', 'routeDecision', 'resolveDecision']);
    api.listDecisions.and.returnValue(of([pending]));
    component = new OrchestratorDecisionsComponent(api);
    component.slotKey = 'save-a';
    component.aiSeats = [{ seat: 2, human: false }];
  });

  it('creates a decision for the displayed save without automatically routing it', () => {
    api.createDecision.and.returnValue(of({ decisionId: 1 }));
    component.playerSeat = 2;
    component.reason = 'Choose a land';
    component.create();
    expect(api.createDecision).toHaveBeenCalledOnceWith('save-a', 2, 'ADMIN_REQUEST', 'Choose a land');
    expect(api.routeDecision).not.toHaveBeenCalled();
    expect(component.status).toContain('Route');
  });

  it('preserves the request when creation fails', () => {
    api.createDecision.and.returnValue(throwError(() => new Error('offline')));
    component.playerSeat = 2;
    component.reason = 'Choose a land';
    component.create();
    expect(component.reason).toBe('Choose a land');
    expect(component.error).toContain('Could not create');
  });

  it('records only completed non-action responses and requires a reason to reject', () => {
    api.resolveDecision.and.returnValue(of(undefined));
    const waiting = { ...pending, status: 'WAITING' as const, messageQueueItemId: 4 };
    component.resolve(waiting, 'APPROVED');
    component.resolve(pending, 'REJECTED');
    expect(api.resolveDecision).not.toHaveBeenCalled();
    component.queue = { slotKey: 'save-a', currentTurn: 1, items: [{
      id: 4, senderSeat: 2, kind: 'MOVE', move: { cards: [], comment: 'Plains' }, decision: null,
      acknowledged: false, status: 'COMPLETED', createdAt: '', replies: [], turnNumber: 1
    }] };
    expect(component.canRecordChoice({ ...waiting, decisionType: 'PLAYER_ACTION' })).toBeFalse();
    component.resolve(waiting, 'APPROVED');
    expect(api.resolveDecision).toHaveBeenCalledOnceWith(1, 'APPROVED', null);
    expect(component.status).toContain('no game action');
  });

  it('discards stale decision listings when the active save changes', fakeAsync(() => {
    const oldRequest = new Subject<OrchestratorDecision[]>();
    api.listDecisions.and.returnValues(oldRequest, of([]));
    component.ngOnInit();
    tick(0);
    component.slotKey = 'save-b';
    component.ngOnChanges({ slotKey: new SimpleChange('save-a', 'save-b', false) });
    oldRequest.next([pending]);
    expect(component.decisions).toEqual([]);
    expect(api.listDecisions).toHaveBeenCalledWith('save-b');
    component.ngOnDestroy();
  }));

  it('renders a pending decision and routes it explicitly', fakeAsync(() => {
    api.routeDecision.and.returnValue(of(undefined));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api }]
    });
    const fixture = TestBed.createComponent(OrchestratorDecisionsComponent);
    fixture.componentInstance.slotKey = 'save-a';
    fixture.componentInstance.aiSeats = [{ seat: 2, human: false }];
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Choose a land');
    const route = Array.from(element.querySelectorAll('button'))
      .find(button => button.textContent?.includes('Route to AI'));
    expect(route).toBeDefined();
    route?.click();
    expect(api.routeDecision).toHaveBeenCalledOnceWith(1);
    fixture.destroy();
  }));
});
