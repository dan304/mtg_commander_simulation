import { HttpErrorResponse } from '@angular/common/http';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { AiAdminQueue, AiQueueItem } from '../../../entities/AiAdminQueue';
import { ActiveGameAdministrationApiService, GameMessage } from '../../../services/ActiveGameAdministrationApiService';
import { AiAccessAdminApiService } from '../../../services/AiAccessAdminApiService';
import { AccessScope } from '../../../enums/AccessScope';
import { AccessRequestStatus } from '../../../enums/AccessRequestStatus';
import { AiMessageQueueComponent } from './ai-message-queue.component';
import { ActiveGameAdministrationModule } from '../active-game-administration.module';
import { ActiveSessionService, ActiveSessionState } from '../../../services/ActiveSessionService';
import { DiscardDecisionApiService } from '../../../services/DiscardDecisionApiService';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { SearchActionApiService, SearchReview } from '../../../services/SearchActionApiService';
import { LifeActionApiService, LifeReview } from '../../../services/LifeActionApiService';
import { CounterActionApiService, CounterReview } from '../../../services/CounterActionApiService';
import { MessageService } from 'primeng/api';

describe('AiMessageQueueComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let accessApi: jasmine.SpyObj<AiAccessAdminApiService>;
  let component: AiMessageQueueComponent;
  let item: AiQueueItem;
  let sessionChanges: Subject<ActiveSessionState>;
  let searches: jasmine.SpyObj<SearchActionApiService>;
  let life: jasmine.SpyObj<LifeActionApiService>;
  let counters: jasmine.SpyObj<CounterActionApiService>;

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listQueue', 'listTextMessages', 'sendTextMessage', 'retryTextMessage',
      'acknowledgeQueueItem', 'replyToQueueItem', 'deleteAllQueueItems']);
    accessApi = jasmine.createSpyObj('accessApi', ['decideFromQueue']);
    item = {
      id: 8, senderSeat: 2, kind: 'DECISION', move: null,
      decision: { choice: 'TreasureToken', reasoning: 'Need mana' },
      acknowledged: false, status: 'COMPLETED', createdAt: '2026-01-01T00:00:00Z', replies: [], turnNumber: 1
    };
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [item] }));
    api.listTextMessages.and.returnValue(of({ slotKey: 'save-a', messages: [] }));
    sessionChanges = new Subject<ActiveSessionState>();
    searches = jasmine.createSpyObj<SearchActionApiService>('searches', ['reviews', 'review']);
    searches.reviews.and.returnValue(of([]));
    life = jasmine.createSpyObj<LifeActionApiService>('life', ['reviews', 'review']);
    life.reviews.and.returnValue(of([]));
    counters = jasmine.createSpyObj<CounterActionApiService>('counters', ['reviews', 'review']);
    counters.reviews.and.returnValue(of([]));
    component = new AiMessageQueueComponent(api, accessApi, { changes: sessionChanges } as ActiveSessionService,
      searches, life, counters);
    TestBed.configureTestingModule({
      providers: [
        MessageService,
        { provide: SearchActionApiService, useValue: searches },
        { provide: LifeActionApiService, useValue: life },
        { provide: CounterActionApiService, useValue: counters },
        { provide: ActiveSessionService, useValue: { changes: sessionChanges } },
        { provide: DiscardDecisionApiService,
          useValue: { pending: () => of([]), handLimit: () => of({ maximum: 7 }), seats: () => of([1, 2, 3, 4]) } },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: true, isAdminAuthenticated$: of(true) } },
        { provide: PlayerControlService, useValue: { canUseSeat: () => true } }
      ]
    });
    component.aiSeats = [{ seat: 2, human: false }, { seat: 3, human: false }];
  });

  it('reviews a shared life request without using the legacy queue', fakeAsync(() => {
    const review: LifeReview = {
      action: {
        id: 12, seat: 1, amount: 3, direction: 'LOSS', version: 1, state: 'PROPOSED',
        mayChange: false, lifeTotal: null, result: null, messageId: 7, leaseId: null
      },
      source: 'Effect', reason: 'Pay life', expiresAt: '2027-01-01T00:00:00Z'
    };
    life.reviews.and.returnValue(of([review]));
    life.review.and.returnValue(of(undefined));
    component.ngOnInit();
    tick(0);
    expect(component.lifeReviews).toEqual([review]);
    component.reviewLife(review, true);
    expect(life.review).toHaveBeenCalledOnceWith('save-a', review.action, true, '');
    expect(accessApi.decideFromQueue).not.toHaveBeenCalled();
    component.ngOnDestroy();
  }));

  it('requires a reason before asking for a counter request to be tried again', fakeAsync(() => {
    const review = { action: { id: 5, seat: 1, state: 'PROPOSED', version: 1 } } as CounterReview;
    counters.review.and.returnValue(of(undefined));
    component.ngOnInit();
    tick(0);

    component.reviewCounter(review, false, true);
    expect(counters.review).not.toHaveBeenCalled();

    component.counterReasons[review.action.id] = 'Too many';
    component.reviewCounter(review, false, true);
    expect(counters.review).toHaveBeenCalledOnceWith('save-a', review.action, false, 'Too many', true);
    component.ngOnDestroy();
  }));

  it('keeps spoiler-marked card names in a revealable segment', () => {
    expect(component.messageSegments('Drew a card: ||Hidden name||.')).toEqual([
      { text: 'Drew a card: ', spoiler: false },
      { text: 'Hidden name', spoiler: true },
      { text: '.', spoiler: false }
    ]);
  });

  it('loads and approves shared search selections without legacy access decisions', fakeAsync(() => {
    const review: SearchReview = {
      action: {
        id: 12, slotKey: 'save-a', seat: 2, amount: 1, version: 3, state: 'RESPONDED', stale: false,
        options: { mode: 'ALL', textFilter: '', types: [], searchFirstHalf: true,
          destination: 'HAND', reveal: false, shuffle: false, tapped: false },
        primary: [], fallback: [], selectedCards: [], fallbackCandidateIds: [], fallbackLimit: 0, selected: []
      },
      requestId: 3, leaseId: 4, messageId: 5, responseMessageId: 6,
      sourceCardName: 'Search source', reason: 'Find a card', expiresAt: null, library: []
    };
    searches.reviews.and.returnValue(of([review]));
    searches.review.and.returnValue(of(null));
    component.ngOnInit();
    tick(0);
    expect(component.searchReviews).toEqual([review]);
    component.reviewSearch(review, 'APPROVE');
    expect(searches.review).toHaveBeenCalledOnceWith(review, 'APPROVE', '', 1, 10, []);
    expect(accessApi.decideFromQueue).not.toHaveBeenCalled();
    component.ngOnDestroy();
  }));

  it('cancels old same-slot responses and clears drafts immediately on a session change', fakeAsync(() => {
    const oldQueue = new Subject<AiAdminQueue>();
    api.listQueue.and.returnValue(oldQueue);
    component.ngOnInit();
    tick(0);
    component.newText = 'Old draft';
    component.textDrafts[5] = 'Old reply';
    api.listQueue.and.returnValue(of({ slotKey: 'save-a', currentTurn: 1, items: [] }));
    sessionChanges.next({ slotKey: 'save-a', interactionKey: '2:1', connected: true });
    oldQueue.next({ slotKey: 'save-a', currentTurn: 1, items: [item] });
    expect(component.queue?.items).toEqual([]);
    expect(component.newText).toBe('');
    expect(component.textDrafts).toEqual({});
    sessionChanges.next({ slotKey: null, interactionKey: null, connected: false });
    expect(component.queue).toBeNull();
    expect(component.threads).toEqual([]);
    expect(component.loadError).toContain('disconnected');
    component.ngOnDestroy();
  }));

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

  it('groups direct replies with their topic and sends replies to the selected parent', fakeAsync(() => {
    const root: GameMessage = {
      id: 1, gameSessionId: 1, text: 'Topic', sender: 'ADMIN', recipient: 'PLAYER_2',
      recipientPlayerId: 2, sentAt: '', status: 'ANSWERED', parentId: null
    };
    const reply: GameMessage = {
      ...root, id: 2, text: 'Answer', sender: 'PLAYER_2', recipient: 'ADMIN',
      recipientPlayerId: null, parentId: 1
    };
    const other = { ...root, id: 3, text: 'Other topic', parentId: null };
    api.listTextMessages.and.returnValue(of({ slotKey: 'save-a', messages: [root, reply, other] }));
    api.sendTextMessage.and.returnValue(of(root));
    component.ngOnInit();
    tick(0);
    expect(component.threads).toEqual([[other], [root, reply]]);
    component.sendText(2, 'Follow-up', 2);
    expect(api.sendTextMessage).toHaveBeenCalledOnceWith('save-a', 2, 'Follow-up', 2);
    component.ngOnDestroy();
  }));

  it('renders each reply at the same width, narrower than the thread root', fakeAsync(() => {
    const root: GameMessage = {
      id: 1, gameSessionId: 1, text: 'Topic', sender: 'ADMIN', recipient: 'PLAYER_2',
      recipientPlayerId: 2, sentAt: '', status: 'ANSWERED', parentId: null
    };
    const reply: GameMessage = {
      ...root, id: 2, sender: 'PLAYER_2', recipient: 'ADMIN', recipientPlayerId: null, parentId: 1
    };
    const followUp: GameMessage = { ...root, id: 3, parentId: 2 };
    api.listTextMessages.and.returnValue(of({ slotKey: 'save-a', messages: [root, reply, followUp] }));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: AiAccessAdminApiService, useValue: accessApi }]
    });
    const fixture = TestBed.createComponent(AiMessageQueueComponent);
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const start = fixture.nativeElement.querySelector('.text-thread-root') as HTMLElement;
    const responses = fixture.nativeElement.querySelectorAll('.text-thread-reply') as NodeListOf<HTMLElement>;
    expect(responses.length).toBe(2);
    const startWidth = start.getBoundingClientRect().width;
    const firstWidth = responses[0].getBoundingClientRect().width;
    expect(startWidth).toBeGreaterThan(0);
    expect(firstWidth).toBeLessThan(startWidth);
    expect(responses[1].getBoundingClientRect().width).toBeCloseTo(firstWidth, 2);
    fixture.destroy();
  }));

  it('shows a failed AI response and retries its original message', fakeAsync(() => {
    const failed: GameMessage = {
      id: 1, gameSessionId: 1, text: 'Topic', sender: 'ADMIN', recipient: 'PLAYER_2',
      recipientPlayerId: 2, sentAt: '', status: 'SENT', parentId: null,
      aiResponseStatus: 'FAILED', aiResponseError: 'Ollama unavailable'
    };
    api.listTextMessages.and.returnValue(of({ slotKey: 'save-a', messages: [failed] }));
    api.retryTextMessage.and.returnValue(of({ ...failed, aiResponseStatus: 'PENDING' }));
    TestBed.configureTestingModule({
      imports: [ActiveGameAdministrationModule],
      providers: [{ provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: AiAccessAdminApiService, useValue: accessApi }]
    });
    const fixture = TestBed.createComponent(AiMessageQueueComponent);
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    const message = fixture.nativeElement.querySelector('.text-thread-root') as HTMLElement;
    expect(message.textContent).toContain('Ollama unavailable');
    message.querySelector<HTMLButtonElement>('button')!.click();
    expect(api.retryTextMessage).toHaveBeenCalledOnceWith('save-a', 1);
    fixture.destroy();
  }));

  it('rejects mismatched game loads and clears drafts after changing games', fakeAsync(() => {
    component.ngOnInit();
    tick(0);
    component.newText = 'Old draft';
    component.textDrafts[1] = 'Old reply';
    api.listTextMessages.and.returnValue(of({ slotKey: 'save-b', messages: [] }));
    component.refresh();
    expect(component.queue).toBeNull();
    expect(component.loadError).toContain('active game changed');
    api.listQueue.and.returnValue(of({ slotKey: 'save-b', currentTurn: 1, items: [] }));
    component.refresh();
    expect(component.newText).toBe('');
    expect(component.textDrafts).toEqual({});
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
