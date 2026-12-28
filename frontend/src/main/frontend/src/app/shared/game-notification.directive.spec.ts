import { Component } from '@angular/core';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { MessageService } from 'primeng/api';
import { GameToastSeverity } from './game-toasts/game-toast.service';
import { GameToastsModule } from './game-toasts/game-toasts.module';
import { isExpectedEmptyNotificationError } from './game-notification.directive';

@Component({
  standalone: true,
  imports: [GameToastsModule],
  template: `<app-game-toasts></app-game-toasts>
    @for (message of messages; track message.id) {
      <button *gameNotification="message.severity" (click)="opened = message.id">{{message.id}}</button>
    }`
})
class NotificationTestComponent {
  messages: { id: string; severity: GameToastSeverity }[] = [{ id: 'Older', severity: 'info' }];
  opened = '';
}

describe('Game notifications', () => {
  beforeEach(() => TestBed.configureTestingModule({ imports: [NotificationTestComponent], providers: [MessageService] }));

  it('publishes sticky clickable PrimeNG messages with newest above oldest and stable refresh order', fakeAsync(() => {
    const messages = TestBed.inject(MessageService);
    spyOn(messages, 'add').and.callThrough();
    const fixture = TestBed.createComponent(NotificationTestComponent);
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    const stack: HTMLElement = fixture.nativeElement.querySelector('.game-notifications');
    const older: HTMLElement = stack.querySelector('.action-toast')!;
    const olderOrder = older.style.order;
    expect(messages.add).toHaveBeenCalledWith(jasmine.objectContaining({ severity: 'info', sticky: true, closable: false }));
    fixture.componentInstance.messages.push({ id: 'Newer', severity: 'warn' });
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    const newer: HTMLElement = stack.querySelector('.action-toast-warn')!;
    expect(newer.getBoundingClientRect().bottom).toBeLessThanOrEqual(older.getBoundingClientRect().top);
    expect(getComputedStyle(stack).position).toBe('fixed');
    expect(getComputedStyle(stack).bottom).toBe('16px');
    expect(getComputedStyle(stack).right).toBe('16px');
    newer.click();
    expect(fixture.componentInstance.opened).toBe('Newer');
    fixture.componentInstance.messages = [...fixture.componentInstance.messages];
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    expect(stack.querySelectorAll('.action-toast').length).toBe(2);
    expect(older.style.order).toBe(olderOrder);
    expect(messages.add).toHaveBeenCalledTimes(2);
    fixture.destroy();
  }));

  it('uses distinct severity colours in both themes and updates without duplicating an action', fakeAsync(() => {
    const fixture = TestBed.createComponent(NotificationTestComponent);
    fixture.componentInstance.messages = ['error', 'warn', 'info', 'success'].map(severity => ({
      id: severity, severity: severity as GameToastSeverity
    }));
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const lightColours = ['rgb(254, 226, 226)', 'rgb(254, 243, 199)', 'rgb(224, 242, 254)', 'rgb(220, 252, 231)'];
    const darkColours = ['rgb(72, 27, 27)', 'rgb(70, 51, 12)', 'rgb(12, 53, 75)', 'rgb(21, 59, 39)'];
    for (const dark of [false, true]) {
      root.classList.toggle('dark-mode', dark);
      const colours = Array.from(root.querySelectorAll<HTMLElement>('.action-toast'))
        .map(toast => getComputedStyle(toast).backgroundColor);
      expect(colours).toEqual(dark ? darkColours : lightColours);
    }
    fixture.componentInstance.messages[2].severity = 'success';
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    expect(root.querySelectorAll('.action-toast').length).toBe(4);
    expect(root.querySelectorAll('.action-toast-success').length).toBe(2);
    fixture.destroy();
  }));

  it('interleaves ordinary MessageService toasts, preserves dismissal and removes resolved actions', fakeAsync(() => {
    const fixture = TestBed.createComponent(NotificationTestComponent);
    fixture.detectChanges();
    tick(350);
    TestBed.inject(MessageService).add({ summary: 'Transient', severity: 'success', sticky: true });
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const persistent = root.querySelector<HTMLElement>('.action-toast-info')!;
    const transient = root.querySelector<HTMLElement>('.action-toast-success')!;
    expect(transient.textContent).toContain('Transient');
    expect(transient.getBoundingClientRect().bottom).toBeLessThanOrEqual(persistent.getBoundingClientRect().top);
    transient.querySelector<HTMLButtonElement>('.toast-close')!.click();
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    expect(root.querySelector('.action-toast-success')).toBeNull();
    fixture.componentInstance.messages = [];
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    expect(root.querySelector('.action-toast')).toBeNull();
    fixture.destroy();
  }));

  it('orders ordinary messages by arrival even when another action is created before rendering', fakeAsync(() => {
    const fixture = TestBed.createComponent(NotificationTestComponent);
    fixture.detectChanges();
    tick(350);
    TestBed.inject(MessageService).add({ summary: 'Before action', severity: 'warn', sticky: true });
    fixture.componentInstance.messages.push({ id: 'Later action', severity: 'success' });
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const earlier = root.querySelector<HTMLElement>('.action-toast-warn')!;
    const later = root.querySelector<HTMLElement>('.action-toast-success')!;
    expect(later.getBoundingClientRect().bottom).toBeLessThanOrEqual(earlier.getBoundingClientRect().top);
    fixture.destroy();
  }));

  it('does not resurrect dismissed errors on polling or publish templates destroyed before delivery', fakeAsync(() => {
    const fixture = TestBed.createComponent(NotificationTestComponent);
    fixture.componentInstance.messages = [{ id: 'Error', severity: 'error' }];
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('.toast-close').click();
    fixture.detectChanges();
    tick(350);
    fixture.componentInstance.messages = [...fixture.componentInstance.messages];
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.action-toast')).toBeNull();
    fixture.componentInstance.messages = [{ id: 'Short-lived', severity: 'info' }];
    fixture.detectChanges();
    fixture.componentInstance.messages = [];
    fixture.detectChanges();
    tick(350);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.action-toast')).toBeNull();
    fixture.destroy();
  }));

  it('ignores expected empty-session responses but not real failures or failures with outstanding work', () => {
    expect(isExpectedEmptyNotificationError({ status: 404 }, false)).toBeTrue();
    expect(isExpectedEmptyNotificationError({ status: 409 }, false)).toBeTrue();
    expect(isExpectedEmptyNotificationError({ status: 403 }, false)).toBeTrue();
    expect(isExpectedEmptyNotificationError({ status: 404 }, true)).toBeFalse();
    expect(isExpectedEmptyNotificationError({ status: 500 }, false)).toBeFalse();
    expect(isExpectedEmptyNotificationError({ status: 0 }, false)).toBeFalse();
  });
});
