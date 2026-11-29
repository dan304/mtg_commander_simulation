import { Card } from '../../../entities/Card';
import { CardAreaComponent } from './card-area.component';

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
});
