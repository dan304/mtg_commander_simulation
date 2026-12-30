import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InputNumberModule } from 'primeng/inputnumber';
import { GamePageComponent } from './game-page.component';
import { SearchableCardStackModule } from './searchable-card-stack/searchable-card-stack.module';
import { ScryNotificationsComponent } from './scry-notifications/scry-notifications.component';
import { SearchNotificationsComponent } from './search-notifications/search-notifications.component';
import { PlayerDecisionNotificationsComponent } from './player-decision-notifications/player-decision-notifications.component';
import { DiscardNotificationsComponent } from './discard-notifications/discard-notifications.component';
import { DrawNotificationsComponent } from './draw-notifications/draw-notifications.component';
import { LifeNotificationsComponent } from './life-notifications/life-notifications.component';
import { CounterNotificationsComponent } from './counter-notifications/counter-notifications.component';
import { CombatNotificationsComponent } from './combat/combat-notifications.component';
import { GameHeaderFooterModule } from './game-header-footer/game-header-footer.module';
import { CardAreaModule } from '../shared/card-area/card-area.module';
import { CardDetailViewerModule } from '../shared/card-detail-viewer/card-detail-viewer.module';
import { GameToastsModule } from '../shared/game-toasts/game-toasts.module';

@NgModule({
  declarations: [
    GamePageComponent,
    ScryNotificationsComponent,
    SearchNotificationsComponent,
    PlayerDecisionNotificationsComponent,
    DrawNotificationsComponent,
    LifeNotificationsComponent,
    CounterNotificationsComponent
  ],
  imports: [
    CommonModule,
    GameToastsModule,
    SearchableCardStackModule,
    FormsModule,
    DiscardNotificationsComponent,
    CombatNotificationsComponent,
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
