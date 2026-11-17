import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardAreaComponent } from './card-area.component';

@NgModule({
  declarations: [
    CardAreaComponent
  ],
  imports: [
    CommonModule,
    FormsModule
  ],
  exports: [
    CardAreaComponent
  ]
})
export class CardAreaModule { }
