import { Component, EventEmitter, Input, Output } from '@angular/core';
import { GameSession, NEW_SAVE_SLOT } from '../../../entities/GameSession';
import { Phase } from '../../../entities/Phase';
import { GameRulesDto } from '../../../services/GameStateApiService';

export interface NewSaveConfiguration {
  title: string;
  rules: GameRulesDto;
}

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
  @Input() gameMode: 'COMMANDER' | 'BRAWL' | 'CUSTOM' = 'COMMANDER';
  @Input() peaceTimeTurns = 0;
  @Output() phaseChange: EventEmitter<Phase> = new EventEmitter<Phase>();
  @Output() nextTurn: EventEmitter<void> = new EventEmitter<void>();
  @Output() saveSlotChange = new EventEmitter<string>();
  @Output() saveGame = new EventEmitter<void>();
  @Output() saveNewGame = new EventEmitter<NewSaveConfiguration>();
  @Output() loadGame = new EventEmitter<void>();
  readonly newSaveSlot = NEW_SAVE_SLOT;
  slotFilter = '';
  dialog: 'save' | 'load' | null = null;
  newSaveTitle = '';
  newGameMode: GameRulesDto['gameMode'] = 'COMMANDER';
  playerCount = 4;
  startingLife = 40;
  manaRule: GameRulesDto['manaRule'] = 'MTG';
  newPeaceTimeTurns = 0;
  public phases = [
    Phase.UPKEEP,
    Phase.DRAW,
    Phase.MAIN,
    Phase.COMBAT,
    Phase.MAIN_2,
    Phase.END_STEP,
    Phase.CLEANUP
  ];

  slotLabel(slot: GameSession): string {
    const label = slot.defaultTemplate ? 'Default'
      : (slot.sessionTitle?.trim() ? slot.sessionTitle : `Save-${slot.id}`);
    return slot.activeGame ? `${label} (Active)` : label;
  }

  /** Keeps the selected slot listed, so filtering never changes what Save and Load act on. */
  get filteredSlots(): GameSession[] {
    const query = this.slotFilter.trim().toLocaleLowerCase();
    return this.saveSlots.filter(slot => slot.slotKey === this.saveSlot
      || this.slotLabel(slot).toLocaleLowerCase().includes(query));
  }

  get selectedSlotLabel(): string {
    const slot = this.saveSlots.find(item => item.slotKey === this.saveSlot);
    return slot ? this.slotLabel(slot) : '';
  }

  onSave() {
    if (this.saveSlot === NEW_SAVE_SLOT) {
      this.newSaveTitle = '';
      this.newGameMode = 'COMMANDER';
      this.playerCount = 4;
      this.startingLife = 40;
      this.manaRule = 'MTG';
      this.newPeaceTimeTurns = 0;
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
    const playerCount = this.newGameMode === 'BRAWL'
      ? 2
      : this.newGameMode === 'COMMANDER'
        ? 4
        : this.playerCount;
    this.saveNewGame.emit({
      title,
      rules: {
        gameMode: this.newGameMode,
        playerCount,
        startingLife: this.startingLife,
        manaRule: this.manaRule,
        peaceTimeTurns: this.newPeaceTimeTurns
      }
    });
  }

  confirmLoad() {
    this.dialog = null;
    this.loadGame.emit();
  }

  closeDialog() {
    this.dialog = null;
  }

  onGameModeChange(): void {
    if (this.newGameMode === 'COMMANDER') {
      this.playerCount = 4;
      this.startingLife = 40;
    } else if (this.newGameMode === 'BRAWL') {
      this.playerCount = 2;
      this.startingLife = 25;
    }
  }

  setPhase(phase: Phase) {
    this.phaseChange.emit(phase);
  }

  endTurn() {
    this.nextTurn.emit();
  }
}
