import { Component, EventEmitter, Input, Output } from '@angular/core';
import { GameSession } from '../../../entities/GameSession';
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
  @Output() loadGame = new EventEmitter<void>();
  public phases = [
    Phase.UPKEEP,
    Phase.DRAW,
    Phase.MAIN,
    Phase.COMBAT,
    Phase.MAIN_2,
    Phase.END_STEP
  ];

  slotLabel(slot: GameSession): string {
    return slot.defaultTemplate ? 'Default'
      : (slot.sessionTitle?.trim() ? slot.sessionTitle : `Save-${slot.id}`);
  }

  setPhase(phase: Phase) {
    this.phaseChange.emit(phase);
  }

  endTurn() {
    this.nextTurn.emit();
  }
}