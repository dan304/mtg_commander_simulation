import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { Card } from '../../../entities/Card';
import { Counter } from '../../../entities/Counter';
import { CounterType } from '../../../entities/CounterType';
import { tokenStack } from '../../../entities/TokenStacks';
import { cardArtUrl } from '../card-art/card-art';

type CardManagementDialog = 'counters' | 'attachments';

export interface TokenStackActionEvent {
  source: Card;
  quantity: number;
  action: 'TAP' | 'UNTAP' | 'ADD_COUNTER' | 'REMOVE_COUNTER' | 'DESTROY' | 'EXILE' | 'REMOVE';
  counterType?: CounterType;
  counterName?: string;
  counterAmount?: number;
}

@Component({
  selector: 'app-card-detail-viewer',
  templateUrl: './card-detail-viewer.component.html',
  styleUrls: ['./card-detail-viewer.component.scss'],
  standalone: false
})
export class CardDetailViewerComponent implements OnChanges {
  @Input() card: Card | null = null;
  @Input() playerName = '';
  @Input() battlefieldCards: Card[] = [];
  @Input() selectedBattlefield: Card[] = [];
  @Output() tokenStackAction = new EventEmitter<TokenStackActionEvent>();
  stackQuantity = 1;
  counterStackQuantity = 1;
  actionMessage = '';
  artExpanded = false;
  placeholderFailed = false;
  private failedImagePath: string | null = null;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['card']) {
      this.stackQuantity = 1;
      this.counterStackQuantity = 1;
      this.actionMessage = '';
      this.activeDialog = null;
      this.failedImagePath = null;
      this.placeholderFailed = false;
      if (!this.card) {
        this.artExpanded = false;
      }
    }
  }

  get imageUrl(): string | null {
    const path = this.card?.imagePath ?? null;
    return path !== this.failedImagePath ? cardArtUrl(path) : null;
  }

  get imageUnavailable(): boolean {
    return !!this.card?.imagePath && this.card.imagePath === this.failedImagePath;
  }

  toggleArt(): void {
    this.artExpanded = !this.artExpanded;
    if (!this.artExpanded) {
      this.failedImagePath = null;
      this.placeholderFailed = false;
    }
  }

  imageFailed(url: string): void {
    if (this.imageUrl === url && this.card) {
      this.failedImagePath = this.card.imagePath;
    }
  }

  get stackCount(): number {
    return this.card ? tokenStack(this.selectedBattlefield, this.card, this.battlefieldCards).length : 0;
  }

  readonly CounterType = CounterType;
  readonly counterTypes: CounterType[] = [
    CounterType.PLUS_ONE_PLUS_ONE,
    CounterType.MINUS_ONE_MINUS_ONE,
    CounterType.CHARGE,
    CounterType.LOYALTY,
    CounterType.POISON,
    CounterType.ENERGY,
    CounterType.SAGA,
    CounterType.QUEST,
    CounterType.PERSIST,
    CounterType.PROGRESS,
    CounterType.OTHER
  ];
  selectedCounterType = CounterType.PLUS_ONE_PLUS_ONE;
  counterAmount = 1;
  otherCounterName = '';
  counterMessage = '';
  activeDialog: CardManagementDialog | null = null;
  attachmentToAdd: Card | null = null;
  attachmentToRemove: Card | null = null;
  attachmentMessage = '';

  get attachableBattlefieldCards(): Card[] {
    return this.battlefieldCards.filter(candidate =>
      candidate !== this.card && !this.card?.attached.includes(candidate)
    );
  }

  isCreature(card: Card): boolean {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }

  toggleRawStats(card: Card): void {
    card.rawStats = !card.rawStats;
  }

  addCounter(): void {
    if (!this.card) {
      return;
    }

    const amount = this.getValidCounterAmount();
    const name = this.getCounterName();
    if (amount === null || !name) {
      if (!name) {
        this.counterMessage = 'Enter a name for the other counter type.';
      }
      return;
    }

    if (this.card.isToken && this.stackCount > 0) {
      if (!this.emitCounterAction('ADD_COUNTER', amount, name)) {return;}
    } else {
      this.card.addCounter(new Counter(this.selectedCounterType, amount, name));
    }
    this.counterMessage = '';
    this.counterStackQuantity = 1;
  }

  openCounterDialog(): void {
    this.counterMessage = '';
    this.activeDialog = 'counters';
  }

  removeCounter(): void {
    if (!this.card) {
      return;
    }

    const amount = this.getValidCounterAmount();
    const name = this.getCounterName();
    if (amount === null || !name) {
      if (!name) {
        this.counterMessage = 'Enter a name for the other counter type.';
      }
      return;
    }

    const counterIndex = this.card.counters.findIndex(counter =>
      counter.getType() === this.selectedCounterType && counter.getName() === name
    );
    if (counterIndex === -1) {
      this.counterMessage = `No ${name} counters are on this card.`;
      return;
    }

    if (this.card.isToken && this.stackCount > 0) {
      if (!this.emitCounterAction('REMOVE_COUNTER', amount, name)) {return;}
      this.counterMessage = '';
      return;
    }
    const counter = this.card.counters[counterIndex];
    if (amount >= counter.getAmount()) {
      this.card.counters.splice(counterIndex, 1);
    } else {
      counter.setAmount(counter.getAmount() - amount);
    }
    this.counterMessage = '';
  }

  openAttachmentDialog(): void {
    this.attachmentMessage = '';
    this.attachmentToAdd = null;
    this.attachmentToRemove = this.card?.attached[0] ?? null;
    this.activeDialog = 'attachments';
  }

  addAttachment(): void {
    const selectedCard = this.card;
    const attachedCard = this.attachmentToAdd;
    if (!selectedCard || !attachedCard || attachedCard === selectedCard) {
      this.attachmentMessage = 'Choose a different card from the battlefield.';
      return;
    }

    for (const battlefieldCard of this.battlefieldCards) {
      battlefieldCard.attached = battlefieldCard.attached.filter(card => card !== attachedCard);
    }
    selectedCard.attached.push(attachedCard);
    this.attachmentToAdd = null;
    this.attachmentMessage = '';
  }

  removeAttachment(): void {
    const selectedCard = this.card;
    const attachedCard = this.attachmentToRemove;
    if (!selectedCard || !attachedCard) {
      this.attachmentMessage = 'Choose an attached card to remove.';
      return;
    }

    const attachedIndex = selectedCard.attached.indexOf(attachedCard);
    if (attachedIndex === -1) {
      this.attachmentMessage = 'That card is no longer attached.';
      return;
    }

    selectedCard.attached.splice(attachedIndex, 1);
    this.attachmentToRemove = selectedCard.attached[0] ?? null;
    this.attachmentMessage = '';
  }

  actOnTokenStack(action: 'TAP' | 'UNTAP' | 'DESTROY' | 'EXILE' | 'REMOVE'): void {
    if (!this.card?.isToken || (this.stackCount === 0 && (action === 'TAP' || action === 'UNTAP'))) {
      return;
    }
    const maximum = Math.max(this.stackCount, 1);
    const quantity = maximum > 1 ? this.stackQuantity : 1;
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > maximum) {
      this.actionMessage = `Choose a quantity from 1 to ${maximum}.`;
      return;
    }
    this.actionMessage = '';
    this.tokenStackAction.emit({ source: this.card, quantity, action });
    this.stackQuantity = 1;
  }

  private emitCounterAction(action: 'ADD_COUNTER' | 'REMOVE_COUNTER', amount: number, name: string): boolean {
    const quantity = this.stackCount > 1 ? this.counterStackQuantity : 1;
    if (!this.card || !Number.isInteger(quantity) || quantity < 1 || quantity > this.stackCount) {
      this.counterMessage = `Choose a quantity from 1 to ${this.stackCount}.`;
      return false;
    }
    this.tokenStackAction.emit({
      source: this.card, quantity, action, counterType: this.selectedCounterType,
      counterName: name, counterAmount: amount
    });
    this.counterStackQuantity = 1;
    return true;
  }

  closeDialog(): void {
    this.activeDialog = null;
    this.counterMessage = '';
    this.attachmentMessage = '';
  }

  private getValidCounterAmount(): number | null {
    if (!Number.isInteger(this.counterAmount) || this.counterAmount < 1) {
      this.counterMessage = 'Enter a positive whole number of counters.';
      return null;
    }
    return this.counterAmount;
  }

  private getCounterName(): string {
    return this.selectedCounterType === CounterType.OTHER
      ? this.otherCounterName.trim()
      : this.selectedCounterType;
  }

  getScryfallUrl(card: Card): string {
    return `https://scryfall.com/search?q=${encodeURIComponent(card.getName())}`;
  }
}
