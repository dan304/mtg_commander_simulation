import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InputNumberModule } from 'primeng/inputnumber';
import { GamePageComponent } from './game-page.component';
import { SearchableCardStackComponent } from './searchable-card-stack.component';
import { ScryNotificationsComponent } from './scry-notifications.component';
import { PlayerDecisionNotificationsComponent } from './player-decision-notifications.component';
import { DiscardNotificationsComponent } from './discard-notifications.component';
import { GameHeaderFooterModule } from './game-header-footer/game-header-footer.module';
import { CardAreaModule } from '../shared/card-area/card-area.module';
import { CardDetailViewerModule } from '../shared/card-detail-viewer/card-detail-viewer.module';

@NgModule({
  declarations: [
    GamePageComponent,
    SearchableCardStackComponent,
    ScryNotificationsComponent,
    PlayerDecisionNotificationsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    DiscardNotificationsComponent,
    InputNumberModule,
    GameHeaderFooterModule,
    CardAreaModule,
    CardDetailViewerModule
  ],
  exports: [
    GamePageComponent
  ]
})
export class GamePageModule { }
