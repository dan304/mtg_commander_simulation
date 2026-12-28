import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { MessageService, ToastMessageOptions } from 'primeng/api';
import { Toast, ToastModule } from 'primeng/toast';
import { Subscription } from 'rxjs';
import { GameToastService } from './game-toast.service';

@Component({
  selector: 'app-game-toasts',
  standalone: true,
  imports: [CommonModule, ToastModule],
  templateUrl: './game-toasts.component.html',
  styleUrls: ['./game-toasts.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class GameToastsComponent implements OnInit, OnDestroy {
  @ViewChild(Toast) toast?: Toast;
  private subscription = new Subscription();
  private readonly orders = new WeakMap<ToastMessageOptions, number>();

  constructor(private readonly notifications: GameToastService, private readonly messages: MessageService) {}

  ngOnInit(): void {
    this.subscription = this.notifications.removed.subscribe(id => {
      const index = this.toast?.messages?.findIndex(message => message.id === id) ?? -1;
      if (this.toast && index >= 0 && this.toast.messages) {
        this.toast.onMessageClose({ index, message: this.toast.messages[index] });
      }
    });
    this.subscription.add(this.messages.messageObserver.subscribe(value => {
      for (const message of Array.isArray(value) ? value : [value]) {
        if (message && message.data?.order === undefined) {
          this.orders.set(message, this.notifications.nextOrder());
        }
      }
    }));
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  order(message: ToastMessageOptions): number {
    if (message.data?.order !== undefined) {
      return message.data.order;
    }
    const order = this.orders.get(message) ?? this.notifications.nextOrder();
    this.orders.set(message, order);
    return order;
  }

  openAction(event: MouseEvent): void {
    if (event.target instanceof Element && event.target.closest('button')) {
      return;
    }
    if (event.currentTarget instanceof HTMLElement) {
      event.currentTarget.querySelector<HTMLButtonElement>('.toast-content > button')?.click();
    }
  }
}
