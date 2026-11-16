import { Component, Input } from '@angular/core';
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

  public phases = [
    Phase.UPKEEP,
    Phase.DRAW,
    Phase.MAIN,
    Phase.COMBAT,
    Phase.MAIN_2,
    Phase.END_STEP
  ];
}