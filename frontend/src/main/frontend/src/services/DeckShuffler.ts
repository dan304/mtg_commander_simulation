/**
 * Shuffles a deck with the same move-by-random-steps algorithm as the backend
 * FreshGameInitializer: every card is moved forward by 1..size positions (wrapping around).
 */
export function shuffleDeck<T>(deck: T[], randomSteps: (size: number) => number = size => 1 + Math.floor(Math.random() * size)): T[] {
  const size = deck.length;
  const shuffled = [...deck];
  for (const card of deck) {
    const currentPosition = shuffled.indexOf(card);
    const targetPosition = (currentPosition + randomSteps(size)) % size;
    shuffled.splice(targetPosition, 0, shuffled.splice(currentPosition, 1)[0]);
  }
  return shuffled;
}
