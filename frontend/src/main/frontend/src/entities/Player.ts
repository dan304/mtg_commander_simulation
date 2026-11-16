import { Card } from './Card';

export class Player {
    public name: string;
    public playerId: number;
    public lifePoints: number;
    public hand: Card[];
    public lands: Card[];
    public deck: Card[];
    public graveyard: Card[];
    public battlefield: Card[];
    public exiled: Card[];
    public editmode: boolean = false;
    public commander: Card | null = null; // each player always has a commander, a legendary creature or planeswalker that starts in the command zone, can be played as if in hand

    constructor(name: string, playerId: number) {
        this.name = name;
        this.playerId = playerId;
        this.lifePoints = 40;
        this.hand = [];
        this.lands = [];
        this.deck = [];
        this.graveyard = [];
        this.battlefield = [];
        this.exiled = [];
    }

    public initTestData(): void {
        // TOD: add randomized commander test data , each of the 4 player ids needs a unique one

        this.hand = [
            new Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']),
            new Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant'])
        ];
        this.lands = [
            new Card('Forest', 'Tap: Add G.', '', ['Land']),
            new Card('Mountain', 'Tap: Add R.', '', ['Land'])
        ];
        this.battlefield = [
            new Card('Serra Angel', 'Flying, vigilance.', '{3}{W}{W}', ['Creature', 'Angel'], 4, 4),
        ];
        this.graveyard = [
            new Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant'])
        ];
        this.exiled = [
            new Card('Pacifism', 'Enchanted creature cannot attack or block.', '{1}{W}', ['Enchantment'])
        ];
    }

    public addLife(amount: number): void {
        this.lifePoints += amount;
    }

    public reduceLife(amount: number): void {
        this.lifePoints -= amount;
    }

    public setLifeTo(amount: number): void {
        this.lifePoints = amount;
    }

    drawFromTopOfDeck(): void {
        if (this.deck.length > 0) {
            const drawnCard = this.deck.shift(); // Remove the top card from the deck
            if (drawnCard) {
                this.hand.push(drawnCard); // Add the drawn card to the hand
            }
        } else {
            console.warn(`Player ${this.name} has no cards left in the deck to draw.`);
        }
    }
}