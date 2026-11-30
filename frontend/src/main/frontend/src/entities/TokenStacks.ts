import { Card } from './Card';

function stackKey(card: Card): string {
  return JSON.stringify([
    card.getName(), card.getText(), card.getManaCost(), card.getPower(), card.getToughness(),
    [...card.getTypes()].sort(), [...card.colour].sort(), card.tapped, card.summoningSick,
    card.legendary, card.temporaryToken, card.faceDown, card.foretold,
    card.planeswalkerLoyalty, card.powerIncreaseFromText, card.toughnessIncreaseFromText,
    card.counters.map(c => [c.getType(), c.getName(), c.getAmount()]).sort(
      (a, b) => JSON.stringify(a).localeCompare(JSON.stringify(b)))
  ]);
}

export function tokenStack(cards: Card[], source: Card, battlefield: Card[] = cards): Card[] {
  if (!source.isToken || !cards.includes(source)) {
    return [];
  }
  const isAttached = (card: Card) =>
    card.attached.length > 0 || battlefield.some(other => other.attached.includes(card));
  if (isAttached(source)) {
    return [source];
  }
  const key = stackKey(source);
  return cards.filter(card => card.isToken && !isAttached(card) && stackKey(card) === key);
}
