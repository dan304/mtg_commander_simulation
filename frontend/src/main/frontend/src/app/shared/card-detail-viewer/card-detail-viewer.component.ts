import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import { Counter } from '../../../entities/Counter';
import { CounterType } from '../../../entities/CounterType';

type CardManagementDialog = 'counters' | 'attachments';

export interface TokenStackActionEvent {
  sourceInstanceId: number;
  quantity: number;
  action: 'TAP' | 'UNTAP' | 'ADD_COUNTER' | 'REMOVE_COUNTER' | 'DESTROY' | 'EXILE' | 'REMOVE';
  counterType?: string;
  counterName?: string;
  counterAmount?: number;
}

@Component({
    selector: 'app-card-detail-viewer',
    templateUrl: './card-detail-viewer.component.html',
    styleUrls: ['./card-detail-viewer.component.scss'],
    standalone: false
})
export class CardDetailViewerComponent {
  @Input() card: Card | null = null;
  @Input() playerName = '';
  @Input() battlefieldCards: Card[] = [];
  @Output() tokenStackAction = new EventEmitter<TokenStackActionEvent>();
  stackQuantity = 1;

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

    this.card.addCounter(new Counter(this.selectedCounterType, amount, name));
    this.counterMessage = '';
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

  actOnTokenStack(action: 'TAP' | 'UNTAP' | 'ADD_COUNTER' | 'REMOVE_COUNTER' | 'DESTROY' | 'EXILE' | 'REMOVE'): void {
    if (!this.card?.gameInstanceId || !this.card.isToken) {
      return;
    }
    const maximum = this.card.stackCount || 1;
    if (!Number.isInteger(this.stackQuantity) || this.stackQuantity < 1 || this.stackQuantity > maximum) {
      this.attachmentMessage = `Choose a quantity from 1 to ${maximum}.`;
      return;
    }
    this.tokenStackAction.emit({
      sourceInstanceId: this.card.gameInstanceId,
      quantity: this.stackQuantity,
      action,
      counterType: this.selectedCounterType,
      counterName: this.getCounterName(),
      counterAmount: this.getValidCounterAmount() ?? 1
    });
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
