import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CombatCard } from '../../../services/CombatActionApiService';
import { cardArtUrl } from '../../shared/card-art/card-art';

export interface CombatCardAction {
  id: string;
  label: string;
}

/** A card area of the combat dialogs: side-by-side cards with a name search and a summary panel. */
@Component({
  selector: 'app-combat-card-area',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './combat-card-area.component.html',
  styleUrls: ['./combat-card-area.component.scss']
})
export class CombatCardAreaComponent {
  @Input() title = '';
  @Input() cards: CombatCard[] = [];
  @Input() selectable = false;
  @Input() selectedId: number | null = null;
  @Input() draggable = false;
  @Input() droppable = false;
  @Input() disabled = false;
  @Input() actions: CombatCardAction[] = [];
  /** Names of the blockers per card, shown as a shield badge. */
  @Input() badges = new Map<number, string[]>();
  @Input() emptyText = 'No cards';
  @Output() selected = new EventEmitter<number>();
  @Output() action = new EventEmitter<{ cardId: number; actionId: string }>();
  @Output() dropped = new EventEmitter<number>();
  search = '';
  over = false;
  readonly art = cardArtUrl;
  private static dragged: number | null = null;

  get visibleCards(): CombatCard[] {
    const term = this.search.trim().toLowerCase();
    return term ? this.cards.filter(card => card.name.toLowerCase().includes(term)) : this.cards;
  }

  canUse(card: CombatCard): boolean {
    return !this.disabled && !card.restriction;
  }

  details(card: CombatCard): string {
    return [`${card.name} ${card.power}/${card.toughness}`, card.keywords.join(', '),
      card.restriction ? `Unavailable: ${card.restriction}` : ''].filter(part => part).join(' · ');
  }

  badgeText(card: CombatCard): string {
    const names = this.badges.get(card.id) ?? [];
    return `${names.length} blocker(s): ${names.join(', ')}`;
  }

  dragStart(event: DragEvent, card: CombatCard): void {
    if (!this.draggable || !this.canUse(card)) {
      event.preventDefault();
      return;
    }
    CombatCardAreaComponent.dragged = card.id;
    event.dataTransfer?.setData('text/plain', String(card.id));
  }

  dragOver(event: DragEvent): void {
    if (this.droppable && !this.disabled && CombatCardAreaComponent.dragged !== null) {
      event.preventDefault();
      this.over = true;
    }
  }

  drop(event: DragEvent): void {
    event.preventDefault();
    this.over = false;
    const id = CombatCardAreaComponent.dragged;
    CombatCardAreaComponent.dragged = null;
    if (this.droppable && !this.disabled && id !== null && !this.cards.some(card => card.id === id)) {
      this.dropped.emit(id);
    }
  }

  dragEnd(): void {
    CombatCardAreaComponent.dragged = null;
  }
}
