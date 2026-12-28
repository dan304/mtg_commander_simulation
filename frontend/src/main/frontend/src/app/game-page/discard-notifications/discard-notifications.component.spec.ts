import { SimpleChange } from '@angular/core';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { DiscardDecision, DiscardDecisionApiService } from '../../../services/DiscardDecisionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { DiscardNotificationsComponent } from './discard-notifications.component';
import { GameToastsComponent } from '../../shared/game-toasts/game-toasts.component';
import { MessageService } from 'primeng/api';

describe('DiscardNotificationsComponent', () => {
  let api: jasmine.SpyObj<DiscardDecisionApiService>;
  let component: DiscardNotificationsComponent;
  const pending: DiscardDecision = {
    id: 12, slotKey: 'save', seat: 1, minimum: 1, maximum: 1, version: 0, state: 'PROPOSED',
    selected: [], resolutionReason: null, cleanupTurn: 3,
    hand: [
      { id: 10, name: 'First', text: '', manaCost: '', typeLine: '' },
      { id: 11, name: 'Second', text: '', manaCost: '', typeLine: '' }
    ]
  };
  const auth = { isAdminAuthenticated: false, isAdminAuthenticated$: of(false) };
  let control: jasmine.SpyObj<PlayerControlService>;

  beforeEach(() => {
    control = jasmine.createSpyObj<PlayerControlService>('control', ['canUseSeat']);
    control.canUseSeat.and.callFake(seat => seat === 1);
    api = jasmine.createSpyObj('discards', ['pending', 'select', 'resolve', 'handLimit', 'setHandLimit', 'seats']);
    api.seats.and.returnValue(of([1]));
    api.pending.and.returnValue(of([pending]));
    api.select.and.returnValue(of({ ...pending, state: 'RESPONDED', selected: [10], version: 1 }));
    component = new DiscardNotificationsComponent(api, auth as AdminAuthService, control);
    component.slotKey = 'save';
    component.seats = [{ seat: 1, human: true }, { seat: 2, human: false }];
  });

  afterEach(() => component.ngOnDestroy());

  it('renders the authorized hand and submits the exact selected instance', fakeAsync(() => {
    TestBed.configureTestingModule({
      imports: [DiscardNotificationsComponent],
      providers: [
        MessageService,
        { provide: DiscardDecisionApiService, useValue: api },
        { provide: AdminAuthService, useValue: auth },
        { provide: PlayerControlService, useValue: control }
      ]
    });
    const toasts = TestBed.createComponent(GameToastsComponent);
    toasts.detectChanges();
    const fixture = TestBed.createComponent(DiscardNotificationsComponent);
    fixture.componentRef.setInput('slotKey', 'save');
    fixture.componentRef.setInput('seats', [{ seat: 1, human: true }, { seat: 2, human: false }]);
    fixture.detectChanges();
    toasts.detectChanges();
    tick(0);
    fixture.detectChanges();
    toasts.detectChanges();
    const element: HTMLElement = fixture.nativeElement;
    expect(element.querySelector('.hand-choices')).toBeNull();
    expect(element.textContent).not.toContain('Refresh discards');
    toasts.nativeElement.querySelector('.action-toast-warn button').click();
    fixture.detectChanges();
    const choices = element.querySelectorAll<HTMLInputElement>('.hand-choices input');
    expect(choices.length).toBe(2);
    choices[0].click();
    element.querySelector<HTMLButtonElement>('article button')!.click();
    expect(api.select).toHaveBeenCalledOnceWith(pending, [10]);
    expect(api.pending.calls.allArgs().every(args => args[1] === 1 && args[2] === false)).toBeTrue();
    expect(element.textContent).toContain('Cleanup turn 3');
    fixture.destroy();
    toasts.destroy();
  }));

  it('keeps a fresh session quiet but reports unexpected loading failures', fakeAsync(() => {
    api.pending.and.returnValue(throwError(() => ({ status: 404 })));
    spyOn(console, 'error');
    component.ngOnInit();
    tick(0);
    expect(component.error).toBe('');
    api.pending.and.returnValue(of([]));
    tick(5000);
    expect(component.decisions).toEqual([]);
    expect(component.error).toBe('');
    api.pending.and.returnValue(throwError(() => ({ status: 500 })));
    tick(5000);
    expect(component.error).toContain('Could not load discards');
    expect(console.error).toHaveBeenCalledTimes(1);
  }));

  it('rejects invalid counts and cancels pending selections when the slot changes', () => {
    component.submit(pending);
    expect(api.select).not.toHaveBeenCalled();
    expect(component.error).toContain('Select 1');
    const response = new Subject<DiscardDecision>();
    api.select.and.returnValue(response);
    component.selections[12] = [10];
    component.submit(pending);
    expect(component.busy.has(12)).toBeTrue();
    component.slotKey = 'other';
    component.ngOnChanges({ slotKey: new SimpleChange('save', 'other', false) });
    response.next({ ...pending, state: 'RESPONDED', selected: [10] });
    expect(component.decisions).toEqual([]);
    expect(component.selections).toEqual({});
    expect(component.busy.size).toBe(0);
  });
});
