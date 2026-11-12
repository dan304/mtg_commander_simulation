import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GamePageComponent } from './game-page.component';
import { GameHeaderFooterModule } from './game-header-footer/game-header-footer.module';

@NgModule({
  declarations: [
    GamePageComponent
  ],
  imports: [
    CommonModule,
    GameHeaderFooterModule
  ],
  exports: [
    GamePageComponent
  ]
})
export class GamePageModule { }