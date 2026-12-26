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
    api = jasmine.createSpyObj('api', ['listTemplates', 'getActiveGame', 'sendTextMessage', 'getFloatingMana',
      'addFloatingMana', 'setFloatingManaExpires']);
    api.getFloatingMana.and.returnValue(of({
      slotKey: 'save', interactionKey: '1:0', gameVersion: 3, pools: { 1: {}, 2: {} },
      floatingManaExpires: { 1: true, 2: true }, messageId: null
    }));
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

  it('adds floating mana to human and AI seats without requesting a response', () => {
    component.activeInteractionKey = '1:0';
    component.queueComponent = jasmine.createSpyObj('queue', ['refresh']);
    api.addFloatingMana.and.returnValue(of({
      slotKey: 'save', interactionKey: '1:0', gameVersion: 4, pools: { 1: {}, 2: { U: 2, C: 1 } },
      floatingManaExpires: { 1: true, 2: true }, messageId: 7
    }));
    component.manaSeat = 2;
    component.manaAmounts = { W: 0, U: 2, B: 0, R: 0, G: 0, C: 1 };
    component.addFloatingMana();
    expect(api.addFloatingMana).toHaveBeenCalledWith('save', 3, '1:0', 2, { U: 2, C: 1 });
    expect(component.manaStatus).toContain('no response');
    expect(component.manaState?.pools[2]).toEqual({ U: 2, C: 1 });
    expect(component.queueComponent?.refresh).toHaveBeenCalled();
    component.manaSeat = 1;
    component.manaAmounts['W'] = 1;
    component.addFloatingMana();
    expect(api.addFloatingMana).toHaveBeenCalledWith('save', 4, '1:0', 1, { W: 1 });
  });

  it('rejects invalid additions and preserves the draft after a server error', () => {
    component.activeInteractionKey = '1:0';
    component.manaSeat = 1;
    component.manaAmounts['W'] = -1;
    component.addFloatingMana();
    expect(api.addFloatingMana).not.toHaveBeenCalled();
    component.manaAmounts['W'] = 2;
    api.addFloatingMana.and.returnValue(throwError(() => new Error('Game changed')));
    component.addFloatingMana();
    expect(component.manaError).toContain('Game changed');
    expect(component.manaAmounts['W']).toBe(2);
    expect(component.manaBusy).toBeFalse();
  });

  it('saves expiration for a selected seat and restores the checkbox when the request fails', () => {
    component.activeInteractionKey = '1:0';
    const checkbox = document.createElement('input');
    checkbox.type = 'checkbox';
    checkbox.checked = false;
    api.setFloatingManaExpires.and.returnValue(of({
      slotKey: 'save', interactionKey: '1:0', gameVersion: 4, pools: { 1: {}, 2: {} },
      floatingManaExpires: { 1: true, 2: false }, messageId: null
    }));
    component.setFloatingManaExpires(2, checkbox);
    expect(api.setFloatingManaExpires).toHaveBeenCalledWith('save', 3, '1:0', 2, false);
    expect(component.manaState?.floatingManaExpires[2]).toBeFalse();
    expect(checkbox.checked).toBeFalse();
    checkbox.checked = true;
    api.setFloatingManaExpires.and.returnValue(throwError(() => new Error('Game changed')));
    component.setFloatingManaExpires(2, checkbox);
    expect(checkbox.checked).toBeFalse();
    expect(component.manaError).toContain('Game changed');
    expect(component.manaBusy).toBeFalse();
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
