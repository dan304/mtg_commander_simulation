import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SearchableCardStackComponent } from './searchable-card-stack.component';

@NgModule({
  declarations: [SearchableCardStackComponent],
  imports: [CommonModule, FormsModule],
  exports: [SearchableCardStackComponent]
})
export class SearchableCardStackModule { }
