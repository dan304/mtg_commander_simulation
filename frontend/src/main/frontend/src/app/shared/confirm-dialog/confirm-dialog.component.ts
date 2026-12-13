import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface ConfirmDialogData {
  title: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
}

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="confirm-dialog-overlay" (click)="onOverlayClick($event)">
      <div class="confirm-dialog" (click)="$event.stopPropagation()">
        <h2>{{ data.title }}</h2>
        <div class="dialog-content">
          <p>{{ data.message }}</p>
        </div>
        <div class="dialog-actions">
          <button type="button" (click)="onCancel()">{{ data.cancelText || 'Cancel' }}</button>
          <button type="button" class="confirm-button" (click)="onConfirm()">{{ data.confirmText || 'Confirm' }}</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .confirm-dialog-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background-color: rgba(0, 0, 0, 0.5);
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 1000;
    }
    
    .confirm-dialog {
      background: white;
      border-radius: 8px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
      min-width: 300px;
      max-width: 500px;
      padding: 20px;
    }
    
    h2 {
      margin: 0 0 16px 0;
      font-size: 1.25rem;
      color: #333;
    }
    
    .dialog-content p {
      margin: 0 0 20px 0;
      line-height: 1.5;
      color: #666;
    }
    
    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 8px;
    }
    
    button {
      padding: 8px 16px;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      font-size: 0.9rem;
      transition: background-color 0.2s ease;
    }
    
    button:first-child {
      background-color: #f8f9fa;
      color: #6c757d;
      border: 1px solid #dee2e6;
    }
    
    button:first-child:hover {
      background-color: #e9ecef;
    }
    
    .confirm-button {
      background-color: #dc3545;
      color: white;
    }
    
    .confirm-button:hover {
      background-color: #c82333;
    }
  `]
})
export class ConfirmDialogComponent {
  constructor(
    @Inject('data') public data: ConfirmDialogData,
    @Inject('closeCallback') private closeCallback: (result: boolean) => void
  ) {}

  onConfirm(): void {
    this.closeCallback(true);
  }

  onCancel(): void {
    this.closeCallback(false);
  }

  onOverlayClick(event: MouseEvent): void {
    // Only close if clicking directly on the overlay, not on the dialog content
    if (event.target === event.currentTarget) {
      this.onCancel();
    }
  }
}