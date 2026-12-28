import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import { cardArtUrl } from '../../shared/card-art/card-art';

export type ScryZone = 'stack' | 'top' | 'bottom';
export type ScryCards = Record<ScryZone, Card[]>;

@Component({
  selector: 'app-searchable-card-stack',
  standalone: false,
  templateUrl: './searchable-card-stack.component.html',
  styleUrls: ['./searchable-card-stack.component.scss']
})
export class SearchableCardStackComponent {
  @Input({ required: true }) cards!: ScryCards;
  @Output() cardsChange = new EventEmitter<ScryCards>();

  @Input() zones: ScryZone[] = ['stack', 'top', 'bottom'];
  @Input() labels: Record<ScryZone, string> = { stack: 'Stack', top: 'Top', bottom: 'Bottom' };
  filters: Record<ScryZone, string> = { stack: '', top: '', bottom: '' };
  private dragging: { zone: ScryZone; card: Card } | null = null;

  visibleCards(zone: ScryZone): Card[] {
    return this.cards[zone].slice(0, 5);
  }

  filteredCards(zone: ScryZone): Card[] {
    const filter = this.filters[zone].trim().toLocaleLowerCase();
    return this.cards[zone].filter(card => card.getName().toLocaleLowerCase().includes(filter));
  }

  imageUrl(card: Card): string {
    return cardArtUrl(card.imagePath) ?? 'assets/placeholder-missing-card-art.jpg';
  }

  imageFailed(event: Event): void {
    const image = event.target;
    if (image instanceof HTMLImageElement) {
      if (image.getAttribute('src') === 'assets/placeholder-missing-card-art.jpg') {
        image.hidden = true;
      } else {
        image.src = 'assets/placeholder-missing-card-art.jpg';
      }
    }
  }

  startDrag(event: DragEvent, zone: ScryZone): void {
    const card = this.cards[zone][0];
    if (!card) {
      event.preventDefault();
      return;
    }
    this.dragging = { zone, card };
    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', 'scry-card');
    }
  }

  endDrag(): void {
    this.dragging = null;
  }

  drop(event: DragEvent, target: ScryZone): void {
    event.preventDefault();
    const drag = this.dragging;
    this.dragging = null;
    if (drag && this.cards[drag.zone][0] === drag.card) {
      this.move(drag.zone, target);
    }
  }

  move(source: ScryZone, target: ScryZone): void {
    if (source === target || !this.cards[source].length) {
      return;
    }
    const next = this.copyCards();
    const card = next[source].shift();
    if (card) {
      next[target].unshift(card);
      this.cardsChange.emit(next);
    }
  }

  selectCard(zone: ScryZone, index: number): void {
    if (index <= 0 || index >= this.cards[zone].length) {
      return;
    }
    const next = this.copyCards();
    const [card] = next[zone].splice(index, 1);
    next[zone].unshift(card);
    this.cardsChange.emit(next);
  }

  private copyCards(): ScryCards {
    return {
      stack: [...this.cards.stack],
      top: [...this.cards.top],
      bottom: [...this.cards.bottom]
    };
  }
}
