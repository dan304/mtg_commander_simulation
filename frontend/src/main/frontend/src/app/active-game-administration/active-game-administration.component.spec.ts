import { HttpErrorResponse } from '@angular/common/http';
import { of, Subject, throwError } from 'rxjs';
import { MessageService } from 'primeng/api';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AdminAuthService } from '../../services/AdminAuthService';
import { SharedService } from '../shared.service';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';

describe('ActiveGameAdministrationComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let seats: jasmine.SpyObj<PlayerSeatApiService>;
  let adminAuth: jasmine.SpyObj<AdminAuthService>;
  let messageService: jasmine.SpyObj<MessageService>;
  let sharedService: jasmine.SpyObj<SharedService>;
  let component: ActiveGameAdministrationComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listTemplates', 'getActiveGame', 'sendMessage']);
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
    component = new ActiveGameAdministrationComponent(api, seats, adminAuth, messageService, sharedService);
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
    api.sendMessage.and.returnValue(throwError(() => new HttpErrorResponse({ status: 404 })));
    component.send();
    expect(api.sendMessage).toHaveBeenCalledOnceWith(2, 'Edited draft');
    expect(component.sendError).toContain('Could not send');
    expect(component.message).toBe('Edited draft');
    expect(component.sending).toBeFalse();
  });

  it('prevents duplicate submissions while accepting new messages after the request completes', () => {
    const request = new Subject<unknown>();
    api.sendMessage.and.returnValues(request, of({ queueItemId: 2 }));
    component.queueComponent = jasmine.createSpyObj('queue', ['refresh']);
    component.targetSeat = 2;
    component.message = 'First';
    component.send();
    expect(component.sending).toBeTrue();
    component.send();
    expect(api.sendMessage).toHaveBeenCalledTimes(1);
    request.next({ queueItemId: 1 });
    request.complete();
    expect(component.sending).toBeFalse();
    expect(component.message).toBe('');
    expect(component.sendStatus).toContain('accepted');
    expect(component.queueComponent!.refresh).toHaveBeenCalledTimes(1);
    component.message = 'Second';
    component.send();
    expect(api.sendMessage).toHaveBeenCalledTimes(2);
    expect(api.sendMessage).toHaveBeenCalledWith(2, 'Second');
    expect(component.queueComponent!.refresh).toHaveBeenCalledTimes(2);
  });

  it('preserves edits made during an accepted request', () => {
    const request = new Subject<unknown>();
    api.sendMessage.and.returnValue(request);
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'New draft';
    request.next({});
    request.complete();
    expect(component.message).toBe('New draft');
    expect(component.sending).toBeFalse();
  });

  it('preserves a draft edited back to its original value while sending', () => {
    const request = new Subject<unknown>();
    api.sendMessage.and.returnValue(request);
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'Edited';
    component.markDraftEdited();
    component.message = 'Original';
    component.markDraftEdited();
    request.next({});
    request.complete();
    expect(component.message).toBe('Original');
  });

  it('preserves edits made during a failed request and permits retry', () => {
    const request = new Subject<unknown>();
    api.sendMessage.and.returnValues(request, of({}));
    component.targetSeat = 2;
    component.message = 'Original';
    component.send();
    component.message = 'New draft';
    request.error(new Error('offline'));
    expect(component.message).toBe('New draft');
    expect(component.sendError).toContain('offline');
    expect(component.sending).toBeFalse();
    component.send();
    expect(api.sendMessage).toHaveBeenCalledWith(2, 'New draft');
  });

  it('sends messages to human seats and rejects empty messages', () => {
    api.sendMessage.and.returnValue(of({}));
    component.targetSeat = 1;
    component.message = 'Hello';
    component.send();
    expect(api.sendMessage).toHaveBeenCalledOnceWith(1, 'Hello');
    component.targetSeat = 2;
    component.message = '  ';
    component.send();
    expect(api.sendMessage).toHaveBeenCalledTimes(1);
  });
});
