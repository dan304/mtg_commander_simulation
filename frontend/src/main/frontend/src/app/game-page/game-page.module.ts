import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InputNumberModule } from 'primeng/inputnumber';
import { GamePageComponent } from './game-page.component';
import { SearchableCardStackComponent } from './searchable-card-stack/searchable-card-stack.component';
import { ScryNotificationsComponent } from './scry-notifications/scry-notifications.component';
import { SearchNotificationsComponent } from './search-notifications/search-notifications.component';
import { PlayerDecisionNotificationsComponent } from './player-decision-notifications/player-decision-notifications.component';
import { DiscardNotificationsComponent } from './discard-notifications/discard-notifications.component';
import { DrawNotificationsComponent } from './draw-notifications/draw-notifications.component';
import { GameHeaderFooterModule } from './game-header-footer/game-header-footer.module';
import { CardAreaModule } from '../shared/card-area/card-area.module';
import { CardDetailViewerModule } from '../shared/card-detail-viewer/card-detail-viewer.module';
import { GameToastsModule } from '../shared/game-toasts/game-toasts.module';

@NgModule({
  declarations: [
    GamePageComponent,
    SearchableCardStackComponent,
    ScryNotificationsComponent,
    SearchNotificationsComponent,
    PlayerDecisionNotificationsComponent,
    DrawNotificationsComponent
  ],
  imports: [
    CommonModule,
    GameToastsModule,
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
