import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { signal } from '@angular/core';
import { of, throwError } from 'rxjs';
import { HumanDecisionApiService } from '../../../services/HumanDecisionApiService';
import { GameMessage } from '../../../services/ActiveGameAdministrationApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { Player } from '../../../entities/Player';
import { PlayerDecisionNotificationsComponent } from './player-decision-notifications.component';
import { GameToastsModule } from '../../shared/game-toasts/game-toasts.module';
import { GameToastsComponent } from '../../shared/game-toasts/game-toasts.component';
import { MessageService } from 'primeng/api';

describe('PlayerDecisionNotificationsComponent', () => {
  let fixture: ComponentFixture<PlayerDecisionNotificationsComponent>;
  let toasts: ComponentFixture<GameToastsComponent>;
  let root: HTMLElement;
  let api: jasmine.SpyObj<HumanDecisionApiService>;
  const decision = {
    id: 8, gameSessionId: 3, playerSeat: 1, decisionType: 'ADMIN_REQUEST',
    decisionReason: 'Choose a card', status: 'WAITING' as const, createdAt: '', expiresAt: null,
    messageQueueItemId: 4, actionProposal: false
  };

  beforeEach(async () => {
    api = jasmine.createSpyObj('HumanDecisionApiService',
      ['pending', 'reply', 'messages', 'notices', 'acknowledge', 'conversation', 'sendConversation']);
    api.pending.and.returnValue(of([decision]));
    api.messages.and.returnValue(of([]));
    api.notices.and.returnValue(of([]));
    api.acknowledge.and.returnValue(of(undefined));
    api.reply.and.returnValue(of(undefined));
    api.conversation.and.returnValue(of({ slotKey: 'game', messages: [] }));
    await TestBed.configureTestingModule({
      declarations: [PlayerDecisionNotificationsComponent],
      imports: [FormsModule, GameToastsModule],
      providers: [
        MessageService,
        { provide: HumanDecisionApiService, useValue: api },
        { provide: PlayerControlService, useValue: {
          ready: signal(true), admin: signal(true),
          settings: signal({ adminControlledSeats: [1], skipApproval: false }), playerSeat: signal(null),
          hasProtectedSeats: signal(false)
        } }
      ]
    }).compileComponents();
    toasts = TestBed.createComponent(GameToastsComponent);
    toasts.autoDetectChanges();
    fixture = TestBed.createComponent(PlayerDecisionNotificationsComponent);
    fixture.componentInstance.slotKey = 'game';
    root = document.createElement('div');
    root.append(toasts.nativeElement, fixture.nativeElement);
    document.body.append(root);
  });

  afterEach(() => { fixture.destroy(); toasts.destroy(); root.remove(); });

  it('shows information-only text without counting it as unanswered or offering a reply', () => {
    const component = fixture.componentInstance;
    component.conversationOpen = true;
    component.selectedConversationSeat = 1;
    component.conversations = { 1: [{
      id: 9, gameSessionId: 3, sender: 'ADMIN', recipient: 'PLAYER_1', recipientPlayerId: 1,
      text: 'Available floating mana: U=2. No response is required.', sentAt: '', status: 'SENT',
      parentId: null, responseRequired: false
    }] };
    expect(component.unansweredConversations()).toBe(0);
    fixture.detectChanges();
    expect(root.textContent).toContain('No response is required');
    expect(root.querySelector('article button')).toBeNull();
  });
  it('shows only controlled-seat decisions and preserves a draft when showing the field', fakeAsync(() => {
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    expect(api.pending).toHaveBeenCalledOnceWith(1, 'game');
    tick(0);
    toasts.detectChanges();
    root.querySelector<HTMLButtonElement>('.decision-toast')!.click();
    fixture.componentInstance.message = 'My choice';
    fixture.componentInstance.showField();
    root.querySelector<HTMLButtonElement>('.decision-toast')!.click();
    expect(fixture.componentInstance.message).toBe('My choice');
    fixture.componentInstance.submit();
    expect(api.reply).toHaveBeenCalledWith(8, 1, 'game', 'My choice', null);
  }));

  it('retries polling after a temporary error', fakeAsync(() => {
    api.pending.and.returnValues(throwError(() => new Error('offline')), of([decision]));
    fixture.detectChanges();
    tick(0);
    expect(fixture.componentInstance.error).toContain('Could not load');
    tick(5000);
    expect(fixture.componentInstance.decisions).toEqual([decision]);
    expect(fixture.componentInstance.error).toBe('');
  }));

  it('clears open notifications when the active game changes elsewhere', fakeAsync(() => {
    api.pending.and.returnValues(of([decision]), throwError(() => ({ status: 409 })));
    fixture.detectChanges();
    tick(0);
    fixture.componentInstance.open(decision);
    expect(fixture.componentInstance.active).not.toBeNull();
    tick(5000);
    expect(fixture.componentInstance.decisions).toEqual([]);
    expect(fixture.componentInstance.active).toBeNull();
    expect(fixture.componentInstance.error).toContain('active game changed');
  }));

  it('displays and acknowledges an administrator message for the controlled seat', fakeAsync(() => {
    const message = { id: 12, slotKey: 'game', seat: 1, message: 'Hello', createdAt: '' };
    api.messages.and.returnValue(of([message]));
    fixture.detectChanges();
    tick(0);
    fixture.componentInstance.openMessage(message);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Hello');
    fixture.componentInstance.acknowledge();
    expect(api.acknowledge).toHaveBeenCalledOnceWith(message);
    expect(fixture.componentInstance.messages).toEqual([]);
  }));

  it('acknowledges an unread notice without dropping a queue message with the same id', fakeAsync(() => {
    const queued = { id: 12, slotKey: 'game', seat: 1, message: 'Queued', createdAt: '' };
    const notice = { ...queued, message: 'Unread', notice: true };
    api.messages.and.returnValue(of([queued]));
    api.notices.and.returnValue(of([notice]));
    fixture.detectChanges();
    tick(0);
    fixture.componentInstance.openMessage(notice);
    fixture.componentInstance.acknowledge();
    expect(api.acknowledge).toHaveBeenCalledOnceWith(notice);
    expect(fixture.componentInstance.messages).toEqual([queued]);
  }));

  it('displays and replies to a persisted conversation for a controlled human seat', fakeAsync(() => {
    const root: GameMessage = {
      id: 21, gameSessionId: 3, text: 'Hello', sender: 'ADMIN', recipient: 'PLAYER_1',
      recipientPlayerId: 1, sentAt: '2026-01-01T00:00:00Z', status: 'SENT', parentId: null
    };
    const reply: GameMessage = {
      ...root, id: 22, text: 'Hi', sender: 'PLAYER_1', recipient: 'ADMIN',
      recipientPlayerId: null, parentId: 21
    };
    fixture.componentInstance.players = [new Player('Alice', 1)];
    api.conversation.and.returnValue(of({ slotKey: 'game', messages: [root] }));
    api.sendConversation.and.returnValue(of(reply));
    fixture.detectChanges();
    tick(0);
    fixture.componentInstance.conversationOpen = true;
    fixture.componentInstance.selectConversationSeat(1);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Hello');
    fixture.componentInstance.conversationParentId = 21;
    fixture.componentInstance.conversationText = 'Hi';
    fixture.componentInstance.sendConversation();
    expect(api.sendConversation).toHaveBeenCalledOnceWith(1, 'game', 'Hi', 21);
    expect(fixture.componentInstance.conversations[1].map(message => message.status))
      .toEqual(['ANSWERED', 'SENT']);
  }));

  it('does not show conversations from a different active game', fakeAsync(() => {
    fixture.componentInstance.players = [new Player('Alice', 1)];
    api.conversation.and.returnValue(of({ slotKey: 'other', messages: [] }));
    fixture.detectChanges();
    tick(0);
    expect(fixture.componentInstance.conversationSeats).toEqual([]);
    expect(fixture.componentInstance.conversationError).toBe('');
  }));

  it('allows shared-device conversations for human seats and keeps failed drafts', fakeAsync(() => {
    const control = fixture.componentInstance.control;
    control.admin.set(false);
    fixture.componentInstance.players = [new Player('Alice', 1)];
    api.sendConversation.and.returnValue(throwError(() => new Error('offline')));
    fixture.detectChanges();
    tick(0);
    expect(api.conversation).toHaveBeenCalledOnceWith(1);
    fixture.componentInstance.selectConversationSeat(1);
    fixture.componentInstance.conversationText = 'Retry this';
    fixture.componentInstance.sendConversation();
    expect(fixture.componentInstance.conversationText).toBe('Retry this');
    expect(fixture.componentInstance.conversationError).toContain('Could not send');
  }));
});
