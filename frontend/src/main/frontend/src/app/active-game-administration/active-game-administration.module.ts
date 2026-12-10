import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';
import { AiMessageQueueComponent } from './ai-message-queue.component';

@NgModule({
  declarations: [ActiveGameAdministrationComponent, AiMessageQueueComponent],
  imports: [CommonModule, FormsModule]
})
export class ActiveGameAdministrationModule {}
