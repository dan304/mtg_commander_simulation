import { Card } from './Card';

export class Player {
    public name: string;
    public playerId: number;
    public lifePoints: number;
    public hand: Card[];
    public lands: Card[];
    public deck: Card[];
    public graveyard: Card[];
    public battlefield: Card[] = [];
    public exiled: Card[];
    public editmode: boolean = false;
    public commander: Card | null = null; // each player always has a commander, a legendary creature or planeswalker that starts in the command zone, can be played as if in hand
    public commandZone: Card[] = [];
    public poisonCounters = 0;
    public commanderDamageByPlayerId: Record<number, number> = {};
    public humanPlayer: boolean = true; // if false, this player is an AI player, and will have its own logic to play cards and make decisions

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
        this.commandZone = [];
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
        this.deck = [
            new Card('Forest', 'Tap: Add G.', '', ['Land']),
            new Card('Mountain', 'Tap: Add R.', '', ['Land']),
            new Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']),
            new Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant']),
            new Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant']),
            new Card('Sol Ring', 'Tap: Add two colorless mana.', '{1}', ['Artifact']),
            new Card('Command Tower', 'Add one mana of any color in your commander’s color identity.', '', ['Land']),
            new Card('Arcane Signet', 'Tap: Add one mana of any color in your commander’s color identity.', '{2}', ['Artifact']),
            new Card('Pacifism', 'Enchanted creature cannot attack or block.', '{1}{W}', ['Enchantment']),
            new Card('Shivan Dragon', 'Flying. {R}: Shivan Dragon gets +1/+0 until end of turn.', '{4}{R}{R}', ['Creature'], 5, 5)
        ];
        this.commander = new Card(
            `${this.name}'s Commander`,
            'Demo commander card for interaction testing.',
            '{2}{G}',
            ['Legendary', 'Creature'],
            3,
            3
        );
        this.commander.isCommander = true;
        this.commander.legendary = true;
        this.commander.inCommanderZone = true;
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