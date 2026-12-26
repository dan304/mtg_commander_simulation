import { HttpErrorResponse } from '@angular/common/http';
import { of, Subject, throwError } from 'rxjs';
import { MessageService } from 'primeng/api';
import { ActiveGameAdministrationApiService, GameMessage } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AdminAuthService } from '../../services/AdminAuthService';
import { SharedService } from '../shared.service';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';
import { ActiveSessionService, ActiveSessionState } from '../../services/ActiveSessionService';

describe('ActiveGameAdministrationComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let seats: jasmine.SpyObj<PlayerSeatApiService>;
  let adminAuth: jasmine.SpyObj<AdminAuthService>;
  let messageService: jasmine.SpyObj<MessageService>;
  let sharedService: jasmine.SpyObj<SharedService>;
  let component: ActiveGameAdministrationComponent;
  let sessionChanges: Subject<ActiveSessionState>;
  const response: GameMessage = {
    id: 1, gameSessionId: 1, text: 'Message', sender: 'ADMIN', recipient: 'PLAYER_2',
    recipientPlayerId: 2, sentAt: '', status: 'SENT', parentId: null, aiResponseStatus: 'PENDING'
  };

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listTemplates', 'getActiveGame', 'sendTextMessage']);
    seats = jasmine.createSpyObj('seats', ['listSeats']);
    adminAuth = jasmine.createSpyObj('adminAuth', ['checkAuth'], { isAdminAuthenticated$: of(true), isAdminAuthenticated: true });
    messageService = jasmine.createSpyObj('messageService', ['add']);
    seats.listSeats.and.returnValue(of([{ seat: 1, human: true }, { seat: 2, human: false }]));
    api.listTemplates.and.returnValue(of([{ id: 1, title: 'Draw', content: 'Player {player}, draw.' }]));
    api.getActiveGame.and.returnValue(of({
      slotKey: 'save', turnNumber: 1, currentPhase: 'UPKEEP', currentPlayerId: 2, version: 3
    }));
    sharedService = jasmine.createSpyObj('sharedService', ['getSaveSlots', 'deleteSaveSlot']);
    sharedService.getSaveSlots.and.returnValue(of([]));
    sessionChanges = new Subject<ActiveSessionState>();
    component = new ActiveGameAdministrationComponent(api, seats, adminAuth, messageService, sharedService,
      { changes: sessionChanges } as ActiveSessionService);
    component.ngOnInit();
  });

  it('loads templates and AI seats, then copies the selected template into the draft', () => {
    expect(component.aiSeats).toEqual([{ seat: 2, human: false }]);
    component.selectedTemplateId = 1;
    component.selectTemplate();
    expect(component.message).toBe('Player {player}, draw.');
    component.message = 'Edited draft';
    expect(component.templates[0].content).toBe('Player {player}, draw.');
  });

  it('posts the edited message and reports an error without losing the draft', () => {
    component.targetSeat = 2;
    component.message = 'Edited draft';
    api.sendTextMessage.and.returnValue(throwError(() => new HttpErrorResponse({ status: 404 })));
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledOnceWith('save', 2, 'Edited draft', null);
    expect(component.sendError).toContain('Could not send');
    expect(component.message).toBe('Edited draft');
    expect(component.sending).toBeFalse();
  });

  it('prevents duplicate submissions while accepting new messages after the request completes', () => {
    const request = new Subject<GameMessage>();
    api.sendTextMessage.and.returnValues(request, of(response));
    component.queueComponent = jasmine.createSpyObj('queue', ['refresh']);
    component.targetSeat = 2;
    component.message = 'First';
    component.send();
    expect(component.sending).toBeTrue();
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledTimes(1);
    request.next(response);
    request.complete();
    expect(component.sending).toBeFalse();
    expect(component.message).toBe('');
    expect(component.sendStatus).toContain('accepted');
    expect(component.queueComponent!.refresh).toHaveBeenCalledTimes(1);
    component.message = 'Second';
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledTimes(2);
    expect(api.sendTextMessage).toHaveBeenCalledWith('save', 2, 'Second', null);
    expect(component.queueComponent!.refresh).toHaveBeenCalledTimes(2);
  });

  it('preserves edits made during an accepted request', () => {
    const request = new Subject<GameMessage>();
    api.sendTextMessage.and.returnValue(request);
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'New draft';
    request.next(response);
    request.complete();
    expect(component.message).toBe('New draft');
    expect(component.sending).toBeFalse();
  });

  it('preserves a draft edited back to its original value while sending', () => {
    const request = new Subject<GameMessage>();
    api.sendTextMessage.and.returnValue(request);
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'Edited';
    component.markDraftEdited();
    component.message = 'Original';
    component.markDraftEdited();
    request.next(response);
    request.complete();
    expect(component.message).toBe('Original');
  });

  it('preserves edits made during a failed request and permits retry', () => {
    const request = new Subject<GameMessage>();
    api.sendTextMessage.and.returnValues(request, of(response));
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'New draft';
    request.error(new Error('offline'));
    expect(component.message).toBe('New draft');
    expect(component.sendError).toContain('offline');
    expect(component.sending).toBeFalse();
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledWith('save', 2, 'New draft', null);
  });

  it('sends messages to human seats and rejects empty messages', () => {
    api.sendTextMessage.and.returnValue(of(response));
    component.targetSeat = 1;
    component.message = 'Hello';
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledOnceWith('save', 1, 'Hello', null);
    component.targetSeat = 2;
    component.message = '  ';
    component.send();
    expect(api.sendTextMessage).toHaveBeenCalledTimes(1);
  });

  it('keeps the draft if no active game is loaded', () => {
    component.game = null;
    component.targetSeat = 2;
    component.message = 'Draft';
    component.send();
    expect(api.sendTextMessage).not.toHaveBeenCalled();
    expect(component.message).toBe('Draft');
    expect(component.sendError).toContain('active game');
  });

  it('keeps the draft when the loaded game changes before a send completes', () => {
    const request = new Subject<GameMessage>();
    api.sendTextMessage.and.returnValue(request);
    component.targetSeat = 2;
    component.message = 'Draft';
    component.send();
    component.game = { ...component.game!, slotKey: 'another-save' };
    request.next(response);
    request.complete();
    expect(component.message).toBe('Draft');
  });

  it('reports an immediately failed AI delivery without sending the message again', () => {
    api.sendTextMessage.and.returnValue(of({ ...response, aiResponseStatus: 'FAILED' }));
    component.targetSeat = 2;
    component.message = 'Draft';
    component.send();
    expect(component.message).toBe('');
    expect(component.sendStatus).toContain('Retry');
    expect(api.sendTextMessage).toHaveBeenCalledTimes(1);
  });
});
