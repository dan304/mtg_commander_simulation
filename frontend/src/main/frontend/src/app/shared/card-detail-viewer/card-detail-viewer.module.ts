import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardDetailViewerComponent } from './card-detail-viewer.component';

@NgModule({
  declarations: [
    CardDetailViewerComponent
  ],
  imports: [
    CommonModule,
    FormsModule
  ],
  exports: [
    CardDetailViewerComponent
  ]
})
export class CardDetailViewerModule { }
