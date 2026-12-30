import { Card } from '../../../entities/Card';
import { CardAreaComponent } from './card-area.component';
import { Counter } from '../../../entities/Counter';
import { CounterType } from '../../../entities/CounterType';
import { CardBoxComponent } from '../card-box/card-box.component';
import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { CardArtPreviewCacheService } from '../card-art/card-art-preview-cache.service';

describe('CardAreaComponent exile visibility', () => {
  it('marks foretold cards face down and clears both flags when revealed', () => {
    const component = new CardBoxComponent();
    const card = new Card('Foretold card', '', '', []);
    component.card = card;
    const checkbox = document.createElement('input');

    checkbox.checked = true;
    const markForetold = new Event('change');
    checkbox.dispatchEvent(markForetold);
    component.setForetold(markForetold);

    expect(card.foretold).toBeTrue();
    expect(card.faceDown).toBeTrue();

    checkbox.checked = false;
    const reveal = new Event('change');
    checkbox.dispatchEvent(reveal);
    component.setFaceDown(reveal);

    expect(card.faceDown).toBeFalse();
    expect(card.foretold).toBeFalse();
  });

  it('hands battlefield plays from hand or command zone to the paid move without moving them itself', () => {
    const component = new CardAreaComponent({} as CardArtPreviewCacheService);
    const commander = new Card('Commander', '', '', []);
    commander.isCommander = true;
    const handCard = new Card('Hand card', '', '', []);
    component.areaKey = 'battlefield';
    component.playerId = 1;
    component.playerHand = [handCard];
    component.commandZoneCards = [commander];
    component.cards = [];
    const requested = jasmine.createSpy('playRequested');
    component.playRequested.subscribe(requested);

    component.onDialogSubmitted({ card: commander, token: null });
    component.onDialogSubmitted({ card: handCard, token: null, tapped: true });

    expect(requested.calls.allArgs()).toEqual([
      [jasmine.objectContaining({ card: commander, playerId: 1, area: 'commandZone' })],
      [jasmine.objectContaining({ card: handCard, playerId: 1, area: 'hand', tapped: true })]
    ]);
    expect(component.cards).toEqual([]);
    expect(component.playerHand).toEqual([handCard]);
    expect(component.commandZoneCards).toEqual([commander]);
  });

  describe('CardAreaComponent card boxes', () => {
    let artCache: jasmine.SpyObj<CardArtPreviewCacheService>;
    beforeEach(async () => {
      artCache = jasmine.createSpyObj('CardArtPreviewCacheService', ['get', 'discard']);
      artCache.get.and.returnValue({
        cached: false,
        image: of('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg"/%3E')
      });
      await TestBed.configureTestingModule({
        declarations: [CardAreaComponent, CardBoxComponent],
        imports: [CommonModule],
        providers: [{ provide: CardArtPreviewCacheService, useValue: artCache }],
        schemas: [NO_ERRORS_SCHEMA]
      }).compileComponents();
    });

    it('shows art after three seconds on first hover and one second when cached', fakeAsync(() => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const card = new Card('Preview', '', '', []);
      card.imagePath = 'preview.jpg';
      fixture.componentInstance.cards = [card];
      fixture.componentInstance.expanded = true;
      fixture.detectChanges();
      const box: HTMLElement = fixture.nativeElement.querySelector('app-card-box');
      box.dispatchEvent(new MouseEvent('mouseenter'));
      expect(artCache.get).toHaveBeenCalledOnceWith('preview.jpg');
      tick(2999);
      expect(fixture.componentInstance.artPreview).toBeNull();
      tick(1);
      fixture.detectChanges();
      expect(fixture.nativeElement.querySelector('.card-art-preview img')).not.toBeNull();
      const preview = (fixture.nativeElement.querySelector('.card-art-preview') as HTMLElement).getBoundingClientRect();
      expect(preview.right).toBeLessThanOrEqual(window.innerWidth);
      expect(preview.bottom).toBeLessThanOrEqual(window.innerHeight);
      card.faceDown = true;
      fixture.detectChanges();
      expect(fixture.nativeElement.querySelector('.card-art-preview')).toBeNull();
      card.faceDown = false;
      box.dispatchEvent(new MouseEvent('mouseleave'));
      expect(fixture.componentInstance.artPreview).toBeNull();
      artCache.get.and.returnValue({ cached: true, image: of('data:image/svg+xml,%3Csvg/%3E') });
      box.dispatchEvent(new MouseEvent('mouseenter'));
      tick(999);
      expect(fixture.componentInstance.artPreview).toBeNull();
      tick(1);
      expect(fixture.componentInstance.artPreview?.name).toBe('Preview');
      fixture.destroy();
    }));

    it('cancels previews on leave, scrolling or drag, and skips face-down or artless cards', fakeAsync(() => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const card = new Card('Preview', '', '', []);
      card.imagePath = 'preview.jpg';
      fixture.componentInstance.cards = [card];
      fixture.componentInstance.expanded = true;
      fixture.detectChanges();
      const box: HTMLElement = fixture.nativeElement.querySelector('app-card-box');
      const pending = new Subject<string>();
      artCache.get.and.returnValue({ cached: false, image: pending });
      box.dispatchEvent(new MouseEvent('mouseenter'));
      tick(3000);
      expect(fixture.componentInstance.artPreview?.loading).toBeTrue();
      box.dispatchEvent(new MouseEvent('mouseleave'));
      pending.next('data:image/svg+xml,%3Csvg/%3E');
      expect(fixture.componentInstance.artPreview).toBeNull();
      card.faceDown = true;
      box.dispatchEvent(new MouseEvent('mouseenter'));
      card.faceDown = false;
      card.imagePath = null;
      box.dispatchEvent(new MouseEvent('mouseenter'));
      expect(artCache.get).toHaveBeenCalledTimes(1);
      card.imagePath = 'preview.jpg';
      artCache.get.and.returnValue({ cached: true, image: of('data:image/svg+xml,%3Csvg/%3E') });
      box.dispatchEvent(new MouseEvent('mouseenter'));
      tick(1000);
      (fixture.nativeElement.querySelector('.card-strip') as HTMLElement).dispatchEvent(new Event('scroll'));
      expect(fixture.componentInstance.artPreview).toBeNull();
      box.dispatchEvent(new MouseEvent('mouseenter'));
      tick(1000);
      (box.querySelector('.card-box') as HTMLElement).dispatchEvent(new DragEvent('dragstart', { bubbles: true }));
      expect(fixture.componentInstance.artPreview).toBeNull();
      fixture.destroy();
    }));

    it('reports preview download failures', fakeAsync(() => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const card = new Card('Missing', '', '', []);
      card.imagePath = 'missing.jpg';
      fixture.componentInstance.cards = [card];
      fixture.componentInstance.expanded = true;
      artCache.get.and.returnValue({ cached: false, image: throwError(() => new Error('offline')) });
      fixture.detectChanges();
      (fixture.nativeElement.querySelector('app-card-box') as HTMLElement).dispatchEvent(new MouseEvent('mouseenter'));
      tick(3000);
      fixture.detectChanges();
      expect(fixture.nativeElement.querySelector('.card-art-preview').textContent).toContain('Could not load');
      fixture.destroy();
    }));

    it('preserves selection, keyboard and drag events with per-card flips', () => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const component = fixture.componentInstance;
      const first = new Card('First', '', '', []);
      const second = new Card('Second', '', '', []);
      first.imagePath = 'First art.jpg';
      component.cards = [first, second];
      component.selectedCard = first;
      first.attached = [second];
      component.expanded = true;
      component.playerId = 2;
      component.playerName = 'Alice';
      component.areaKey = 'battlefield';
      const selected = spyOn(component.cardSelected, 'emit');
      const dragged = spyOn(component.cardDragStarted, 'emit');
      const ended = spyOn(component.cardDragEnded, 'emit');
      fixture.detectChanges();

      const boxes: HTMLElement[] = Array.from(fixture.nativeElement.querySelectorAll('.card-box'));
      expect(boxes[0].classList.contains('selected-card')).toBeTrue();
      expect(boxes[1].classList.contains('attached-to-selected')).toBeTrue();
      expect(boxes[0].getAttribute('aria-label')).toBe('First owned by Alice');
      boxes[0].click();
      expect(selected).toHaveBeenCalledOnceWith(first);
      boxes[1].dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
      expect(selected).toHaveBeenCalledWith(second);

      const transfer = new DataTransfer();
      boxes[0].dispatchEvent(new DragEvent('dragstart', { bubbles: true, dataTransfer: transfer }));
      expect(dragged).toHaveBeenCalledOnceWith({ card: first, playerId: 2, area: 'battlefield' });
      expect(transfer.getData('text/plain')).toBe('2:battlefield');
      boxes[0].dispatchEvent(new DragEvent('dragend', { bubbles: true }));
      expect(ended).toHaveBeenCalled();

      const flip = boxes[0].querySelector<HTMLButtonElement>('.flip-button')!;
      selected.calls.reset();
      flip.click();
      fixture.detectChanges();
      expect(selected).not.toHaveBeenCalled();
      expect(boxes[0].querySelector('.card-art')).not.toBeNull();
      expect(boxes[1].querySelector('.card-name')).not.toBeNull();
    });

    it('marks only eligible cards in the current human hand', () => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const component = fixture.componentInstance;
      const eligible = new Card('Phyrexian spell', '', '{W/P}', ['Instant']);
      const ineligible = new Card('Other spell', '', '{3}', ['Sorcery']);
      component.cards = [eligible, ineligible];
      component.payLifePlayableCards = [eligible];
      component.areaKey = 'hand';
      component.isHumanPlayer = true;
      component.isCurrentPlayer = true;
      component.expanded = true;
      fixture.detectChanges();

      const boxes = () => Array.from(fixture.nativeElement.querySelectorAll('.card-box')) as HTMLElement[];
      expect(boxes()[0].classList.contains('pay-life-playable')).toBeTrue();
      expect(boxes()[1].classList.contains('pay-life-playable')).toBeFalse();

      component.isCurrentPlayer = false;
      fixture.detectChanges();
      expect(boxes().every(box => !box.classList.contains('pay-life-playable'))).toBeTrue();

      component.isCurrentPlayer = true;
      component.isHumanPlayer = false;
      fixture.detectChanges();
      expect(boxes().every(box => !box.classList.contains('pay-life-playable'))).toBeTrue();

      component.isHumanPlayer = true;
      component.areaKey = 'battlefield';
      fixture.detectChanges();
      expect(boxes().every(box => !box.classList.contains('pay-life-playable'))).toBeTrue();
    });

    it('applies bulk sides to mixed and newly visible cards while preserving individual flips', () => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const component = fixture.componentInstance;
      component.cards = [new Card('First', '', '', []), new Card('Second', '', '', [])];
      component.expanded = true;
      fixture.detectChanges();

      const boxes = () => Array.from(fixture.nativeElement.querySelectorAll('.card-box')) as HTMLElement[];
      boxes()[0].querySelector<HTMLButtonElement>('.flip-button')!.click();
      component.bulkArtSide = true;
      fixture.detectChanges();
      expect(boxes().every(box => box.classList.contains('art-side'))).toBeTrue();

      boxes()[0].querySelector<HTMLButtonElement>('.flip-button')!.click();
      fixture.detectChanges();
      expect(boxes()[0].classList.contains('art-side')).toBeFalse();
      expect(boxes()[1].classList.contains('art-side')).toBeTrue();

      component.expanded = false;
      fixture.detectChanges();
      component.bulkArtSide = false;
      component.expanded = true;
      fixture.detectChanges();
      expect(boxes().every(box => !box.classList.contains('art-side'))).toBeTrue();

      component.searchTerm = 'First';
      component.bulkArtSide = true;
      fixture.detectChanges();
      expect(boxes().length).toBe(1);
      component.searchTerm = '';
      fixture.detectChanges();
      expect(boxes().length).toBe(2);
      expect(boxes().every(box => box.classList.contains('art-side'))).toBeTrue();
    });

    it('overlaps upright neighbors by at most 30px on either side while keeping tilted cards inside the strip', () => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const component = fixture.componentInstance;
      const first = new Card('Tapped', '', '', []);
      const second = new Card('Tapped again', '', '', []);
      first.tapped = true;
      second.tapped = true;
      component.cards = [new Card('Left', '', '', []), first, second, new Card('Right', '', '', [])];
      component.expanded = true;
      fixture.detectChanges();
      const boxes: HTMLElement[] = Array.from(fixture.nativeElement.querySelectorAll('.card-box'));
      boxes[1].querySelector<HTMLButtonElement>('.flip-button')!.click();
      boxes[2].querySelector<HTMLButtonElement>('.flip-button')!.click();
      fixture.detectChanges();
      const matrix = new DOMMatrix(getComputedStyle(boxes[1]).transform);
      expect(Math.atan2(matrix.b, matrix.a) * 180 / Math.PI).toBeCloseTo(20, 1);
      const left = boxes[0].getBoundingClientRect();
      const tilted = boxes[1].getBoundingClientRect();
      const nextTilted = boxes[2].getBoundingClientRect();
      const right = boxes[3].getBoundingClientRect();
      const strip = (fixture.nativeElement.querySelector('.card-strip') as HTMLElement).getBoundingClientRect();
      expect(tilted.top).toBeGreaterThanOrEqual(strip.top);
      expect(tilted.bottom).toBeLessThanOrEqual(strip.bottom);
      expect(left.right - tilted.left).toBeGreaterThan(25);
      expect(left.right - tilted.left).toBeLessThanOrEqual(30);
      expect(nextTilted.right - right.left).toBeGreaterThan(25);
      expect(nextTilted.right - right.left).toBeLessThanOrEqual(30);
      expect(tilted.right).toBeLessThan(nextTilted.left);
      boxes[1].querySelector<HTMLButtonElement>('.flip-button')!.click();
      fixture.detectChanges();
      expect(boxes[1].getBoundingClientRect().left).toBeGreaterThan(boxes[0].getBoundingClientRect().right);
    });

    it('retains status, counters, attachments, exile flags and creature stats after extraction', () => {
      const fixture = TestBed.createComponent(CardAreaComponent);
      const component = fixture.componentInstance;
      const card = new Card('Creature', '', '{2}', ['Creature'], 2, 3);
      card.isToken = true;
      card.stackCount = 2;
      card.summoningSick = true;
      card.addCounter(new Counter(CounterType.PLUS_ONE_PLUS_ONE, 2, '+1/+1'));
      card.attached = [new Card('Sword', '', '', [])];
      component.cards = [card];
      component.areaKey = 'exiled';
      component.expanded = true;
      fixture.detectChanges();

      const box: HTMLElement = fixture.nativeElement.querySelector('.card-box');
      expect(box.querySelector('.token-stack-count')?.textContent).toContain('2');
      expect(box.querySelector('.summoning-sick-status')).not.toBeNull();
      expect(box.querySelector('[aria-label="Counters"]')?.textContent).toContain('+1/+1 (2)');
      expect(box.querySelector('[aria-label="Attached equipment and auras"]')?.textContent).toContain('Sword');
      expect(box.querySelector('.creature-stats')?.textContent).toContain('2 / 3');
      (box.querySelector('.stats-toggle') as HTMLElement).click();
      fixture.detectChanges();
      expect(box.querySelector('.creature-stats-additional')?.textContent).toContain('4 / 5');
      (box.querySelector('.tapped-status') as HTMLElement).click();
      expect(card.tapped).toBeTrue();
      const flags = box.querySelectorAll<HTMLInputElement>('.exile-flags input');
      flags[1].click();
      fixture.detectChanges();
      expect(card.foretold).toBeTrue();
      expect(card.faceDown).toBeTrue();
    });
  });

  describe('battlefield token stacks', () => {
    it('creates local copies of unsaved battlefield cards without making an immediate API request', () => {
      const component = new CardAreaComponent(jasmine.createSpyObj('CardArtPreviewCacheService', ['get', 'discard']));
      component.areaKey = 'battlefield';
      const source = new Card('Spirit', 'Flying', '', ['Creature', 'Spirit'], 1, 1);
      source.colour = ['Blue'];
      component.battlefieldCards = [source];
      spyOn(component.tokenCreateRequested, 'emit');
      component.onDialogSubmitted({
        card: null,
        token: {
          playerId: 1, copySource: source, copySourceInstanceId: null, legendary: false,
          name: '', power: '1', toughness: '1', colours: [], keywords: [], types: [],
          temporary: true, quantity: 2
        }
      });
      expect(component.cards.length).toBe(2);
      expect(component.cards.every(card => card.isToken && card.temporaryToken &&
        card.getText() === 'Flying' && card.colour[0] === 'Blue')).toBeTrue();
      expect(component.tokenCreateRequested.emit).not.toHaveBeenCalled();
    });

    it('groups only identical independent tokens and never drops unsaved cards', () => {
      const component = new CardAreaComponent(jasmine.createSpyObj('CardArtPreviewCacheService', ['get', 'discard']));
      component.areaKey = 'battlefield';
      const token = () => {
        const card = new Card('Spirit', 'Flying', '', ['Creature', 'Spirit'], 1, 1);
        card.isToken = true;
        card.colour = ['Blue'];
        return card;
      };
      const first = token(), second = token(), temporary = token(), differentKeyword = token();
      temporary.temporaryToken = true;
      differentKeyword.addCounter(new Counter(CounterType.PLUS_ONE_PLUS_ONE, 2, '+1/+1'));
      const ordinary = new Card('Spirit', '', '', []);
      component.cards = [first, second, temporary, differentKeyword, ordinary];
      expect(component.filteredCards).toEqual([first, temporary, differentKeyword, ordinary]);
      expect(first.stackCount).toBe(2);
      expect(component.filteredCards.length).toBe(4);
      expect(first.stackCount).toBe(2);
    });
  });
});
