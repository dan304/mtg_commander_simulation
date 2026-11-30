import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardPlayDialogComponent } from './card-play-dialog.component';

@NgModule({
  declarations: [CardPlayDialogComponent],
  imports: [CommonModule, FormsModule],
  exports: [CardPlayDialogComponent]
})
export class CardPlayDialogModule {}
