import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';

export type CardAreaKey = 'hand' | 'battlefield' | 'graveyard' | 'exiled' | 'lands';

export interface CardDragStartedEvent {
  card: Card;
  playerId: number;
  area: CardAreaKey;
}

export interface CardDropTargetEvent {
  playerId: number;
  area: CardAreaKey;
}

export interface CreateTokenEvent {
  playerId: number;
  copySourceInstanceId: number | null;
  legendary: boolean;
  name: string;
  power: string;
  toughness: string;
  colours: string[];
  keywords: string[];
  types: string[];
  temporary: boolean;
  quantity: number;
}

@Component({
    selector: 'app-card-area',
    templateUrl: './card-area.component.html',
    styleUrls: ['./card-area.component.scss'],
    standalone: false
})
export class CardAreaComponent {
  private static nextPlayOptionsId = 0;

  @Input() areaTitle = 'Cards';
  @Input() areaKey: CardAreaKey = 'hand';
  @Input() playerId = 0;
  @Input() playerName = '';
  @Input() cards: Card[] = [];
  @Input() playerHand: Card[] = [];
  @Input() playerDeck: Card[] = [];
  @Input() expanded = false;
  @Input() selectedCard: Card | null = null;
  @Input() battlefieldCards: Card[] = [];
  @Output() cardSelected = new EventEmitter<Card>();
  @Output() cardDragStarted = new EventEmitter<CardDragStartedEvent>();
  @Output() cardDragEnded = new EventEmitter<void>();
  @Output() cardDropped = new EventEmitter<CardDropTargetEvent>();
  @Output() cardPlayed = new EventEmitter<CardAreaKey>();
  @Output() tokenCreateRequested = new EventEmitter<CreateTokenEvent>();

  readonly playOptionsId = `card-area-play-options-${CardAreaComponent.nextPlayOptionsId++}`;
  searchTerm = '';
  isDragOver = false;
  showPlayDialog = false;
  playCardName = '';
  playFromDeck = false;
  playAsToken = false;
  playTapped = false;
  playError = '';
  tokenMode: 'copy' | 'custom' = 'custom';
  tokenCopySource: Card | null = null;
  tokenLegendary = false;
  tokenName = '';
  tokenPower = '1';
  tokenToughness = '1';
  tokenColours: string[] = [];
  tokenKeywords: string[] = [];
  tokenTypes: string[] = ['Creature'];
  tokenTemporary = false;
  tokenQuantity = 1;
  readonly tokenColourOptions = ['White', 'Blue', 'Black', 'Red', 'Green', 'Colourless'];
  readonly tokenKeywordOptions = ['Flying', 'Deathtouch', 'Trample', 'Lifelink', 'Vigilance', 'Haste', 'Indestructible'];
  readonly tokenTypeOptions = ['Creature', 'Soldier', 'Knight', 'Squirrel', 'Spirit', 'Hero', 'Bird', 'Angel'];

  get playSourceCards(): Card[] {
    return this.playFromDeck ? this.playerDeck : this.playerHand;
  }

  get playCardNames(): string[] {
    return [...new Set(this.playSourceCards.map(card => card.getName()))];
  }

  get canAddSelectedCard(): boolean {
    return this.findSelectedPlayCard() !== null;
  }

  get filteredCards(): Card[] {
    const searchTerm = this.searchTerm.trim().toLocaleLowerCase();
    const matches = this.cards.filter(card =>
      card.getName().toLocaleLowerCase().includes(searchTerm)
    );
    if (this.areaKey !== 'battlefield') {
      return matches;
    }
    const stacks = new Map<string, Card>();
    for (const card of matches) {
      if (!card.isToken || card.attached.length > 0) {
        stacks.set(`single:${card.gameInstanceId ?? card.getName()}`, card);
        continue;
      }
      const key = [
        card.getName(),
        card.getPower(),
        card.getToughness(),
        card.getTypes().join('|'),
        card.colour.join('|'),
        card.tapped ? 'tapped' : 'untapped',
        card.counters.map(c => `${c.getType()}:${c.getName()}:${c.getAmount()}`).sort().join('|')
      ].join('§');
      const existing = stacks.get(key);
      if (existing) {
        existing.stackCount += 1;
        if (existing.gameInstanceId != null) {
          existing.stackInstanceIds.push(existing.gameInstanceId);
        }
        if (card.gameInstanceId != null) {
          existing.stackInstanceIds.push(card.gameInstanceId);
        }
      } else {
        card.stackCount = 1;
        card.stackInstanceIds = card.gameInstanceId == null ? [] : [card.gameInstanceId];
        stacks.set(key, card);
      }
    }
    return [...stacks.values()];
  }

  updateSearch(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.searchTerm = target.value;
    }
  }

  isCreature(card: Card): boolean {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }

  selectCard(card: Card): void {
    this.cardSelected.emit(card);
  }

  toggleRawStats(card: Card): void {
    card.rawStats = !card.rawStats;
  }

  setFaceDown(card: Card, event: Event): void {
    const input = event.target as HTMLInputElement;
    card.faceDown = input.checked;
    if (!card.faceDown) {
      card.foretold = false;
    }
  }

  setForetold(card: Card, event: Event): void {
    const input = event.target as HTMLInputElement;
    card.foretold = input.checked;
    if (card.foretold) {
      card.faceDown = true;
    }
  }

  isSelected(card: Card): boolean {
    return this.selectedCard === card;
  }

  isAttachedToSelected(card: Card): boolean {
    return this.selectedCard?.attached.includes(card) ?? false;
  }

  openPlayDialog(): void {
    this.playCardName = '';
    this.playFromDeck = false;
    this.playAsToken = false;
    this.playTapped = false;
    this.playError = '';
    this.tokenMode = 'custom';
    this.tokenCopySource = null;
    this.tokenLegendary = false;
    this.tokenName = '';
    this.tokenPower = '1';
    this.tokenToughness = '1';
    this.tokenColours = [];
    this.tokenKeywords = [];
    this.tokenTypes = ['Creature'];
    this.tokenTemporary = false;
    this.tokenQuantity = 1;
    this.showPlayDialog = true;
  }

  onPlaySourceChanged(): void {
    this.playCardName = '';
    this.playError = '';
  }

  addSelectedPlayCard(): void {
    const card = this.findSelectedPlayCard();
    if (!card) {
      this.playError = 'Select a card name from the suggestions.';
      return;
    }

    const sourceCards = this.playSourceCards;
    const cardIndex = sourceCards.indexOf(card);
    if (cardIndex === -1) {
      this.playError = 'The selected card is no longer in the source area.';
      return;
    }

    sourceCards.splice(cardIndex, 1);
    card.isToken = this.playAsToken;
    card.tapped = this.playTapped;
    if (this.areaKey === 'battlefield') {
      card.applySummoningSickness();
    }
    this.cards.push(card);
    this.cardPlayed.emit(this.areaKey);
    this.closePlayDialog();
  }

  closePlayDialog(): void {
    this.showPlayDialog = false;
    this.playCardName = '';
    this.playError = '';
  }

  createToken(): void {
    if (this.tokenMode === 'copy' && !this.tokenCopySource) {
      this.playError = 'Select an existing battlefield card to copy.';
      return;
    }
    if (this.tokenMode === 'custom' && !this.tokenName.trim()) {
      this.playError = 'Enter a token name.';
      return;
    }
    if (!Number.isInteger(this.tokenQuantity) || this.tokenQuantity < 1 || this.tokenQuantity > 99) {
      this.playError = 'Quantity must be from 1 to 99.';
      return;
    }
    if (this.tokenMode === 'custom'
        && (!/^[0-9]$/.test(this.tokenPower) || !/^[0-9]$/.test(this.tokenToughness))) {
      this.playError = 'Power and toughness must be one digit.';
      return;
    }

    this.tokenCreateRequested.emit({
      playerId: this.playerId,
      copySourceInstanceId: this.tokenMode === 'copy'
        ? this.tokenCopySource?.gameInstanceId ?? null
        : null,
      legendary: this.tokenLegendary,
      name: this.tokenMode === 'custom' ? this.tokenName.trim() : '',
      power: this.tokenPower,
      toughness: this.tokenToughness,
      colours: this.tokenColours,
      keywords: this.tokenKeywords,
      types: this.tokenTypes,
      temporary: this.tokenTemporary,
      quantity: this.tokenQuantity
    });
  }

  private findSelectedPlayCard(): Card | null {
    const selectedName = this.playCardName.trim();
    return selectedName
      ? this.playSourceCards.find(card => card.getName() === selectedName) ?? null
      : null;
  }

  startCardDrag(event: DragEvent, card: Card): void {
    if (this.playerId <= 0) {
      event.preventDefault();
      return;
    }

    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', `${this.playerId}:${this.areaKey}`);
    }
    this.cardDragStarted.emit({
      card,
      playerId: this.playerId,
      area: this.areaKey
    });
  }

  endCardDrag(): void {
    this.cardDragEnded.emit();
  }

  allowCardDrop(event: DragEvent): void {
    if (this.playerId <= 0) {
      return;
    }

    event.preventDefault();
    if (event.dataTransfer) {
      event.dataTransfer.dropEffect = 'move';
    }
  }

  enterCardDropArea(event: DragEvent): void {
    if (this.playerId > 0) {
      event.preventDefault();
      this.isDragOver = true;
    }
  }

  leaveCardDropArea(): void {
    this.isDragOver = false;
  }

  dropCard(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver = false;
    if (this.playerId > 0) {
      this.cardDropped.emit({
        playerId: this.playerId,
        area: this.areaKey
      });
    }
  }

  calculateFullPower(card: Card): number {
    return card.getModifiedPower();
  }

  calculateFullToughness(card: Card): number {
    return card.getModifiedToughness();
  }
}
