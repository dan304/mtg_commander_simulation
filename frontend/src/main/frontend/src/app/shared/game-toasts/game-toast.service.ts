import { Injectable, TemplateRef } from '@angular/core';
import { MessageService } from 'primeng/api';
import { Subject } from 'rxjs';

export type GameToastSeverity = 'error' | 'warn' | 'info' | 'success';

@Injectable({ providedIn: 'root' })
export class GameToastService {
  readonly removed = new Subject<string>();
  private sequence = 0;

  constructor(private readonly messages: MessageService) {}

  nextOrder(): number {
    return --this.sequence;
  }

  show(id: string, order: number, template: TemplateRef<unknown>, severity: GameToastSeverity,
    dismissible = false): void {
    this.removed.next(id);
    this.messages.add({
      id, severity, sticky: true, closable: dismissible || severity === 'error',
      data: { template, order }
    });
  }

  remove(id: string): void {
    this.removed.next(id);
  }
}
