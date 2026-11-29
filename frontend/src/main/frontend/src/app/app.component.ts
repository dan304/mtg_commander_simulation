import { Component, HostBinding } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of } from 'rxjs';
import { APP_VERSION } from './shared/header-footer/header-footer.component';

@Component({
    selector: 'app-root',
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.scss'],
    standalone: false
})
export class AppComponent {
  title = 'commander-simulator';
  readonly version: Observable<string>;

  constructor(http: HttpClient) {
    this.version = http.get<{version: string}>('http://localhost:8080/api/version').pipe(
      map(response => `version ${response.version}`),
      catchError(() => of(APP_VERSION))
    );
  }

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