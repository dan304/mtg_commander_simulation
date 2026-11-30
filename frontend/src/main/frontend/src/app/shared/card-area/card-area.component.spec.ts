import { Card } from '../../../entities/Card';
import { CardAreaComponent } from './card-area.component';
import { Counter } from '../../../entities/Counter';
import { CounterType } from '../../../entities/CounterType';

describe('CardAreaComponent exile visibility', () => {
  it('marks foretold cards face down and clears both flags when revealed', () => {
    const component = new CardAreaComponent();
    const card = new Card('Foretold card', '', '', []);
    const checkbox = document.createElement('input');

    checkbox.checked = true;
    const markForetold = new Event('change');
    checkbox.dispatchEvent(markForetold);
    component.setForetold(card, markForetold);

    expect(card.foretold).toBeTrue();
    expect(card.faceDown).toBeTrue();

    checkbox.checked = false;
    const reveal = new Event('change');
    checkbox.dispatchEvent(reveal);
    component.setFaceDown(card, reveal);

    expect(card.faceDown).toBeFalse();
    expect(card.foretold).toBeFalse();
  });

  describe('battlefield token stacks', () => {
    it('creates local copies of unsaved battlefield cards without making an immediate API request', () => {
      const component = new CardAreaComponent();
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
      const component = new CardAreaComponent();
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
