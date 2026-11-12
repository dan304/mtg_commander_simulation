import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-game-header-footer',
  templateUrl: './game-header-footer.component.html',
  styleUrls: ['./game-header-footer.component.scss']
})
export class GameHeaderFooterComponent {
  @Input() currentPlayer: number = 1;
  @Input() currentPhase: string = 'Draw';
  @Input() turnNumber: number = 1;
}