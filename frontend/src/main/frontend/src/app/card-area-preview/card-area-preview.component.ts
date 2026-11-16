import { Component } from '@angular/core';
import { Card } from '../../entities/Card';

@Component({
    selector: 'app-card-area-preview',
    templateUrl: './card-area-preview.component.html',
    styleUrls: ['./card-area-preview.component.scss'],
    standalone: false
})
export class CardAreaPreviewComponent {
  cards: Card[] = [
    new Card('Sol Ring', 'Tap: Add two colorless mana.', '{1}', ['Artifact']),
    new Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']),
    new Card('Serra Angel', 'Flying, vigilance.', '{3}{W}{W}', ['Creature'], 4, 4),
    new Card('Llanowar Elves', 'Tap: Add G.', '{G}', ['Creature'], 1, 1),
    new Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant']),
    new Card('Command Tower', 'Add one mana of any color in your commander’s color identity.', '', ['Land']),
    new Card('Swords to Plowshares', 'Exile target creature.', '{W}', ['Instant']),
    new Card('Arcane Signet', 'Tap: Add one mana of any color in your commander’s color identity.', '{2}', ['Artifact']),
    new Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant']),
    new Card('Shivan Dragon', 'Flying. {R}: Shivan Dragon gets +1/+0 until end of turn.', '{4}{R}{R}', ['Creature'], 5, 5)
  ];

  selectedCard: Card | null = null;
  selectedPlayerName = '';

  selectCard(card: Card): void {
    this.selectedCard = card;
    this.selectedPlayerName = 'Demonstration';
  }
}
