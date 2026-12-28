import { Directive, Input, OnChanges, OnDestroy, TemplateRef } from '@angular/core';
import { GameToastService, GameToastSeverity } from './game-toasts/game-toast.service';

@Directive({
  selector: '[gameNotification]',
  standalone: true
})
export class GameNotificationDirective implements OnChanges, OnDestroy {
  @Input() gameNotification: GameToastSeverity = 'info';
  @Input() gameNotificationDismissible = false;
  private readonly order: number;
  private readonly id: string;
  private alive = true;
  private generation = 0;

  constructor(private readonly template: TemplateRef<unknown>, private readonly notifications: GameToastService) {
    this.order = notifications.nextOrder();
    this.id = `game-action-${-this.order}`;
  }

  ngOnChanges(): void {
    const generation = ++this.generation;
    queueMicrotask(() => {
      if (this.alive && generation === this.generation) {
        this.notifications.show(this.id, this.order, this.template, this.gameNotification,
          this.gameNotificationDismissible);
      }
    });
  }

  ngOnDestroy(): void {
    this.alive = false;
    queueMicrotask(() => this.notifications.remove(this.id));
  }
}

export function isExpectedEmptyNotificationError(error: unknown, hasOutstanding: boolean): boolean {
  return !hasOutstanding && typeof error === 'object' && error !== null && 'status' in error
    && [401, 403, 404, 409].includes(Number(error.status));
}
