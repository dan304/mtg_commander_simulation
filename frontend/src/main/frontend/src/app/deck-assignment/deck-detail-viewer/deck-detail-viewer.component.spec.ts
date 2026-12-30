import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { Observable, of, Subject, throwError } from 'rxjs';
import { PreparedDeckApiService, PreparedDeckDetails } from '../../../services/PreparedDeckApiService';
import { ImportService, CardArtSyncResult } from '../../import.service';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { DeckDetailViewerComponent } from './deck-detail-viewer.component';

describe('DeckDetailViewerComponent card art', () => {
  let fixture: ComponentFixture<DeckDetailViewerComponent>;
  let component: DeckDetailViewerComponent;
  let decks: jasmine.SpyObj<PreparedDeckApiService>;
  let imports: jasmine.SpyObj<ImportService>;
  let admin: { isAdminAuthenticated: boolean; isAdminAuthenticated$: Observable<boolean> };
  const deck: PreparedDeckDetails = {
    id: 7, name: 'Deck', description: null,
    cards: [
      { id: 1, cardName: 'First', amount: 1, commander: false, basicLand: false, imagePath: 'first.jpg' },
      { id: 2, cardName: 'Second', amount: 1, commander: false, basicLand: false, imagePath: null }
    ]
  };
  const result: CardArtSyncResult = { downloaded: 1, reused: 0, skipped: 0, unmatched: 0, failed: 0, persisted: 1 };

  beforeEach(async () => {
    decks = jasmine.createSpyObj('PreparedDeckApiService', ['getDeckDetails', 'getDeckUsage']);
    imports = jasmine.createSpyObj('ImportService', ['syncDeckCardArt']);
    admin = { isAdminAuthenticated: true, isAdminAuthenticated$: of(true) };
    decks.getDeckDetails.and.returnValue(of(deck));
    decks.getDeckUsage.and.returnValue(of({ assignedPlayers: [], sessionTitles: [] }));
    await TestBed.configureTestingModule({
      declarations: [DeckDetailViewerComponent],
      imports: [FormsModule],
      providers: [
        { provide: PreparedDeckApiService, useValue: decks },
        { provide: ImportService, useValue: imports },
        { provide: AdminAuthService, useValue: admin }
      ]
    }).compileComponents();
    fixture = TestBed.createComponent(DeckDetailViewerComponent);
    component = fixture.componentInstance;
    component.deckId = 7;
    component.load();
    fixture.detectChanges();
  });

  afterEach(() => fixture.destroy());

  it('only shows art icons for available files and opens the preview after two seconds', fakeAsync(() => {
    const root: HTMLElement = fixture.nativeElement;
    const icons = root.querySelectorAll<HTMLButtonElement>('.art-icon');
    expect(icons.length).toBe(1);
    icons[0].dispatchEvent(new MouseEvent('mouseenter'));
    tick(1999);
    fixture.detectChanges();
    expect(root.querySelector('.card-art-preview')).toBeNull();
    tick(1);
    fixture.detectChanges();
    expect(root.querySelector<HTMLImageElement>('.card-art-preview img')?.src).toContain('first.jpg');
    const preview = root.querySelector<HTMLElement>('.card-art-preview')!.getBoundingClientRect();
    const expectedWidth = Math.min(375, window.innerWidth - 16, (window.innerHeight - 16) * 5 / 7);
    expect(preview.width).toBeCloseTo(expectedWidth, 0);
    expect(preview.height).toBeCloseTo(expectedWidth * 7 / 5, 0);
    expect(preview.right).toBeLessThanOrEqual(window.innerWidth);
    expect(preview.bottom).toBeLessThanOrEqual(window.innerHeight);
    icons[0].dispatchEvent(new MouseEvent('mouseleave'));
    fixture.detectChanges();
    expect(root.querySelector('.card-art-preview')).toBeNull();
  }));

  it('shows both sides of a double-faced card next to each other', fakeAsync(() => {
    component.cards[0].backImagePath = 'first-back.jpg';
    fixture.nativeElement.querySelector('.art-icon').dispatchEvent(new MouseEvent('mouseenter'));
    tick(2000);
    fixture.detectChanges();
    const images: HTMLImageElement[] = Array.from(fixture.nativeElement.querySelectorAll('.card-art-preview img'));
    expect(images.map(image => image.src.split('/').pop())).toEqual(['first.jpg', 'first-back.jpg']);
    const [front, back] = images.map(image => image.getBoundingClientRect());
    expect(back.top).toBeCloseTo(front.top, 0);
    expect(back.left).toBeGreaterThanOrEqual(front.right);
    expect(back.right).toBeLessThanOrEqual(window.innerWidth);
  }));

  it('cancels the delayed preview when the pointer leaves early', fakeAsync(() => {
    const icon = fixture.nativeElement.querySelector('.art-icon') as HTMLElement;
    icon.dispatchEvent(new MouseEvent('mouseenter'));
    tick(1000);
    icon.dispatchEvent(new MouseEvent('mouseleave'));
    tick(1000);
    expect(component.preview).toBeNull();
  }));

  it('refreshes only artwork after a deck-scoped sync and keeps unsaved edits', () => {
    const request = new Subject<CardArtSyncResult>();
    imports.syncDeckCardArt.and.returnValue(request);
    decks.getDeckDetails.and.returnValue(of({
      ...deck, cards: deck.cards.map(card => ({ ...card, imagePath: 'new.jpg' }))
    }));
    component.name = 'Unsaved name';
    component.changeAmount(component.cards[0], 2);
    component.syncCardArt();
    component.syncCardArt();
    expect(imports.syncDeckCardArt).toHaveBeenCalledOnceWith(7);
    expect(component.isSyncingArt).toBeTrue();
    request.next(result);
    request.complete();
    expect(component.cards[0].imagePath).toBe('new.jpg');
    expect(component.cards[0].amount).toBe(2);
    expect(component.name).toBe('Unsaved name');
    expect(component.cardsChanged).toBeTrue();
    expect(component.statusMessage).toContain('1 downloaded');
    expect(component.isSyncingArt).toBeFalse();
  });

  it('reports synchronization failures', () => {
    imports.syncDeckCardArt.and.returnValue(throwError(() => new Error('offline')));
    component.syncCardArt();
    expect(component.errorMessage).toContain('offline');
    expect(component.isSyncingArt).toBeFalse();
  });

  it('prevents synchronization when the admin is not signed in', () => {
    admin.isAdminAuthenticated = false;
    admin.isAdminAuthenticated$ = of(false);
    fixture.detectChanges();
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.dialog-actions .save-button');
    expect(button.disabled).toBeTrue();
    component.syncCardArt();
    expect(imports.syncDeckCardArt).not.toHaveBeenCalled();
  });
});
