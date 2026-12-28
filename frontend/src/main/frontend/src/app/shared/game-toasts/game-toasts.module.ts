import { NgModule } from '@angular/core';
import { GameNotificationDirective } from '../game-notification.directive';
import { GameToastsComponent } from './game-toasts.component';

@NgModule({
  imports: [GameNotificationDirective, GameToastsComponent],
  exports: [GameNotificationDirective, GameToastsComponent]
})
export class GameToastsModule {}
