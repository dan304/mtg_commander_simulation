import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CardAreaPreviewComponent } from './card-area-preview.component';
import { CardAreaModule } from '../shared/card-area/card-area.module';
import { CardDetailViewerModule } from '../shared/card-detail-viewer/card-detail-viewer.module';
import { HeaderFooterModule } from '../shared/header-footer/header-footer.module';

@NgModule({
  declarations: [
    CardAreaPreviewComponent
  ],
  imports: [
    CommonModule,
    CardAreaModule,
    CardDetailViewerModule,
    HeaderFooterModule
  ],
  exports: [
    CardAreaPreviewComponent
  ]
})
export class CardAreaPreviewModule { }
