import { Component, Input } from '@angular/core';
import { Card } from '../../../entities/Card';
import { Counter } from '../../../entities/Counter';
import { CounterType } from '../../../entities/CounterType';

@Component({
    selector: 'app-card-detail-viewer',
    templateUrl: './card-detail-viewer.component.html',
    styleUrls: ['./card-detail-viewer.component.scss'],
    standalone: false
})
export class CardDetailViewerComponent {
  @Input() card: Card | null = null;
  @Input() playerName = '';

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

  isCreature(card: Card): boolean {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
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
