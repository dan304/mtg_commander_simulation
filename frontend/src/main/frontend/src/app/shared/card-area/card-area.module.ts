import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardAreaComponent } from './card-area.component';
import { CardBoxComponent } from '../card-box/card-box.component';
import { CardPlayDialogModule } from '../card-play-dialog/card-play-dialog.module';

@NgModule({
  declarations: [
    CardAreaComponent,
    CardBoxComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    CardPlayDialogModule
  ],
  exports: [
    CardAreaComponent
  ]
})
export class CardAreaModule { }
