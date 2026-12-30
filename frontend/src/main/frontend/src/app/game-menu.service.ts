import { Injectable, signal } from '@angular/core';
import { Subject } from 'rxjs';
import { DisplayPreferencesService } from './display-preferences.service';

@Injectable({ providedIn: 'root' })
export class GameMenuService {
  private readonly cardArtSideState = signal<boolean | null>(null);
  readonly cardArtSide = this.cardArtSideState.asReadonly();
  private readonly autoPayOnCastState = signal(true);
  readonly autoPayOnCast = this.autoPayOnCastState.asReadonly();
  private readonly autoSaveState = signal(false);
  readonly autoSave = this.autoSaveState.asReadonly();
  readonly freshGameRequested = new Subject<void>();
  /** Set by the game page; returns the board only while it has moves the server does not know yet. */
  unsavedBoard: (() => unknown) | null = null;

  constructor(private readonly preferences: DisplayPreferencesService) {
    const saved = preferences.read();
    this.cardArtSideState.set(saved.cardArtSide);
    this.autoPayOnCastState.set(saved.autoPayOnCast ?? true);
    this.autoSaveState.set(saved.autoSave ?? false);
  }

  toggleAutoSave(): void {
    const autoSave = !this.autoSaveState();
    this.autoSaveState.set(autoSave);
    this.preferences.setAutoSave(autoSave);
  }

  toggleAutoPayOnCast(): void {
    const autoPay = !this.autoPayOnCastState();
    this.autoPayOnCastState.set(autoPay);
    this.preferences.setAutoPayOnCast(autoPay);
  }

  toggleCardArtSide(): void {
    const artSide = !this.cardArtSideState();
    this.cardArtSideState.set(artSide);
    this.preferences.setCardArtSide(artSide);
  }
}
