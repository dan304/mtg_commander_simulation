import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EndpointsOverviewComponent } from './endpoints-overview.component';

@NgModule({
  declarations: [EndpointsOverviewComponent],
  imports: [CommonModule, FormsModule],
  exports: [EndpointsOverviewComponent]
})
export class EndpointsOverviewModule { }
