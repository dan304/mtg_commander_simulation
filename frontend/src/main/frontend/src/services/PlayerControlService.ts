import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, catchError, combineLatest, filter, map, of, switchMap, tap } from 'rxjs';
import { API_BASE_URL } from '../environments/api';
import { AdminApiService } from './AdminApiService';
import { AdminAuthService } from './AdminAuthService';
import { DisplayPreferencesService } from '../app/display-preferences.service';

export interface AdminControlSettings {
  adminControlledSeats: number[];
  skipApproval: boolean;
}

export type PlayerInteractionAction = 'DRAW' | 'SET_LIFE' | 'SET_POISON' | 'SET_COMMANDER_DAMAGE'
  | 'SCRY' | 'SURVEIL' | 'SEARCH_IN_DECK' | 'SHUFFLE' | 'EDIT_HAND';

export interface PlayerInteractionRequest {
  slotKey: string;
  gameVersion: number;
  seat: number;
  action: PlayerInteractionAction;
  amount?: number;
  commanderSourceSeat?: number;
  libraryIds?: number[];
  handIds?: number[];
  keepOnTop?: number[];
  toGraveyard?: number[];
  newHandIds?: number[];
  newLibraryIds?: number[];
  searchOptions?: {
    mode: 'ALL' | 'FILTERED' | 'SECTION';
    textFilter: string;
    types: string[];
    searchFirstHalf: boolean;
    destination: 'HAND' | 'BATTLEFIELD' | 'LIBRARY_TOP' | 'LIBRARY_BOTTOM';
    reveal: boolean;
    shuffle: boolean;
    tapped: boolean;
  };
}

export interface PlayerInteractionResult {
  status: 'PENDING' | 'COMPLETED' | 'ACTION_STARTED';
  decisionId: number;
  gameVersion: number | null;
  playerState: {
    seat: number;
    life: number;
    poison: number;
    commanderDamage: Record<number, number>;
    libraryIds: number[];
    handIds: number[];
    graveyardIds: number[];
  } | null;
}

@Injectable({ providedIn: 'root' })
export class PlayerControlService {
  readonly admin = signal(false);
  readonly playerSeat = signal<number | null>(null);
  readonly hasProtectedSeats = signal(false);
  readonly settings = signal<AdminControlSettings | null>(null);
  readonly ready = signal(false);
  readonly error = signal('');

  constructor(private readonly adminApi: AdminApiService, private readonly auth: AdminAuthService,
              private readonly http: HttpClient, private readonly preferences: DisplayPreferencesService) {
    combineLatest([this.auth.isAdminAuthenticated$, this.auth.authResolved$]).pipe(
      filter(([, resolved]) => resolved),
      map(([admin]) => admin),
      tap(admin => {
        this.admin.set(admin);
        this.playerSeat.set(null);
        this.hasProtectedSeats.set(false);
        this.settings.set(null);
        this.ready.set(false);
        this.error.set('');
      }),
      switchMap(admin => {
        const request: Observable<{ settings: AdminControlSettings | null; seat: number | null; protectedSeats: boolean }> = admin
          ? this.adminApi.get<AdminControlSettings>('/control').pipe(map(settings => ({ settings, seat: null, protectedSeats: false })))
          : this.http.get<{ authenticated: boolean; seat?: number; hasProtectedSeats: boolean }>(`${API_BASE_URL}/player/session`,
            { withCredentials: true }).pipe(
            map(session => ({ settings: null, seat: session.authenticated ? session.seat ?? null : null,
              protectedSeats: session.hasProtectedSeats !== false })));
        return request.pipe(catchError(() => {
          this.error.set('Could not load player-control permissions.');
          return of(null);
        }));
      })
    ).subscribe(result => {
      if (result) {
        if (result.settings) {
          this.updateSettings(result.settings);
        } else {
          this.settings.set(null);
        }
        this.playerSeat.set(result.seat);
        this.hasProtectedSeats.set(result.protectedSeats);
        this.ready.set(true);
      }
    });
  }

  isControlled(seat: number): boolean {
    return this.admin() && this.settings()?.adminControlledSeats.includes(seat) === true;
  }

  canUseSeat(seat: number): boolean {
    return this.ready() && (this.admin() || this.playerSeat() === seat
      || (this.playerSeat() === null && !this.hasProtectedSeats()));
  }

  needsPlayerWorkflow(seat: number): boolean {
    return this.isControlled(seat) || (!this.admin() && this.playerSeat() === seat);
  }

  setControlled(seat: number, enabled: boolean): Observable<AdminControlSettings> {
    return this.adminApi.put<AdminControlSettings>(`/control/seats/${seat}`, { enabled }).pipe(
      tap(settings => this.updateSettings(settings)));
  }

  forgetControlledSeat(seat: number): void {
    const settings = this.settings();
    if (settings) {
      this.updateSettings({ ...settings, adminControlledSeats: settings.adminControlledSeats.filter(value => value !== seat) });
    }
  }

  setSkipApproval(skipApproval: boolean): Observable<AdminControlSettings> {
    return this.adminApi.put<AdminControlSettings>('/control/approval', { skipApproval }).pipe(
      tap(settings => this.updateSettings(settings)));
  }

  private updateSettings(settings: AdminControlSettings): void {
    this.preferences.setAdminControlledSeats(settings.adminControlledSeats);
    this.settings.set(settings);
  }

  submitInteraction(request: PlayerInteractionRequest): Observable<PlayerInteractionResult> {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return this.http.post<PlayerInteractionResult>(
      `${API_BASE_URL}/player/interactions`, request,
      { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } });
  }
}
