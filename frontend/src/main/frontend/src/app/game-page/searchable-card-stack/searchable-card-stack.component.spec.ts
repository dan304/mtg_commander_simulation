import { Card } from '../../../entities/Card';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { SearchableCardStackComponent, ScryCards } from './searchable-card-stack.component';

describe('SearchableCardStackComponent', () => {
  let component: SearchableCardStackComponent;
  let cards: Card[];

  beforeEach(() => {
    component = new SearchableCardStackComponent();
    cards = Array.from({ length: 7 }, (_, index) => new Card(`Card ${index}`, '', '', []));
    component.cards = { stack: cards, top: [], bottom: [] };
    component.cardsChange.subscribe(next => component.cards = next);
  });

  describe('SearchableCardStackComponent template', () => {
    let fixture: ComponentFixture<SearchableCardStackComponent>;

    beforeEach(async () => {
      await TestBed.configureTestingModule({
        declarations: [SearchableCardStackComponent],
        imports: [FormsModule]
      }).compileComponents();
      fixture = TestBed.createComponent(SearchableCardStackComponent);
      fixture.componentInstance.cards = {
        stack: Array.from({ length: 6 }, (_, index) => new Card(`Card ${index}`, '', '', [])),
        top: [],
        bottom: []
      };
      fixture.detectChanges();
    });

    it('renders five stacked images and empty drop destinations', () => {
      const root: HTMLElement = fixture.nativeElement;
      expect(root.querySelectorAll('.pile-card').length).toBe(5);
      expect(root.querySelectorAll('.destination').length).toBe(2);
      expect(root.querySelectorAll('.pile-card[draggable="true"]').length).toBe(1);
    });
  });

  it('displays at most five cards and reveals the next card when the front is moved', () => {
    expect(component.visibleCards('stack')).toEqual(cards.slice(0, 5));
    component.move('stack', 'top');
    expect(component.visibleCards('stack')).toEqual(cards.slice(1, 6));
    expect(component.cards.top).toEqual([cards[0]]);
  });

  it('moves cards between all zones without changing the original arrays', () => {
    const original: ScryCards = component.cards;
    component.move('stack', 'top');
    component.move('top', 'bottom');
    component.move('bottom', 'stack');
    expect(component.cards.stack).toEqual(cards);
    expect(original.stack).toEqual(cards);
    expect(original.top).toEqual([]);
  });

  it('filters cards and brings a selected card to the front for ordering', () => {
    component.filters.stack = 'CARD 5';
    expect(component.filteredCards('stack')).toEqual([cards[5]]);
    component.selectCard('stack', 5);
    expect(component.cards.stack[0]).toBe(cards[5]);
    expect(component.cards.stack.slice(1)).toEqual(cards.filter(card => card !== cards[5]));
  });

  it('does not drop a card if its source changed after drag start', () => {
    component.startDrag({ dataTransfer: null } as DragEvent, 'stack');
    component.selectCard('stack', 2);
    component.drop({ preventDefault: () => undefined } as DragEvent, 'top');
    expect(component.cards.top).toEqual([]);
  });
});
