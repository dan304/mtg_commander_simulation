import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import { CounterType } from 'src/entities/CounterType';
import { PlayerService } from '../../../services/PlayerService';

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

@Component({
    selector: 'app-card-area',
    templateUrl: './card-area.component.html',
    styleUrls: ['./card-area.component.scss'],
    standalone: false
})
export class CardAreaComponent {
  @Input() areaTitle = 'Cards';
  @Input() areaKey: CardAreaKey = 'hand';
  @Input() playerId = 0;
  @Input() playerName = '';
  @Input() cards: Card[] = [];
  @Input() expanded = false;
  @Input() selectedCard: Card | null = null;
  @Output() cardSelected = new EventEmitter<Card>();
  @Output() cardDragStarted = new EventEmitter<CardDragStartedEvent>();
  @Output() cardDragEnded = new EventEmitter<void>();
  @Output() cardDropped = new EventEmitter<CardDropTargetEvent>();

  playerService: PlayerService = new PlayerService();
  searchTerm = '';
  isDragOver = false;

  get filteredCards(): Card[] {
    const searchTerm = this.searchTerm.trim().toLocaleLowerCase();
    return this.cards.filter(card =>
      card.getName().toLocaleLowerCase().includes(searchTerm)
    );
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

  isAttachedToSelected(card: Card): boolean {
    return this.selectedCard?.attached.includes(card) ?? false;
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
    let rawPower = card.getPower();

    for(const counter of card.counters) {
      if(counter.getType() === CounterType.PLUS_ONE_PLUS_ONE) {
        rawPower += counter.getAmount();
      } else if(counter.getType() === CounterType.MINUS_ONE_MINUS_ONE) {
        rawPower -= counter.getAmount();
      }

      for(const attachedCard of card.attached) {
        rawPower += attachedCard.getPowerIncreaseFromText();
      }

    }

    return rawPower;
  }

  calculateFullToughness(card: Card): number {
    let rawToughness = card.getToughness();

    for(const counter of card.counters) {
      if(counter.getType() === CounterType.PLUS_ONE_PLUS_ONE) {
        rawToughness += counter.getAmount();
      } else if(counter.getType() === CounterType.MINUS_ONE_MINUS_ONE) {
        rawToughness -= counter.getAmount();
      }
    }

    for(const attachedCard of card.attached) {
        rawToughness += attachedCard.getToughnessIncreaseFromText();
      }

    return rawToughness;
  }
}
