import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import { CounterType } from 'src/entities/CounterType';
import { PlayerService } from '../../../services/PlayerService';

@Component({
    selector: 'app-card-area',
    templateUrl: './card-area.component.html',
    styleUrls: ['./card-area.component.scss'],
    standalone: false
})
export class CardAreaComponent {
  @Input() areaTitle = 'Cards';
  @Input() playerId = 0;
  @Input() playerName = '';
  @Input() cards: Card[] = [];
  @Input() expanded = false;
  @Output() cardSelected = new EventEmitter<Card>();

  playerService: PlayerService = new PlayerService();
  searchTerm = '';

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
