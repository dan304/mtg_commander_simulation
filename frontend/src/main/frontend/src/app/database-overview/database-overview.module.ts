import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DatabaseOverviewComponent } from './database-overview.component';
import { HeaderFooterModule } from '../shared/header-footer/header-footer.module';

@NgModule({
  declarations: [
    DatabaseOverviewComponent
  ],
  imports: [
    CommonModule,
    HeaderFooterModule
  ],
  exports: [
    DatabaseOverviewComponent
  ]
})
export class DatabaseOverviewModule { }
