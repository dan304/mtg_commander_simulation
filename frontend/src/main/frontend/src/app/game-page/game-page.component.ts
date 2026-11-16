import { Component, OnInit } from '@angular/core';
import { Card } from '../../entities/Card';
import { PlayerService } from '../../services/PlayerService';
import { Player } from '../../entities/Player';
import { Counter } from '../../entities/Counter';
import { CounterType } from '../../entities/CounterType';
import { Phase } from '../../entities/Phase';

type PlayerInteraction = 'draw' | 'poison' | 'commander-damage' | 'life' | 'hand' | 'scry' | 'surveil';
type TopCardDestination = 'top' | 'bottom' | 'graveyard';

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
  turnNumber: number = 14;

  players: Player[] = [];
  selectedPlayerName: string = '';
  interactionMenuPlayerId: number | null = null;
  interactionPlayer: Player | null = null;
  activeInteraction: PlayerInteraction | null = null;
  interactionAmount = 1;
  interactionError = '';
  commanderDamageSourcePlayerId: number | null = null;
  selectedDeckCard: Card | null = null;
  interactionPreviewCards: Card[] = [];
  interactionCardDestinations: TopCardDestination[] = [];
  playerService: PlayerService = new PlayerService();
  
  ngOnInit(): void {
    this.init();
  }

  init() {
    this.playerService.initialize4Players();
    this.players = this.playerService.getPlayers();
  }

  selectCard(card: Card, playerName: string): void {
    this.selectedCard = card;
    this.selectedPlayerName = playerName;
  }

  togglePlayerEdit(player: Player): void {
    player.editmode = !player.editmode;
  }

  toggleInteractionMenu(player: Player): void {
    this.interactionMenuPlayerId = this.interactionMenuPlayerId === player.playerId
      ? null
      : player.playerId;
  }

  openInteraction(player: Player, interaction: PlayerInteraction): void {
    this.interactionMenuPlayerId = null;
    this.interactionPlayer = player;
    this.activeInteraction = interaction;
    this.interactionAmount = interaction === 'life'
      ? player.lifePoints
      : interaction === 'poison'
        ? player.poisonCounters
        : 1;
    this.interactionError = '';
    this.selectedDeckCard = player.deck[0] ?? null;
    this.interactionPreviewCards = [];
    this.interactionCardDestinations = [];
    this.commanderDamageSourcePlayerId = this.players.find(
      opponent => opponent.playerId !== player.playerId
    )?.playerId ?? null;

    if (interaction === 'commander-damage' && this.commanderDamageSourcePlayerId !== null) {
      this.interactionAmount =
        player.commanderDamageByPlayerId[this.commanderDamageSourcePlayerId] ?? 0;
    }

    if (interaction === 'scry' || interaction === 'surveil') {
      this.refreshTopCardPreview();
    }
  }

  getInteractionTitle(): string {
    switch (this.activeInteraction) {
      case 'draw': return 'Draw Cards';
      case 'poison': return 'Set Poison Counters';
      case 'commander-damage': return 'Set Commander Damage';
      case 'life': return 'Set Life';
      case 'hand': return 'Edit Hand';
      case 'scry': return 'Scry';
      case 'surveil': return 'Surveil';
      default: return 'Player Interaction';
    }
  }

  getCommanderTooltip(commander: Card | null): string {
    if (!commander) {
      return '';
    }
    return `${commander.getName()}\nMana cost: ${commander.getManaCost() || 'None'}\n` +
      `Commander mana tax: ${commander.commanderManaTax}\n${commander.getText()}`;
  }

  selectCommander(player: Player): void {
    if (!player.commander) {
      return;
    }
    this.selectCard(player.commander, player.name);
  }

  closeInteraction(): void {
    this.activeInteraction = null;
    this.interactionPlayer = null;
    this.interactionError = '';
  }

  applyInteraction(): void {
    const player = this.interactionPlayer;
    if (!player || !this.activeInteraction) {
      return;
    }

    switch (this.activeInteraction) {
      case 'draw': {
        const amount = this.getInteractionAmount(1, 999);
        if (amount === null) {
          return;
        }
        const drawCount = Math.min(amount, player.deck.length);
        if (drawCount === 0) {
          this.interactionError = 'There are no cards left in this player’s deck.';
          return;
        }
        for (let i = 0; i < drawCount; i++) {
          const card = player.deck.shift();
          if (card) {
            player.hand.push(card);
          }
        }
        if (drawCount < amount) {
          this.interactionError = `Only ${drawCount} card(s) were available in the deck.`;
          return;
        }
        this.closeInteraction();
        return;
      }
      case 'poison': {
        const amount = this.getInteractionAmount(0, 999);
        if (amount === null) {
          return;
        }
        player.poisonCounters = amount;
        this.closeInteraction();
        return;
      }
      case 'commander-damage': {
        const amount = this.getInteractionAmount(0, 999);
        const sourceId = this.commanderDamageSourcePlayerId;
        if (amount === null) {
          return;
        }
        if (sourceId === null || sourceId === player.playerId) {
          this.interactionError = 'Choose another player as the commander damage source.';
          return;
        }
        player.commanderDamageByPlayerId[sourceId] = amount;
        this.closeInteraction();
        return;
      }
      case 'life': {
        const amount = this.getInteractionAmount(-999, 999);
        if (amount === null) {
          return;
        }
        player.setLifeTo(amount);
        this.closeInteraction();
        return;
      }
      case 'scry':
      case 'surveil':
        if (this.applyTopCardAction(player, this.activeInteraction)) {
          this.closeInteraction();
        }
        return;
      case 'hand':
        return;
    }
  }

  refreshTopCardPreview(): void {
    const player = this.interactionPlayer;
    const count = Number.isInteger(this.interactionAmount) && this.interactionAmount > 0
      ? this.interactionAmount
      : 0;
    this.interactionPreviewCards = player ? player.deck.slice(0, count) : [];
    this.interactionCardDestinations = this.interactionPreviewCards.map(() => 'top');
  }

  moveHandCardToDeck(player: Player, card: Card): void {
    const cardIndex = player.hand.indexOf(card);
    if (cardIndex === -1) {
      return;
    }
    const [movedCard] = player.hand.splice(cardIndex, 1);
    if (movedCard) {
      player.deck.unshift(movedCard);
      if (!this.selectedDeckCard) {
        this.selectedDeckCard = movedCard;
      }
    }
  }

  moveDeckCardToHand(): void {
    const player = this.interactionPlayer;
    if (!player || !this.selectedDeckCard) {
      return;
    }
    const cardIndex = player.deck.indexOf(this.selectedDeckCard);
    if (cardIndex === -1) {
      this.selectedDeckCard = null;
      return;
    }
    const [movedCard] = player.deck.splice(cardIndex, 1);
    if (movedCard) {
      player.hand.push(movedCard);
    }
    this.selectedDeckCard = player.deck[0] ?? null;
  }

  private getInteractionAmount(minimum: number, maximum: number): number | null {
    if (!Number.isInteger(this.interactionAmount) ||
        this.interactionAmount < minimum ||
        this.interactionAmount > maximum) {
      this.interactionError = `Enter a whole number between ${minimum} and ${maximum}.`;
      return null;
    }
    this.interactionError = '';
    return this.interactionAmount;
  }

  private applyTopCardAction(player: Player, action: 'scry' | 'surveil'): boolean {
    const maximum = player.deck.length;
    if (maximum === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }
    const amount = this.getInteractionAmount(1, maximum);
    if (amount === null) {
      return false;
    }

    const inspectedCards = player.deck.splice(0, Math.min(amount, this.interactionPreviewCards.length));
    if (inspectedCards.length === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }

    const cardsToKeepOnTop: Card[] = [];
    const cardsToPutOnBottom: Card[] = [];
    const cardsToPutInGraveyard: Card[] = [];
    inspectedCards.forEach((card, index) => {
      const destination = this.interactionCardDestinations[index] ?? 'top';
      if (destination === 'bottom') {
        cardsToPutOnBottom.push(card);
      } else if (destination === 'graveyard' && action === 'surveil') {
        cardsToPutInGraveyard.push(card);
      } else {
        cardsToKeepOnTop.push(card);
      }
    });

    player.deck = [...cardsToKeepOnTop, ...player.deck, ...cardsToPutOnBottom];
    player.graveyard.push(...cardsToPutInGraveyard);
    return true;
  }

  drawCard(playerId: number) {
    console.log(`Drawing card for player ${playerId}`);
  }

  playCard(playerId: number) {
    console.log(`Playing card for player ${playerId}`);
  }

  nextTurn() {
    this.currentPlayer = (this.currentPlayer % this.players.length) + 1;
  }

  setPhase(phase: Phase) {
    console.log(`Setting phase to ${phase}`);
    if (phase === Phase.UPKEEP) {
      this.playerService.getPlayerBattlefieldById(this.currentPlayer).forEach(card => {
        if (card.tapped) {
          if(card.counters.some(counter => counter.getType() === CounterType.STUN)) {
            card.reduceCounterAmount(CounterType.STUN, 1);
          }else {
            card.tapped = false;
          }
        }
        if(card.getTypes().includes('Saga')) {
          card.addCounter(new Counter(CounterType.SAGA, 1, 'Saga Counter'));
        }
      });
    }
  }
}