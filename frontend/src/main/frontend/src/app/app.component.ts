import { Component, HostBinding } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of } from 'rxjs';
import { APP_VERSION } from './shared/header-footer/header-footer.component';
import { Router } from '@angular/router';
import { GameMenuService } from './game-menu.service';
import { AdminAuthService } from '../services/AdminAuthService';
import { AdminApiService } from '../services/AdminApiService';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  standalone: false
})
export class AppComponent {
  title = 'commander-simulator';
  readonly version: Observable<string>;
  adminMenuOpen = false;
  gameMenuOpen = false;
  navigationError = '';
  isAdminAuthenticated$: Observable<boolean>;

  constructor(private readonly http: HttpClient, private readonly router: Router, readonly gameMenu: GameMenuService, 
              private readonly adminAuth: AdminAuthService, private readonly adminApi: AdminApiService) {
    this.version = http.get<{version: string}>('http://localhost:8082/api/version').pipe(
      map(response => `version ${response.version}`),
      catchError(() => of(APP_VERSION))
    );
    
    this.isAdminAuthenticated$ = adminAuth.isAdminAuthenticated$;
  }

  flipAllCards(): void {
    this.gameMenu.cardArtSide.update(side => !side);
  }

  isOnGamePage(): boolean {
    return this.router.parseUrl(this.router.url).root.children['primary']?.segments
      .map(segment => segment.path).join('/') === 'cmdgame';
  }

  startFreshGame(): void {
    if (this.isOnGamePage() && !window.confirm('Start a fresh game? Unsaved changes to the current game will be lost.')) {
      return;
    }
    this.navigationError = '';
    this.router.navigate(['/cmdgame']).then(navigated => {
      if (navigated) {
        this.gameMenu.freshGameRequested.next();
      } else {
        this.navigationError = 'Could not navigate to the game.';
      }
    }).catch(() => this.navigationError = 'Could not navigate to the game.');
  }

  @HostBinding('class.dark-mode')
    isDarkMode = false;

  toggleAdminMenu(): void {
    this.adminMenuOpen = !this.adminMenuOpen;
    this.gameMenuOpen = false;
  }

  toggleGameMenu(): void {
    this.gameMenuOpen = !this.gameMenuOpen;
    this.adminMenuOpen = false;
  }

  closeAdminMenu(): void {
    this.adminMenuOpen = false;
  }

  closeGameMenu(): void {
    this.gameMenuOpen = false;
  }

  toggleTheme(): void {
    this.isDarkMode = !this.isDarkMode;
  }

  loginAsAdmin(): void {
    // Prompt for password only when user explicitly clicks the login button
    const password = window.prompt('Admin password (see the backend log if app.admin.password is not set)');
    if (password === null) {
      return; // User cancelled
    }
    
    this.adminApi.login(password).subscribe({
      next: () => { 
        this.adminAuth.setAuthenticated(true);
        window.location.reload(); // Reload to update UI state
      },
      error: (error) => {
        if (error?.status === 401) {
          this.navigationError = 'Invalid admin password.';
        } else {
          this.navigationError = 'Could not authenticate as admin.';
        }
      }
    });
  }

  logoutAsAdmin(): void {
    this.adminApi.post('/logout').subscribe({
      next: () => {
        this.adminAuth.setAuthenticated(false);
        window.location.reload(); // Reload to update UI state
      },
      error: () => {
        this.navigationError = 'Could not logout.';
      }
    });
  }
}
