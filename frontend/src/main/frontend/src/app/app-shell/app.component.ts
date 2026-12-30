import { Component, HostBinding } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of } from 'rxjs';
import { APP_VERSION } from '../shared/header-footer/header-footer.component';
import { Router } from '@angular/router';
import { GameMenuService } from '../game-menu.service';
import { AdminAuthService } from '../../services/AdminAuthService';
import { AdminApiService } from '../../services/AdminApiService';
import { API_BASE_URL } from '../../environments/api';
import { PlayerControlService } from '../../services/PlayerControlService';
import { DisplayPreferencesService } from '../display-preferences.service';
import { AutoSaveService } from '../../services/AutoSaveService';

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
  loginVisible = false;
  loginRole: 'admin' | 'player' = 'admin';
  adminPassword = '';
  playerPin = '';
  playerSeat = 1;
  loginError = '';
  loginBusy = false;
  approvalBusy = false;

  constructor(private readonly http: HttpClient, private readonly router: Router, readonly gameMenu: GameMenuService,
              private readonly adminAuth: AdminAuthService, private readonly adminApi: AdminApiService,
              readonly playerControl: PlayerControlService, private readonly preferences: DisplayPreferencesService,
              readonly autoSave: AutoSaveService) {
    autoSave.resume();
    this.isDarkMode = preferences.read().darkMode;
    this.version = http.get<{version: string}>(`${API_BASE_URL}/version`).pipe(
      map(response => `version ${response.version}`),
      catchError(() => of(APP_VERSION))
    );

    this.isAdminAuthenticated$ = adminAuth.isAdminAuthenticated$;
  }

  flipAllCards(): void {
    this.gameMenu.toggleCardArtSide();
  }

  toggleApproval(): void {
    if (this.approvalBusy || !this.playerControl.settings()) {
      return;
    }
    this.approvalBusy = true;
    this.navigationError = '';
    this.playerControl.setSkipApproval(!this.playerControl.settings()!.skipApproval).subscribe({
      next: () => this.approvalBusy = false,
      error: () => {
        this.approvalBusy = false;
        this.navigationError = 'Could not change the approval setting.';
      }
    });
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
    this.preferences.setDarkMode(this.isDarkMode);
  }

  openLogin(): void {
    this.loginRole = 'admin';
    this.loginError = '';
    this.loginVisible = true;
  }

  clearLogin(): void {
    this.adminPassword = '';
    this.playerPin = '';
    this.loginError = '';
  }

  submitLogin(): void {
    if (this.loginBusy) {
      return;
    }
    this.loginError = '';
    this.loginBusy = true;
    if (this.loginRole === 'player') {
      if (!/^[0-9]{4}$/.test(this.playerPin)) {
        this.loginBusy = false;
        this.loginError = 'Enter a four-digit player PIN.';
        return;
      }
      this.http.post<{authenticated: boolean; seat: number}>(
        `${API_BASE_URL}/player/login`,
        { seat: this.playerSeat, pin: this.playerPin },
        { withCredentials: true }
      ).subscribe({
        next: () => {
          this.clearLogin();
          window.location.reload();
        },
        error: (error) => {
          this.playerPin = '';
          this.loginBusy = false;
          this.loginError = error?.status === 401
            ? 'Invalid player PIN.'
            : 'Could not authenticate as player.';
        }
      });
      return;
    }
    if (!this.adminPassword) {
      this.loginBusy = false;
      return;
    }
    this.adminApi.login(this.adminPassword).subscribe({
      next: () => {
        this.clearLogin();
        this.adminAuth.setAuthenticated(true);
        window.location.reload();
      },
      error: (error) => {
        this.adminPassword = '';
        this.loginBusy = false;
        this.loginError = error instanceof Error && error.message === 'Invalid admin password.'
          ? error.message
          : error?.status === 429
            ? 'Too many login attempts. Please wait and try again.'
            : 'Could not authenticate as admin. Check the connection and try again.';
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
