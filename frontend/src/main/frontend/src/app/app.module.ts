import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import Aura from '@primeuix/themes/aura';
import { providePrimeNG } from 'primeng/config';
import { DialogModule } from 'primeng/dialog';
import { PasswordModule } from 'primeng/password';

import { AppComponent } from './app-shell/app.component';
import { HomeComponent } from './home/home.component';
import { GamePageComponent } from './game-page/game-page.component';
import { DatabaseOverviewComponent } from './database-overview/database-overview.component';
import { CardAreaPreviewComponent } from './card-area-preview/card-area-preview.component';
import { GamePageModule } from './game-page/game-page.module';
import { DatabaseOverviewModule } from './database-overview/database-overview.module';
import { CardAreaPreviewModule } from './card-area-preview/card-area-preview.module';
import { HeaderFooterModule } from './shared/header-footer/header-footer.module';
import { DeckAssignmentModule } from './deck-assignment/deck-assignment.module';
import { RouterModule, Routes } from '@angular/router';
import { DeckAssignmentPageComponent } from './deck-assignment/deck-assignment-page.component';
import { EndpointsOverviewModule } from './endpoints-overview/endpoints-overview.module';
import { EndpointsOverviewComponent } from './endpoints-overview/endpoints-overview.component';
import { ActiveGameAdministrationComponent } from './active-game-administration/active-game-administration.component';
import { ActiveGameAdministrationModule } from './active-game-administration/active-game-administration.module';
import { GameToastsModule } from './shared/game-toasts/game-toasts.module';
import { MessageService } from 'primeng/api';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'cmdgame', component: GamePageComponent },
  { path: 'database-overview', component: DatabaseOverviewComponent },
  { path: 'deckassignment', component: DeckAssignmentPageComponent },
  { path: 'cardAreaPreview', component: CardAreaPreviewComponent },
  { path: 'activeGameAdministration', component: ActiveGameAdministrationComponent },
  { path: 'endpoints-overview', component: EndpointsOverviewComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  declarations: [
    AppComponent,
    HomeComponent
  ],
  imports: [
    BrowserModule,
    GameToastsModule,
    FormsModule,
    DialogModule,
    PasswordModule,
    GamePageModule,
    DatabaseOverviewModule,
    CardAreaPreviewModule,
    DeckAssignmentModule,
    EndpointsOverviewModule,
    ActiveGameAdministrationModule,
    HeaderFooterModule,
    RouterModule.forRoot(routes)
  ],
  providers: [
    MessageService,
    provideHttpClient(withInterceptorsFromDi()),
    providePrimeNG({
      theme: {
        preset: Aura,
        options: { darkModeSelector: '.dark-mode' }
      }
    })
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
