import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GamePageComponent } from './game-page.component';
import { GameHeaderFooterModule } from './game-header-footer/game-header-footer.module';
import { CardAreaModule } from '../shared/card-area/card-area.module';
import { CardDetailViewerModule } from '../shared/card-detail-viewer/card-detail-viewer.module';

@NgModule({
  declarations: [
    GamePageComponent
  ],
  imports: [
    CommonModule,
    GameHeaderFooterModule,
    CardAreaModule,
    CardDetailViewerModule
  ],
  exports: [
    GamePageComponent
  ]
})
export class GamePageModule { }