import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GameHeaderFooterComponent } from './game-header-footer.component';

@NgModule({
  declarations: [
    GameHeaderFooterComponent
  ],
  imports: [
    CommonModule,
    FormsModule
  ],
  exports: [
    GameHeaderFooterComponent
  ]
})
export class GameHeaderFooterModule { }
