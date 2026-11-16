import { Component, Input } from '@angular/core';
import { Card } from '../../../entities/Card';

@Component({
    selector: 'app-card-detail-viewer',
    templateUrl: './card-detail-viewer.component.html',
    styleUrls: ['./card-detail-viewer.component.scss'],
    standalone: false
})
export class CardDetailViewerComponent {
  @Input() card: Card | null = null;
  @Input() playerName = '';

  isCreature(card: Card): boolean {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }

  getScryfallUrl(card: Card): string {
    return `https://scryfall.com/search?q=${encodeURIComponent(card.getName())}`;
  }
}
