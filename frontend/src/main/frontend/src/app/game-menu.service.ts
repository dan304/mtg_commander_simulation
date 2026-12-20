import { Injectable, signal } from '@angular/core';
import { Subject } from 'rxjs';
import { DisplayPreferencesService } from './display-preferences.service';

@Injectable({ providedIn: 'root' })
export class GameMenuService {
  private readonly cardArtSideState = signal<boolean | null>(null);
  readonly cardArtSide = this.cardArtSideState.asReadonly();
  readonly freshGameRequested = new Subject<void>();

  constructor(private readonly preferences: DisplayPreferencesService) {
    this.cardArtSideState.set(preferences.read().cardArtSide);
  }

  toggleCardArtSide(): void {
    const artSide = !this.cardArtSideState();
    this.cardArtSideState.set(artSide);
    this.preferences.setCardArtSide(artSide);
  }
}
