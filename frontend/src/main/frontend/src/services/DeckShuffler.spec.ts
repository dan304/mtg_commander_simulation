import { shuffleDeck } from './DeckShuffler';

describe('shuffleDeck', () => {
  it('keeps every card, leaves the input untouched and reorders with the given steps', () => {
    const deck = ['a', 'b', 'c', 'd'];
    const shuffled = shuffleDeck(deck, () => 2);
    expect(deck).toEqual(['a', 'b', 'c', 'd']);
    expect([...shuffled].sort()).toEqual(['a', 'b', 'c', 'd']);
    expect(shuffled).not.toEqual(deck);
  });

  it('handles an empty deck', () => {
    expect(shuffleDeck([])).toEqual([]);
  });
});
