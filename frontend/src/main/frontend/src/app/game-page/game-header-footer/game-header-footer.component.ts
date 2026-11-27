import { Component, EventEmitter, Input, Output } from '@angular/core';
import { GameSession, NEW_SAVE_SLOT } from '../../../entities/GameSession';
import { Phase } from '../../../entities/Phase';

@Component({
    selector: 'app-game-footer',
    templateUrl: './game-header-footer.component.html',
    styleUrls: ['./game-header-footer.component.scss'],
    standalone: false
})
export class GameHeaderFooterComponent {
  @Input() currentPhase: Phase = Phase.UPKEEP;
  @Input() turnNumber: number = 1;
  @Input() saveSlot = '';
  @Input() saveSlots: GameSession[] = [];
  @Input() isSaving = false;
  @Input() isLoading = false;
  @Input() canSave = false;
  @Input() canInteract = false;
  @Output() phaseChange: EventEmitter<Phase> = new EventEmitter<Phase>();
  @Output() nextTurn: EventEmitter<void> = new EventEmitter<void>();
  @Output() saveSlotChange = new EventEmitter<string>();
  @Output() saveGame = new EventEmitter<void>();
  @Output() saveNewGame = new EventEmitter<string>();
  @Output() loadGame = new EventEmitter<void>();
  readonly newSaveSlot = NEW_SAVE_SLOT;
  dialog: 'save' | 'load' | null = null;
  newSaveTitle = '';
  public phases = [
    Phase.UPKEEP,
    Phase.DRAW,
    Phase.MAIN,
    Phase.COMBAT,
    Phase.MAIN_2,
    Phase.END_STEP
  ];

  slotLabel(slot: GameSession): string {
    const label = slot.defaultTemplate ? 'Default'
      : (slot.sessionTitle?.trim() ? slot.sessionTitle : `Save-${slot.id}`);
    return slot.activeGame ? `${label} (Active)` : label;
  }

  get selectedSlotLabel(): string {
    const slot = this.saveSlots.find(item => item.slotKey === this.saveSlot);
    return slot ? this.slotLabel(slot) : '';
  }

  onSave() {
    if (this.saveSlot === NEW_SAVE_SLOT) {
      this.newSaveTitle = '';
      this.dialog = 'save';
    } else {
      this.saveGame.emit();
    }
  }

  onLoad() {
    this.dialog = 'load';
  }

  confirmNewSave() {
    const title = this.newSaveTitle.trim();
    if (!title) {
      return;
    }
    this.dialog = null;
    this.saveNewGame.emit(title);
  }

  confirmLoad() {
    this.dialog = null;
    this.loadGame.emit();
  }

  closeDialog() {
    this.dialog = null;
  }

  setPhase(phase: Phase) {
    this.phaseChange.emit(phase);
  }

  endTurn() {
    this.nextTurn.emit();
  }
}