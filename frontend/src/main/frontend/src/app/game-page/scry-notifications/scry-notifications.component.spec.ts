import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { Player } from '../../../entities/Player';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { HumanScryApiService, ScryView } from '../../../services/HumanScryApiService';
import { ScryNotificationsComponent } from './scry-notifications.component';
import { SearchableCardStackComponent } from '../searchable-card-stack/searchable-card-stack.component';
import { GameToastsModule } from '../../shared/game-toasts/game-toasts.module';
import { GameToastsComponent } from '../../shared/game-toasts/game-toasts.component';
import { MessageService } from 'primeng/api';

describe('ScryNotificationsComponent', () => {
  let fixture: ComponentFixture<ScryNotificationsComponent>;
  let toasts: ComponentFixture<GameToastsComponent>;
  let root: HTMLElement;
  let api: jasmine.SpyObj<HumanScryApiService>;
  const pending: ScryView = {
    id: 7, slotKey: 'game', seat: 1, amount: 2, version: 0,
    cards: [{ id: 1, name: 'First', imagePath: null }, { id: 2, name: 'Second', imagePath: null }],
    stack: [1, 2], top: [], bottom: [], stale: false
  };

  beforeEach(async () => {
    api = jasmine.createSpyObj('HumanScryApiService', ['session', 'pending', 'start', 'update', 'complete']);
    api.session.and.returnValue(of({ authenticated: true, seat: 1 }));
    api.pending.and.returnValue(of([pending]));
    api.update.and.callFake((scry, layout) => of({ ...scry, ...layout, version: 1 }));
    await TestBed.configureTestingModule({
      declarations: [ScryNotificationsComponent, SearchableCardStackComponent],
      imports: [FormsModule, GameToastsModule],
      providers: [
        MessageService,
        { provide: HumanScryApiService, useValue: api },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: false } }
      ]
    }).compileComponents();
    toasts = TestBed.createComponent(GameToastsComponent);
    toasts.autoDetectChanges();
    fixture = TestBed.createComponent(ScryNotificationsComponent);
    fixture.componentInstance.slotKey = 'game';
    fixture.componentInstance.players = [new Player('Human', 1)];
    root = document.createElement('div');
    root.append(toasts.nativeElement, fixture.nativeElement);
    document.body.append(root);
  });

  afterEach(() => { fixture.destroy(); toasts.destroy(); root.remove(); });

  it('restores surveil, labels the graveyard and completes with its persisted card partition', fakeAsync(() => {
    const component = fixture.componentInstance;
    component.action = 'surveil';
    api.pending.and.returnValue(of([{ ...pending, stack: [2], graveyard: [1] }]));
    api.update.and.callFake((scry, layout) => of({
      ...scry, stack: layout.stack, top: layout.top, bottom: [], graveyard: layout.bottom, version: 1
    }));
    api.complete.and.returnValue(of({
      previousGameVersion: 4, gameVersion: 5, libraryIds: [2], graveyardIds: [1]
    }));
    spyOn(component.completed, 'emit');
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    expect(api.pending).toHaveBeenCalledWith('game', 1, 'surveil');
    tick(0);
    toasts.detectChanges();
    root.querySelector<HTMLButtonElement>('.scry-toast')!.click();
    fixture.detectChanges();
    expect(component.cards.bottom[0].gameInstanceId).toBe(1);
    expect(root.textContent).toContain('Surveil 2');
    expect(root.textContent).toContain('Graveyard');
    expect(root.textContent).not.toContain('Move to Bottom');
    component.updateCards({ stack: [], top: [...component.cards.stack], bottom: [...component.cards.bottom] });
    component.showField();
    component.open(component.scries[0]);
    expect(component.cards.bottom[0].gameInstanceId).toBe(1);
    component.confirm();
    expect(api.complete).toHaveBeenCalledWith(jasmine.objectContaining({ id: 7 }),
      { version: 1, stack: [], top: [2], bottom: [1] }, 'surveil');
    expect(component.completed.emit).toHaveBeenCalledWith({
      slotKey: 'game', seat: 1, previousGameVersion: 4, gameVersion: 5, libraryIds: [2], graveyardIds: [1]
    });
    fixture.destroy();
  }));

  it('shows no notification or error when the active game has no pending scry', fakeAsync(() => {
    api.pending.and.returnValue(of([]));
    fixture.detectChanges();
    tick(0);
    tick(5000);
    fixture.detectChanges();

    expect(api.pending).toHaveBeenCalledWith('game', 1);
    expect(root.querySelector('.scry-toast')).toBeNull();
    expect(root.querySelector('[role="alert"]')).toBeNull();
    fixture.destroy();
  }));

  it('keeps an empty session quiet when there is no pending scry endpoint', fakeAsync(() => {
    api.session.and.returnValue(throwError(() => ({ status: 404 })));
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();

    expect(root.querySelector('[role="alert"]')).toBeNull();
    expect(api.pending).not.toHaveBeenCalled();
    fixture.destroy();
  }));

  it('restores a toast and opens, hides and reopens the saved arrangement', fakeAsync(() => {
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    tick(0);
    toasts.detectChanges();
    const toast = root.querySelector<HTMLButtonElement>('.scry-toast')!;
    expect(toast.textContent).toContain('Action sent by Admin: Scry 2');
    toast.click();
    fixture.detectChanges();
    expect(root.querySelector('[role="dialog"]')).not.toBeNull();
    expect(root.querySelector<HTMLButtonElement>('.scry-confirm')!.disabled).toBeTrue();
    const move = Array.from(root.querySelectorAll<HTMLButtonElement>('.move-actions button'))
      .find(button => button.textContent?.includes('Move to Top'))!;
    move.click();
    fixture.detectChanges();
    expect(api.update).toHaveBeenCalled();
    expect(fixture.componentInstance.cards.top[0].getName()).toBe('First');
    Array.from(root.querySelectorAll<HTMLButtonElement>('.dialog-secondary'))
      .find(button => button.textContent?.includes('Show field'))!.click();
    fixture.detectChanges();
    expect(root.querySelector('[role="dialog"]')).toBeNull();
    root.querySelector<HTMLButtonElement>('.scry-toast')!.click();
    fixture.detectChanges();
    expect(fixture.componentInstance.cards.top[0].getName()).toBe('First');
    fixture.destroy();
  }));

  it('keeps the notification visible during a temporary polling failure', fakeAsync(() => {
    api.pending.and.returnValues(of([pending]), throwError(() => ({ status: 0 })), of([pending]));
    fixture.detectChanges();
    tick(0);
    tick(5000);
    fixture.detectChanges();
    tick(0);
    toasts.detectChanges();
    expect(root.querySelector('.scry-toast')).not.toBeNull();
    expect(root.querySelector('.action-toast-error')?.textContent).toContain('Could not load');
    tick(5000);
    fixture.detectChanges();
    tick(0);
    toasts.detectChanges();
    expect(root.querySelector('.action-toast-error')).toBeNull();
    fixture.destroy();
  }));
});
