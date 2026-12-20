import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { signal } from '@angular/core';
import { of, throwError } from 'rxjs';
import { HumanDecisionApiService } from '../../services/HumanDecisionApiService';
import { PlayerControlService } from '../../services/PlayerControlService';
import { PlayerDecisionNotificationsComponent } from './player-decision-notifications.component';

describe('PlayerDecisionNotificationsComponent', () => {
  let fixture: ComponentFixture<PlayerDecisionNotificationsComponent>;
  let api: jasmine.SpyObj<HumanDecisionApiService>;
  const decision = {
    id: 8, gameSessionId: 3, playerSeat: 1, decisionType: 'ADMIN_REQUEST',
    decisionReason: 'Choose a card', status: 'WAITING' as const, createdAt: '', expiresAt: null,
    messageQueueItemId: 4, actionProposal: false
  };

  beforeEach(async () => {
    api = jasmine.createSpyObj('HumanDecisionApiService', ['pending', 'reply', 'messages', 'acknowledge']);
    api.pending.and.returnValue(of([decision]));
    api.messages.and.returnValue(of([]));
    api.acknowledge.and.returnValue(of(undefined));
    api.reply.and.returnValue(of(undefined));
    await TestBed.configureTestingModule({
      declarations: [PlayerDecisionNotificationsComponent],
      imports: [FormsModule],
      providers: [
        { provide: HumanDecisionApiService, useValue: api },
        { provide: PlayerControlService, useValue: {
          ready: signal(true), admin: signal(true),
          settings: signal({ adminControlledSeats: [1], skipApproval: false }), playerSeat: signal(null)
        } }
      ]
    }).compileComponents();
    fixture = TestBed.createComponent(PlayerDecisionNotificationsComponent);
    fixture.componentInstance.slotKey = 'game';
  });

  afterEach(() => fixture.destroy());

  it('shows only controlled-seat decisions and preserves a draft when showing the field', fakeAsync(() => {
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    expect(api.pending).toHaveBeenCalledOnceWith(1);
    const root: HTMLElement = fixture.nativeElement;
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
});
