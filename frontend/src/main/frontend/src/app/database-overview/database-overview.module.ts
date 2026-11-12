import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DatabaseOverviewComponent } from './database-overview.component';

@NgModule({
  declarations: [
    DatabaseOverviewComponent
  ],
  imports: [
    CommonModule
  ],
  exports: [
    DatabaseOverviewComponent
  ]
})
export class DatabaseOverviewModule { }