import { Component, HostBinding } from '@angular/core';
import { APP_VERSION } from './shared/header-footer/header-footer.component';

@Component({
    selector: 'app-root',
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.scss'],
    standalone: false
})
export class AppComponent {
  title = 'commander-simulator';
  version = APP_VERSION;

  @HostBinding('class.dark-mode')
  isDarkMode = false;

  adminMenuOpen = false;

  toggleAdminMenu(): void {
    this.adminMenuOpen = !this.adminMenuOpen;
  }

  closeAdminMenu(): void {
    this.adminMenuOpen = false;
  }

  toggleTheme(): void {
    this.isDarkMode = !this.isDarkMode;
  }
}