import { Component, EventEmitter, HostBinding, Input, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import type { CardAreaKey } from '../card-area/card-area.component';
import { cardArtUrl } from '../card-art/card-art';

@Component({
  selector: 'app-card-box',
  templateUrl: './card-box.component.html',
  styleUrls: ['./card-box.component.scss'],
  standalone: false
})
export class CardBoxComponent {
  @Input({ required: true }) card!: Card;
  @Input() selected = false;
  @Input() attachedToSelected = false;
  @Input() payLifePlayable = false;
  @Input() draggable = false;
  @Input() areaKey: CardAreaKey = 'hand';
  @Input() playerName = '';
  @Input() set bulkArtSide(side: boolean | null) {
    if (side !== null) {
      this.setArtSide(side);
    }
  }
  @Output() cardSelected = new EventEmitter<void>();
  @Output() cardStateChanged = new EventEmitter<void>();
  @Output() cardDragStarted = new EventEmitter<DragEvent>();
  @Output() cardDragEnded = new EventEmitter<void>();

  showArt = false;
  placeholderFailed = false;
  private failedImagePath: string | null = null;

  @HostBinding('class.art-tapped')
  get artTapped(): boolean {
    return this.showArt && this.card.tapped;
  }

  get imageUrl(): string | null {
    const path = this.card.imagePath;
    return path !== this.failedImagePath ? cardArtUrl(path) : null;
  }

  get imageUnavailable(): boolean {
    return !!this.card.imagePath && this.card.imagePath === this.failedImagePath;
  }

  flip(event: Event): void {
    event.stopPropagation();
    this.setArtSide(!this.showArt);
  }

  toggleFace(event: Event): void {
    event.stopPropagation();
    this.card.showFace(!this.card.frontFace);
    this.placeholderFailed = false;
    this.cardStateChanged.emit();
  }

  private setArtSide(showArt: boolean): void {
    this.showArt = showArt;
    if (!showArt) {
      this.failedImagePath = null;
      this.placeholderFailed = false;
    }
  }

  imageFailed(url: string): void {
    if (this.imageUrl === url) {
      this.failedImagePath = this.card.imagePath;
    }
  }

  preventFlipDrag(event: MouseEvent): void {
    event.preventDefault();
    event.stopPropagation();
    (event.currentTarget as HTMLButtonElement).focus();
  }

  isCreature(): boolean {
    return this.card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }

  setFaceDown(event: Event): void {
    this.card.faceDown = (event.target as HTMLInputElement).checked;
    if (!this.card.faceDown) {
      this.card.foretold = false;
    }
  }

  setForetold(event: Event): void {
    this.card.foretold = (event.target as HTMLInputElement).checked;
    if (this.card.foretold) {
      this.card.faceDown = true;
    }
  }

  toggleTapped(): void {
    this.card.tapped = !this.card.tapped;
    this.cardStateChanged.emit();
  }
}
