import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HeaderFooterModule } from '../shared/header-footer/header-footer.module';
import { DeckAssignmentPageComponent } from './deck-assignment-page.component';
import { DeckDetailViewerComponent } from './deck-detail-viewer/deck-detail-viewer.component';

@NgModule({
  declarations: [
    DeckAssignmentPageComponent,
    DeckDetailViewerComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    HeaderFooterModule
  ],
  exports: [
    DeckAssignmentPageComponent
  ]
})
export class DeckAssignmentModule { }
