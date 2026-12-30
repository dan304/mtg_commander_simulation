import { Component } from '@angular/core';
import { Card } from '../../entities/Card';
import { ScryCards } from '../game-page/searchable-card-stack/searchable-card-stack.component';

function withArt(card: Card, imagePath: string): Card {
  card.imagePath = imagePath;
  return card;
}

function serahFarron(): Card {
  const art = 'Serah Farron __ Crystallized Serah-62fa74c0-43ae-445c-8039-ca9d00e9709a';
  const discount = 'The first legendary creature spell you cast each turn costs {2} less to cast.\n';
  const card = new Card('Serah Farron', '', '', []);
  card.faces = [
    {
      name: 'Serah Farron', manaCost: '{1}{G}{W}', typeLine: 'Legendary Creature — Human Citizen',
      text: discount + 'At the beginning of combat on your turn, if you control two or more other legendary '
        + 'creatures, you may transform Serah Farron.',
      power: '2', toughness: '2', imagePath: `${art}.jpg`
    },
    {
      name: 'Crystallized Serah', manaCost: '', typeLine: 'Legendary Artifact',
      text: discount + 'Legendary creatures you control get +2/+2.',
      power: null, toughness: null, imagePath: `${art}-back.jpg`
    }
  ];
  card.showFace(true);
  return card;
}

@Component({
  selector: 'app-card-area-preview',
  templateUrl: './card-area-preview.component.html',
  styleUrls: ['./card-area-preview.component.scss'],
  standalone: false
})
export class CardAreaPreviewComponent {
  stackCards: ScryCards = {
    stack: [
      withArt(new Card('Aerith Gainsborough', 'Lifelink', '{2}{W}', ['Creature'], 2, 2),
        'Aerith Gainsborough-024a8033-fb41-40a4-b71d-0aa533e0f378.jpg'),
      withArt(new Card('Ambrosia Whiteheart', 'Flash', '{1}{W}', ['Creature'], 2, 2),
        'Ambrosia Whiteheart-2ecefb14-23a2-44f4-a3aa-63c246f744e1.jpg'),
      withArt(new Card('Anguished Unmaking', 'Exile target nonland permanent. You lose 3 life.', '{1}{W}{B}', ['Instant']),
        'Anguished Unmaking-02b70ca0-a20f-467e-8db5-98e948d9759f.jpg'),
      withArt(new Card('Arcane Sanctum', 'This land enters tapped.', '', ['Land']),
        'Arcane Sanctum-0fb3ec17-33a5-4b8e-bb01-0e6aef942d9b.jpg'),
      withArt(new Card('Arcane Signet', 'Tap: Add one mana of any color.', '{2}', ['Artifact']),
        'Arcane Signet-01b186af-8825-4257-80fd-9c1ecdb21414.jpg')
    ],
    top: [],
    bottom: []
  };

  doubleFacedCards: Card[] = [serahFarron()];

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
