import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DatabaseOverviewComponent } from './database-overview.component';
import { HeaderFooterComponent } from "../shared/header-footer/header-footer.component";

@NgModule({
  declarations: [
    DatabaseOverviewComponent
  ],
  imports: [
    CommonModule,
    HeaderFooterComponent
  ],
  exports: [
    DatabaseOverviewComponent
  ]
})
export class DatabaseOverviewModule { }