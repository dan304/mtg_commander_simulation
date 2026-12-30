import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';
import { AiMessageQueueComponent } from './ai-message-queue/ai-message-queue.component';
import { OrchestratorDecisionsComponent } from './orchestrator-decisions/orchestrator-decisions.component';
import { DiscardNotificationsComponent } from '../game-page/discard-notifications/discard-notifications.component';
import { CombatReviewComponent } from './combat-review/combat-review.component';
import { HandLimitsComponent } from './hand-limits.component';
import { GameToastsModule } from '../shared/game-toasts/game-toasts.module';

@NgModule({
  declarations: [ActiveGameAdministrationComponent, AiMessageQueueComponent, OrchestratorDecisionsComponent],
  imports: [CommonModule, FormsModule, RouterModule, ButtonModule, DiscardNotificationsComponent,
    CombatReviewComponent, HandLimitsComponent, GameToastsModule]
})
export class ActiveGameAdministrationModule {}
