import { of } from 'rxjs';
import { Card } from '../../../entities/Card';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { SearchActionApiService, SearchActionView } from '../../../services/SearchActionApiService';
import { SearchNotificationsComponent } from './search-notifications.component';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { MessageService } from 'primeng/api';
import { GamePageModule } from '../game-page.module';
import { GameToastsComponent } from '../../shared/game-toasts/game-toasts.component';
import { Player } from '../../../entities/Player';

describe('SearchNotificationsComponent', () => {
  let api: jasmine.SpyObj<SearchActionApiService>;
  let component: SearchNotificationsComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj<SearchActionApiService>('SearchActionApiService',
      ['session', 'pending', 'update', 'complete']);
    const adminAuth = { isAdminAuthenticated: true } as AdminAuthService;
    component = new SearchNotificationsComponent(api, adminAuth);
    component.slotKey = 'game';
  });

  it('keeps selection persistent and blocks selections beyond the fallback limit', () => {
    const action = searchView();
    component.open(action);
    const fallbackCards = [card(2), card(3)];

    component.updateCards({ stack: [], top: fallbackCards, bottom: [], });

    expect(api.update).not.toHaveBeenCalled();
    expect(component.error).toContain('fallback candidate');

    const updated = {
      ...action, version: 1, selected: [1, 2], fallback: [viewCard(3)],
      selectedCards: [viewCard(1), viewCard(2)]
    };
    api.update.and.returnValue(of(updated));
    component.updateCards({ stack: [], top: [card(1), card(2)], bottom: [card(3)] });

    expect(api.update).toHaveBeenCalledWith(action, [1, 2]);
    expect(component.active?.version).toBe(1);
    expect(component.cards.top.map(selected => selected.gameInstanceId)).toEqual([1, 2]);
    expect(component.cards.bottom.map(candidate => candidate.gameInstanceId)).toEqual([3]);
  });

  it('submits without completing movement and prevents editing while awaiting review', () => {
    const action = searchView();
    component.actions = [action];
    component.open(action);
    const submitted = { ...action, version: 1, state: 'RESPONDED' };
    api.complete.and.returnValue(of(submitted));

    component.confirm();

    expect(api.complete).toHaveBeenCalledOnceWith(action);
    expect(component.actions).toEqual([submitted]);
    component.open(submitted);
    component.confirm();
    component.updateCards({ stack: [], top: [card(1)], bottom: [] });
    expect(api.complete).toHaveBeenCalledTimes(1);
    expect(api.update).not.toHaveBeenCalled();
  });

  it('opens the search dialog from its PrimeNG toast and submits a selection for review', fakeAsync(() => {
    const action = searchView();
    api.session.and.returnValue(of({ authenticated: true, seat: 1, hasProtectedSeats: true }));
    api.pending.and.returnValue(of([action]));
    api.complete.and.returnValue(of({ ...action, version: 1, state: 'RESPONDED' }));
    TestBed.configureTestingModule({
      imports: [GamePageModule],
      providers: [
        MessageService,
        { provide: SearchActionApiService, useValue: api },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: true } }
      ]
    });
    const toasts = TestBed.createComponent(GameToastsComponent);
    toasts.detectChanges();
    const fixture = TestBed.createComponent(SearchNotificationsComponent);
    fixture.componentInstance.slotKey = 'game';
    fixture.componentInstance.players = [new Player('Human', 1)];
    fixture.detectChanges();
    tick(0);
    fixture.detectChanges();
    tick(0);
    toasts.detectChanges();
    toasts.nativeElement.querySelector('.action-toast-info').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="dialog"]')).not.toBeNull();
    fixture.nativeElement.querySelector('.search-confirm').click();
    fixture.detectChanges();
    expect(api.complete).toHaveBeenCalledOnceWith(action);
    expect(fixture.nativeElement.querySelector('[role="dialog"]')).toBeNull();
    toasts.detectChanges();
    toasts.nativeElement.querySelector('.action-toast-info').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('awaiting administrator approval');
    fixture.destroy();
    toasts.destroy();
  }));

  function searchView(): SearchActionView {
    return {
      id: 8, slotKey: 'game', seat: 1, amount: 2, version: 0,
      options: {
        mode: 'FILTERED', textFilter: 'draw', types: [], searchFirstHalf: true,
        destination: 'HAND', reveal: false, shuffle: false, tapped: false
      },
      primary: [viewCard(1)], fallback: [viewCard(2), viewCard(3)], selectedCards: [],
      fallbackCandidateIds: [2, 3], fallbackLimit: 1, selected: [], stale: false, state: 'LEASED'
    };
  }

  function viewCard(id: number): SearchActionView['primary'][number] {
    return { id, name: `Card ${id}`, imagePath: null, typeLine: 'Creature', text: '' };
  }

  function card(id: number): Card {
    const result = new Card(`Card ${id}`, '', '', []);
    result.gameInstanceId = id;
    return result;
  }
});
