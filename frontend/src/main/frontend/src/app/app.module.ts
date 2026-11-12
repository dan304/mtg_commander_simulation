import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppComponent } from './app.component';
import { GamePageComponent } from './game-page/game-page.component';
import { DatabaseOverviewComponent } from './database-overview/database-overview.component';
import { HeaderFooterComponent } from './shared/header-footer/header-footer.component';
import { GamePageModule } from './game-page/game-page.module';
import { DatabaseOverviewModule } from './database-overview/database-overview.module';
import { HeaderFooterModule } from './shared/header-footer/header-footer.module';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  { path: '', component: AppComponent },
  { path: 'cmdgame', component: GamePageComponent },
  { path: 'database-overview', component: DatabaseOverviewComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  declarations: [
    AppComponent,
    HeaderFooterC omponent
  ],
  imports: [
    BrowserModule,
    GamePageModule,
    DatabaseOverviewModule,
    HeaderFooterModule,
    RouterModule.forRoot(routes)
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }