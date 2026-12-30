import { HttpErrorResponse } from '@angular/common/http';
import { of, Subject, throwError } from 'rxjs';
import { MessageService } from 'primeng/api';
import { ActiveGameAdministrationApiService, GameMessage } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { AdminAuthService } from '../../services/AdminAuthService';
import { SharedService } from '../shared.service';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';
import { ActiveSessionService, ActiveSessionState } from '../../services/ActiveSessionService';
import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { ButtonModule } from 'primeng/button';
import { GameToastsModule } from '../shared/game-toasts/game-toasts.module';
import { GameStateApiService, GameStateDto } from '../../services/GameStateApiService';

describe('ActiveGameAdministrationComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let seats: jasmine.SpyObj<PlayerSeatApiService>;
  let adminAuth: jasmine.SpyObj<AdminAuthService>;
  let messageService: jasmine.SpyObj<MessageService>;
  let sharedService: jasmine.SpyObj<SharedService>;
  let gameStates: jasmine.SpyObj<GameStateApiService>;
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
    gameStates = jasmine.createSpyObj('gameStates', ['load']);
    component = new ActiveGameAdministrationComponent(api, seats, adminAuth, messageService, sharedService,
      { changes: sessionChanges } as ActiveSessionService, gameStates);
    component.ngOnInit();
  });

  afterEach(() => component.ngOnDestroy());

  function createFixture() {
    TestBed.configureTestingModule({
      declarations: [ActiveGameAdministrationComponent],
      imports: [CommonModule, FormsModule, ButtonModule, GameToastsModule],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        { provide: ActiveGameAdministrationApiService, useValue: api },
        { provide: PlayerSeatApiService, useValue: seats },
        { provide: AdminAuthService, useValue: adminAuth },
        { provide: MessageService, useValue: messageService },
        { provide: SharedService, useValue: sharedService },
        { provide: ActiveSessionService, useValue: { changes: sessionChanges } },
        { provide: GameStateApiService, useValue: gameStates }
      ]
    });
    return TestBed.createComponent(ActiveGameAdministrationComponent);
  }

  it('places messaging first, aligns compact mana controls on wide layouts and wraps without overflow', fakeAsync(() => {
    const fixture = createFixture();
    const root: HTMLElement = fixture.nativeElement;
    root.style.display = 'block';
    root.style.width = '1800px';
    fixture.detectChanges();
    tick();
    fixture.componentInstance.activeInteractionKey = '1:0';
    fixture.componentInstance.manaSeat = 1;
    fixture.detectChanges();
    const panels = root.querySelectorAll('.main-content > section');
    expect(panels[0].getAttribute('aria-labelledby')).toBe('message-heading');
    expect(panels[1].getAttribute('aria-labelledby')).toBe('game-heading');
    const manaPanel = root.querySelector<HTMLElement>('.floating-mana-panel')!;
    const inputs = Array.from(manaPanel.querySelectorAll<HTMLInputElement>('.mana-colour input'));
    expect(inputs.length).toBe(6);
    const originalInput = document.createElement('input');
    originalInput.type = 'number';
    originalInput.style.visibility = 'hidden';
    manaPanel.append(originalInput);
    const halfWidth = originalInput.getBoundingClientRect().width / 2;
    const firstTop = inputs[0].getBoundingClientRect().top;
    inputs.forEach(input => {
      expect(input.getBoundingClientRect().top).toBeCloseTo(firstTop, 1);
      // Browser default input widths differ, so allow 10% deviation from half of it.
      expect(Math.abs(input.getBoundingClientRect().width - halfWidth)).toBeLessThanOrEqual(halfWidth * 0.1);
    });
    originalInput.remove();
    const controls = Array.from(manaPanel.querySelectorAll<HTMLElement>('.mana-actions > *'));
    expect(controls.length).toBe(3);
    const firstRect = controls[0].getBoundingClientRect();
    controls.forEach(element => {
      const rect = element.getBoundingClientRect();
      expect(rect.top + rect.height / 2).toBeCloseTo(firstRect.top + firstRect.height / 2, 1);
    });
    root.style.width = '320px';
    fixture.detectChanges();
    expect(new Set(inputs.map(input => input.getBoundingClientRect().top)).size).toBeGreaterThan(1);
    expect(root.scrollWidth).toBeLessThanOrEqual(root.clientWidth);
    inputs.forEach(input => {
      expect(input.getBoundingClientRect().right).toBeLessThanOrEqual(manaPanel.getBoundingClientRect().right);
    });
    fixture.destroy();
  }));

  it('shows one expiration checkbox only for the selected player and changes only that player setting', fakeAsync(() => {
    api.getFloatingMana.and.returnValue(of({
      slotKey: 'save', interactionKey: '1:0', gameVersion: 3, pools: { 1: {}, 2: {} },
      floatingManaExpires: { 1: true, 2: false }, messageId: null
    }));
    api.setFloatingManaExpires.and.returnValue(of({
      slotKey: 'save', interactionKey: '1:0', gameVersion: 4, pools: { 1: {}, 2: {} },
      floatingManaExpires: { 1: true, 2: true }, messageId: null
    }));
    const fixture = createFixture();
    fixture.detectChanges();
    tick();
    fixture.componentInstance.activeInteractionKey = '1:0';
    const root: HTMLElement = fixture.nativeElement;
    const select = root.querySelector<HTMLSelectElement>('#mana-seat')!;
    const selectSeat = (index: number) => {
      select.selectedIndex = index;
      select.dispatchEvent(new Event('change'));
      fixture.detectChanges();
      tick();
      fixture.detectChanges();
    };
    expect(root.querySelectorAll('.floating-mana-panel input[type="checkbox"]').length).toBe(0);
    selectSeat(1);
    expect(root.querySelectorAll('.floating-mana-panel input[type="checkbox"]').length).toBe(1);
    expect(root.querySelector<HTMLInputElement>('.mana-expiration input')!.checked).toBeTrue();
    selectSeat(2);
    const checkbox = root.querySelector<HTMLInputElement>('.mana-expiration input')!;
    expect(checkbox.checked).toBeFalse();
    expect(root.querySelectorAll('.floating-mana-panel input[type="checkbox"]').length).toBe(1);
    checkbox.click();
    fixture.detectChanges();
    tick();
    expect(api.setFloatingManaExpires).toHaveBeenCalledOnceWith('save', 3, '1:0', 2, true);
    expect(fixture.componentInstance.manaState?.floatingManaExpires[1]).toBeTrue();
    selectSeat(0);
    expect(root.querySelector('.mana-expiration')).toBeNull();
    fixture.destroy();
  }));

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

  it('loads the selected save as the active game and refreshes its information and messages', () => {
    component.saveSlots = [
      { id: 1, slotKey: 'default', sessionTitle: '', defaultTemplate: true, activeGame: false },
      { id: 2, slotKey: 'auto-2', sessionTitle: 'Friday-auto', defaultTemplate: false, activeGame: false }
    ];
    component.queueComponent = jasmine.createSpyObj('queue', ['refresh']);
    component.selectedSaveSlot = 'default';
    component.loadSaveSlot();
    expect(gameStates.load).not.toHaveBeenCalled();

    component.selectedSaveSlot = 'auto-2';
    gameStates.load.and.returnValue(of({ slotKey: 'play-3' } as GameStateDto));
    api.getActiveGame.calls.reset();
    component.loadSaveSlot();
    expect(gameStates.load).toHaveBeenCalledOnceWith('auto-2');
    expect(component.selectedSaveSlot).toBe('play-3');
    expect(api.getActiveGame).toHaveBeenCalled();
    expect(component.queueComponent!.refresh).toHaveBeenCalled();
    expect(component.slotStatus).toContain('Friday-auto');
    expect(component.isLoadingSlot).toBeFalse();
  });

  it('keeps the selection and reports why a save could not be loaded', () => {
    component.saveSlots = [{ id: 2, slotKey: 'save-2', sessionTitle: 'Friday', defaultTemplate: false,
      activeGame: false }];
    component.selectedSaveSlot = 'save-2';
    gameStates.load.and.returnValue(throwError(() => new HttpErrorResponse({ error: { message: 'Broken save.' } })));
    component.loadSaveSlot();
    expect(component.slotError).toBe('Could not load "Friday". Broken save.');
    expect(component.slotStatus).toBe('');
    expect(component.selectedSaveSlot).toBe('save-2');
    expect(component.isLoadingSlot).toBeFalse();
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
