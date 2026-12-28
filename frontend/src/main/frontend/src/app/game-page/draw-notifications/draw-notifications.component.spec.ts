import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of } from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { DrawActionApiService, DrawActionView } from '../../../services/DrawActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { DrawNotificationsComponent } from './draw-notifications.component';
import { GameToastsModule } from '../../shared/game-toasts/game-toasts.module';
import { GameToastsComponent } from '../../shared/game-toasts/game-toasts.component';
import { MessageService } from 'primeng/api';

describe('DrawNotificationsComponent', () => {
  let api: jasmine.SpyObj<DrawActionApiService>;
  let control: jasmine.SpyObj<PlayerControlService>;

  beforeEach(() => {
    api = jasmine.createSpyObj('DrawActionApiService', ['pending', 'decide', 'acknowledge']);
    api.pending.and.returnValue(of([]));
    api.decide.and.returnValue(of({} as DrawActionView));
    api.acknowledge.and.returnValue(of(undefined));
    control = jasmine.createSpyObj('PlayerControlService', ['playerSeat', 'hasProtectedSeats']);
    Object.assign(control, { playerSeat: () => 1, hasProtectedSeats: () => true });
    TestBed.configureTestingModule({
      declarations: [DrawNotificationsComponent],
      imports: [GameToastsModule],
      providers: [
        MessageService,
        { provide: DrawActionApiService, useValue: api },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: false } },
        { provide: PlayerControlService, useValue: control }
      ]
    });
  });

  it('shows drawn cards with only a close action', fakeAsync(() => {
    const fixture = TestBed.createComponent(DrawNotificationsComponent);
    const component = fixture.componentInstance;
    component.slotKey = 'active';
    component.players = [new Player('Human', 1)];
    fixture.detectChanges();
    tick();
    component.open({
      id: 8, seat: 1, amount: 2, version: 1, mayDraw: false, state: 'COMPLETED',
      drawnCards: [{ id: 20, name: 'First card' }, { id: 21, name: 'Second card' }],
      result: 'Draw completed.', gameMessageId: null
    });
    fixture.detectChanges();

    const dialog = fixture.nativeElement.querySelector('[role="dialog"]') as HTMLElement;
    expect(dialog.textContent).toContain('First card');
    expect(dialog.textContent).toContain('Second card');
    expect(Array.from(dialog.querySelectorAll('button')).map(button => button.textContent.trim()))
      .toEqual(['Close']);
    fixture.destroy();
  }));

  it('automatically opens a newly polled draw result', fakeAsync(() => {
    const toasts = TestBed.createComponent(GameToastsComponent);
    toasts.detectChanges();
    api.pending.and.returnValue(of([{
      id: 8, seat: 1, amount: 1, version: 1, mayDraw: false, state: 'COMPLETED',
      drawnCards: [{ id: 20, name: 'Top card' }], result: 'Draw completed.', gameMessageId: null
    } as DrawActionView]));
    const fixture = TestBed.createComponent(DrawNotificationsComponent);
    fixture.componentInstance.slotKey = 'active';
    fixture.componentInstance.players = [new Player('Human', 1)];
    fixture.detectChanges();
    tick();
    fixture.detectChanges();
    tick();
    toasts.detectChanges();

    expect(fixture.componentInstance.active?.state).toBe('COMPLETED');
    expect(fixture.nativeElement.querySelector('[role="dialog"]')).not.toBeNull();
    expect(toasts.nativeElement.querySelector('.action-toast-success')).not.toBeNull();
    toasts.nativeElement.querySelector('.draw-toast').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="dialog"]')).not.toBeNull();
    fixture.componentInstance.closeResult();
    fixture.detectChanges();
    tick();
    toasts.detectChanges();
    expect(toasts.nativeElement.querySelector('.action-toast-success')).toBeNull();
    fixture.destroy();
    toasts.destroy();
  }));

  it('offers draw and decline only for an unresolved optional draw', () => {
    const fixture = TestBed.createComponent(DrawNotificationsComponent);
    const component = fixture.componentInstance;
    component.open({
      id: 9, seat: 1, amount: 2, version: 1, mayDraw: true, state: 'LEASED',
      drawnCards: [], result: null, gameMessageId: 55
    });
    fixture.detectChanges();

    const dialog = fixture.nativeElement.querySelector('[role="dialog"]') as HTMLElement;
    expect(Array.from(dialog.querySelectorAll('button')).map(button => button.textContent.trim()))
      .toEqual(['Draw', 'Decline']);
    fixture.destroy();
  });
});
