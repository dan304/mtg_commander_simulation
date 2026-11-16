import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';

@Component({
    selector: 'app-card-area',
    templateUrl: './card-area.component.html',
    styleUrls: ['./card-area.component.scss'],
    standalone: false
})
export class CardAreaComponent {
  @Input() areaTitle = 'Cards';
  @Input() playerName = '';
  @Input() cards: Card[] = [];
  @Input() expanded = false;
  @Output() cardSelected = new EventEmitter<Card>();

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
}
