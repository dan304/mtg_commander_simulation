import { Component } from '@angular/core';

@Component({
  selector: 'app-game-page',
  templateUrl: './game-page.component.html',
  styleUrls: ['./game-page.component.scss']
})
export class GamePageComponent {
  title = 'Commander Game';
  
  // Mock data for demonstration
  currentPlayer = 1;
  currentPhase = 'Draw';
  turnNumber = 14;
  
  players = [
    { id: 1, life: 40, handSize: 7 },
    { id: 2, life: 40, handSize: 7 },
    { id: 3, life: 40, handSize: 7 },
    { id: 4, life: 40, handSize: 7 }
  ];

  battlefieldCards = [
    { name: 'Lightning Bolt', type: 'Instant', manaCost: '{R}', text: 'Deal 3 damage to any target.', power: 0, toughness: 0 },
    { name: 'Forest', type: 'Land', manaCost: '', text: 'Tap: Add 1 green mana to your mana pool.', power: 0, toughness: 0 },
    { name: 'Serra Angel', type: 'Creature', manaCost: '{3}{W}{W}', text: 'Flying, Vigilance', power: 4, toughness: 4 },
    { name: 'Counterspell', type: 'Instant', manaCost: '{U}{U}', text: 'Counter target spell.', power: 0, toughness: 0 }
  ];

  selectedCard = this.battlefieldCards[0];

  drawCard(playerId: number) {
    console.log(`Drawing card for player ${playerId}`);
  }

  playCard(playerId: number) {
    console.log(`Playing card for player ${playerId}`);
  }
}