import { HttpErrorResponse } from '@angular/common/http';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { AiAdminQueue, AiQueueItem } from '../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { AiAccessAdminApiService } from '../../services/AiAccessAdminApiService';
import { AccessScope } from '../../enums/AccessScope';
import { AccessRequestStatus } from '../../enums/AccessRequestStatus';
import { AiMessageQueueComponent } from './ai-message-queue.component';
import { ActiveGameAdministrationModule } from './active-game-administration.module';

describe('AiMessageQueueComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let accessApi: jasmine.SpyObj<AiAccessAdminApiService>;
  let component: AiMessageQueueComponent;
  let item: AiQueueItem;

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listQueue', 'acknowledgeQueueItem', 'replyToQueueItem', 'deleteAllQueueItems']);
    accessApi = jasmine.createSpyObj('accessApi', ['decideFromQueue']);
    item = {
      id: 8, senderSeat: 2, kind: 'DECISION', move: null,
      decision: { choice: 'TreasureToken', reasoning: 'Need mana' },
      acknowledged: false, status: 'COMPLETED', createdAt: '2026-01-01T00:00:00Z', replies: [], turnNumber: 1
    };
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [item] }));
    component = new AiMessageQueueComponent(api, accessApi);
    component.aiSeats = [{ seat: 2, human: false }, { seat: 3, human: false }];
  });

  it('acknowledges outstanding messages and refreshes the queue', fakeAsync(() => {
    api.acknowledgeQueueItem.and.returnValue(of(undefined));
    component.ngOnInit();
    tick(0);
    component.acknowledge(item);
    expect(api.acknowledgeQueueItem).toHaveBeenCalledOnceWith(8);
    expect(item.acknowledged).toBeTrue();
    component.ngOnDestroy();
  }));

  it('saves a reply for selected seats and marks it acknowledged only on success', fakeAsync(() => {
    const reply = { id: 5, recipientSeats: [2, 3], message: 'Noted', createdAt: '2026-01-01T00:00:00Z' };
    api.replyToQueueItem.and.returnValue(of(reply));
    component.ngOnInit();
    tick(0);
    component.draft(item).message = 'Noted';
    component.draft(item).recipients.push(3);
    component.saveReply(item);
    expect(api.replyToQueueItem).toHaveBeenCalledOnceWith(8, [2, 3], 'Noted');
    expect(item.replies).toContain(reply);
    expect(item.acknowledged).toBeTrue();
    component.ngOnDestroy();
  }));

  it('retains the draft and outstanding status when saving a reply fails', fakeAsync(() => {
    api.replyToQueueItem.and.returnValue(throwError(() => new Error('offline')));
    component.ngOnInit();
    tick(0);
    component.draft(item).message = 'Noted';
    component.saveReply(item);
    expect(component.draft(item).message).toBe('Noted');
    expect(item.acknowledged).toBeFalse();
    expect(component.errors[8]).toContain('Could not save');
    component.ngOnDestroy();
  }));

  it('stops automatic retries on load errors and resumes when refreshed', fakeAsync(() => {
    api.listQueue.and.returnValue(throwError(() => new Error('offline')));
    component.ngOnInit();
    tick(0);
    tick(30000);
    expect(api.listQueue).toHaveBeenCalledTimes(1);
    const queue: AiAdminQueue = { slotKey: 'save-a', currentTurn: 1, items: [item] };
    api.listQueue.and.returnValue(of(queue));
    component.refresh();
    expect(component.queue).toEqual(queue);
    expect(component.loadError).toBe('');
    component.ngOnDestroy();
  }));

  it('refreshes after a submission even if an earlier queue request is in flight', fakeAsync(() => {
    const oldRequest = new Subject<AiAdminQueue>();
    const latestQueue: AiAdminQueue = { slotKey: 'save-a', currentTurn: 1, items: [item] };
    api.listQueue.and.returnValues(oldRequest, of(latestQueue));
    component.ngOnInit();
    tick(0);
    component.refresh();
    oldRequest.next({ slotKey: 'stale', currentTurn: 1, items: [] });
    expect(api.listQueue).toHaveBeenCalledTimes(2);
    expect(component.queue).toEqual(latestQueue);
    component.ngOnDestroy();
  }));

  it('refreshes the queue after confirmed deletion', fakeAsync(() => {
    spyOn(window, 'confirm').and.returnValue(true);
    api.deleteAllQueueItems.and.returnValue(of(undefined));
    component.ngOnInit();
    tick(0);
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [] }));
    component.confirmDeleteAll();
    expect(api.deleteAllQueueItems).toHaveBeenCalledTimes(1);
    expect(component.queue?.items).toEqual([]);
    component.ngOnDestroy();
  }));

  it('shows and logs the actual failure when deletion is unsupported', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    const error = new HttpErrorResponse({ status: 405 });
    spyOn(console, 'error');
    api.deleteAllQueueItems.and.returnValue(throwError(() => error));
    component.confirmDeleteAll();
    expect(component.deleteError).toContain('Restart the backend');
    expect(console.error).toHaveBeenCalledWith('Could not delete queue messages.', error);
  });

  it('renders pending and failed messages with useful failure details', fakeAsync(() => {
    const pending: AiQueueItem = {
      ...item, id: 9, kind: 'MOVE', decision: null, status: 'PENDING',
      move: { cards: [], comment: 'Please play' }
    };
    const failed: AiQueueItem = {
      ...pending, id: 10, status: 'FAILED', errorMessage: 'Model unavailable'
    };
    const failedWithoutError: AiQueueItem = {
      ...pending, id: 11, status: 'FAILED', errorMessage: null
    };
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [pending, failed, failedWithoutError] }));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: AiAccessAdminApiService, useValue: accessApi }]
    });
    const fixture = TestBed.createComponent(AiMessageQueueComponent);
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const messages = fixture.nativeElement.querySelectorAll('.message') as NodeListOf<HTMLElement>;
    expect(messages[0].textContent).toContain('Waiting for AI response');
    expect(messages[0].textContent).toContain('Please play');
    expect(messages[0].querySelector<HTMLButtonElement>('.status-button')!.disabled).toBeTrue();
    expect(messages[0].querySelector('details')).toBeNull();
    expect(messages[1].textContent).toContain('Model unavailable');
    expect(messages[1].textContent).toContain('send the message again');
    expect(messages[2].textContent).toContain('AI response failed');
    expect(messages[2].textContent).toContain('send the message again');
    fixture.destroy();
  }));

  it('renders the decision, acknowledgment control and saved reply thread', fakeAsync(() => {
    api.acknowledgeQueueItem.and.returnValue(of(undefined));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: AiAccessAdminApiService, useValue: accessApi }]
    });
    const fixture = TestBed.createComponent(AiMessageQueueComponent);
    fixture.componentInstance.aiSeats = [{ seat: 2, human: false }];
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const element: HTMLElement = fixture.nativeElement;
    expect(element.textContent).toContain('TreasureToken');
    expect(element.querySelector('.fa-triangle-exclamation')).not.toBeNull();
    const acknowledge = element.querySelector<HTMLButtonElement>('.status-button');
    expect(acknowledge).not.toBeNull();
    acknowledge?.click();
    fixture.detectChanges();
    expect(element.querySelector('.fa-circle-check')).not.toBeNull();
    item.replies.push({ id: 1, recipientSeats: [2], message: 'Noted', createdAt: item.createdAt });
    fixture.detectChanges();
    expect(element.querySelector('.reply')?.textContent).toContain('Noted');
    fixture.destroy();
  }));

  it('only submits a selected access decision when the send button is used', fakeAsync(() => {
    const request: AiQueueItem = {
      ...item, id: 21, kind: 'ACCESS_REQUEST', decision: null, accessRequest: {
        id: 31, targetSeat: 2, scope: AccessScope.DRAW, sourceCardName: 'Card', reason: 'Draw',
        requestedAmount: 6, cardFilter: null, status: AccessRequestStatus.PENDING,
        turnNumber: 1, expiresAt: '2027-01-01T00:00:00Z', decisionReason: null
      }
    };
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [request] }));
    accessApi.decideFromQueue.and.returnValue(of(undefined));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: AiAccessAdminApiService, useValue: accessApi }]
    });
    const fixture = TestBed.createComponent(AiMessageQueueComponent);
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const message = fixture.nativeElement.querySelector('.access-request') as HTMLElement;
    expect(message.textContent).toContain('requested amount 6');
    message.querySelector<HTMLButtonElement>('.allow')!.click();
    fixture.componentInstance.accessDraft(request).amount = 3;
    fixture.detectChanges();
    expect(accessApi.decideFromQueue).not.toHaveBeenCalled();
    message.querySelector<HTMLButtonElement>('.send-access')!.click();
    expect(accessApi.decideFromQueue).toHaveBeenCalledOnceWith(31, true, 3, '');
    fixture.destroy();
  }));

  it('rejects invalid quantities and retains failed denial drafts', () => {
    const request: AiQueueItem = {
      ...item, id: 21, kind: 'ACCESS_REQUEST', accessRequest: {
        id: 31, targetSeat: 2, scope: AccessScope.DRAW, sourceCardName: 'Card', reason: 'Draw',
        requestedAmount: 6, cardFilter: null, status: AccessRequestStatus.PENDING,
        turnNumber: 1, expiresAt: '2027-01-01T00:00:00Z', decisionReason: null
      }
    };
    component.chooseAccess(request, 'allow');
    component.accessDraft(request).amount = 100;
    component.submitAccess(request);
    expect(accessApi.decideFromQueue).not.toHaveBeenCalled();
    expect(component.errors[21]).toContain('1 and 99');
    component.chooseAccess(request, 'deny');
    component.accessDraft(request).reason = 'Not permitted';
    accessApi.decideFromQueue.and.returnValue(throwError(() => new Error('offline')));
    component.submitAccess(request);
    expect(accessApi.decideFromQueue).toHaveBeenCalledOnceWith(31, false, null, 'Not permitted');
    expect(component.accessDraft(request).reason).toBe('Not permitted');
    expect(component.errors[21]).toContain('Could not submit');
  });
});
