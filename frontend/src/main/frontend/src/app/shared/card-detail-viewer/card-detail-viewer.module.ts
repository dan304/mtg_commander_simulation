import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CardDetailViewerComponent } from './card-detail-viewer.component';

@NgModule({
  declarations: [
    CardDetailViewerComponent
  ],
  imports: [
    CommonModule
  ],
  exports: [
    CardDetailViewerComponent
  ]
})
export class CardDetailViewerModule { }
