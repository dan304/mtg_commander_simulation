import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';
import { AiMessageQueueComponent } from './ai-message-queue.component';
import { OrchestratorDecisionsComponent } from './orchestrator-decisions.component';
import { DiscardNotificationsComponent } from '../game-page/discard-notifications.component';

@NgModule({
  declarations: [ActiveGameAdministrationComponent, AiMessageQueueComponent, OrchestratorDecisionsComponent],
  imports: [CommonModule, FormsModule, RouterModule, ButtonModule, ToastModule, DiscardNotificationsComponent],
  providers: [MessageService]
})
export class ActiveGameAdministrationModule {}
