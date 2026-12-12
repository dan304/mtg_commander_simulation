import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { AiAdminQueue, AiQueueItem } from '../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { AiMessageQueueComponent } from './ai-message-queue.component';
import { ActiveGameAdministrationModule } from './active-game-administration.module';

describe('AiMessageQueueComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let component: AiMessageQueueComponent;
  let item: AiQueueItem;

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listQueue', 'acknowledgeQueueItem', 'replyToQueueItem']);
    item = {
      id: 8, senderSeat: 2, kind: 'DECISION', move: null,
      decision: { choice: 'TreasureToken', reasoning: 'Need mana' },
      acknowledged: false, status: 'COMPLETED', createdAt: '2026-01-01T00:00:00Z', replies: []
    };
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', items: [item] }));
    component = new AiMessageQueueComponent(api);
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
    const queue: AiAdminQueue = { slotKey: 'save-a', items: [item] };
    api.listQueue.and.returnValue(of(queue));
    component.refresh();
    expect(component.queue).toEqual(queue);
    expect(component.loadError).toBe('');
    component.ngOnDestroy();
  }));

  it('refreshes after a submission even if an earlier queue request is in flight', fakeAsync(() => {
    const oldRequest = new Subject<AiAdminQueue>();
    const latestQueue: AiAdminQueue = { slotKey: 'save-a', items: [item] };
    api.listQueue.and.returnValues(oldRequest, of(latestQueue));
    component.ngOnInit();
    tick(0);
    component.refresh();
    oldRequest.next({ slotKey: 'stale', items: [] });
    expect(api.listQueue).toHaveBeenCalledTimes(2);
    expect(component.queue).toEqual(latestQueue);
    component.ngOnDestroy();
  }));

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
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', items: [pending, failed, failedWithoutError] }));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api }]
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
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api }]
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
});
