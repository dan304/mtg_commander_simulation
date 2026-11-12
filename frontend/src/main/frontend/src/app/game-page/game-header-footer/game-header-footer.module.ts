import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GameHeaderFooterComponent } from './game-header-footer.component';

@NgModule({
  declarations: [
    GameHeaderFooterComponent
  ],
  imports: [
    CommonModule
  ],
  exports: [
    GameHeaderFooterComponent
  ]
})
export class GameHeaderFooterModule { }