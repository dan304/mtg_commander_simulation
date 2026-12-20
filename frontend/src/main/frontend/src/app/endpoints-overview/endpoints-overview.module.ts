import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MultiSelectModule } from 'primeng/multiselect';
import { EndpointsOverviewComponent } from './endpoints-overview.component';

@NgModule({
  declarations: [EndpointsOverviewComponent],
  imports: [CommonModule, FormsModule, MultiSelectModule],
  exports: [EndpointsOverviewComponent]
})
export class EndpointsOverviewModule { }
