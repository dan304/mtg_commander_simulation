import { Component, OnInit } from '@angular/core';
import { Card } from '../../entities/Card';
import { Phase } from '../../entities/Phase';
import { Player } from '../../entities/Player';

@Component({
    selector: 'app-game-page',
    templateUrl: './game-page.component.html',
    styleUrls: ['./game-page.component.scss'],
    standalone: false
})
export class GamePageComponent implements OnInit {
  title: string = 'Commander Game';
  selectedCard: Card | null = null;
  battlefieldCards: Card[] = [];
  currentPlayer: number = 1;
  currentPhase: Phase = Phase.DRAW;
  turnNumber: number = 14;

  players: Player[] = [];
  selectedPlayerName: string = '';
  
  ngOnInit(): void {
    this.init();
  }

  init() {
    this.initialize4Players();
    this.battlefieldCards = this.players[0].battlefield;
  }

  selectCard(card: Card, playerName: string): void {
    this.selectedCard = card;
    this.selectedPlayerName = playerName;
  }

  togglePlayerEdit(player: Player): void {
    player.editmode = !player.editmode;
  }

  drawCard(playerId: number) {
    console.log(`Drawing card for player ${playerId}`);
  }

  playCard(playerId: number) {
    console.log(`Playing card for player ${playerId}`);
  }

  public initialize4Players():  void {
    this.players = [];
    for (let i = 1; i <= 4; i++) {
        const player = new Player(`Player ${i}`, i);
        player.initTestData();
        this.players.push(player);
    }
  }


}