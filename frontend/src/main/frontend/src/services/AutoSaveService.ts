import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, OnDestroy, signal } from '@angular/core';
import { catchError, EMPTY, exhaustMap, Subscription, timer } from 'rxjs';
import { GameMenuService } from '../app/game-menu.service';
import { API_BASE_URL } from '../environments/api';

export const AUTO_SAVE_HEARTBEAT_MS = 15000;
const CLIENT_KEY = 'commander.autoSaveClient';

/**
 * Tells the backend that this browser wants auto saves. The backend writes them once a minute;
 * errors stay silent here and are only logged there. Only one browser at a time may auto save.
 */
@Injectable({ providedIn: 'root' })
export class AutoSaveService implements OnDestroy {
  private readonly url = `${API_BASE_URL}/game/auto-save`;
  private heartbeats: Subscription | null = null;
  private readonly refusedState = signal(false);
  /** True after another browser was found to have auto save on already. */
  readonly refused = this.refusedState.asReadonly();

  constructor(private readonly http: HttpClient, private readonly gameMenu: GameMenuService) {}

  /** Resumes the heartbeat when auto save was left on in an earlier visit. */
  resume(): void {
    if (this.gameMenu.autoSave()) {
      this.startHeartbeat();
    }
  }

  toggle(): void {
    this.refusedState.set(false);
    this.gameMenu.toggleAutoSave();
    if (this.gameMenu.autoSave()) {
      this.startHeartbeat();
    } else {
      this.stopHeartbeat();
      this.http.delete(this.url, this.options()).pipe(catchError(() => EMPTY)).subscribe();
    }
  }

  ngOnDestroy(): void {
    this.stopHeartbeat();
  }

  private startHeartbeat(): void {
    this.stopHeartbeat();
    this.heartbeats = timer(0, AUTO_SAVE_HEARTBEAT_MS).pipe(
      exhaustMap(() => this.http.put(this.url, { board: this.gameMenu.unsavedBoard?.() ?? null },
        this.options()).pipe(catchError((error: HttpErrorResponse) => {
          if (error.status === 409) {
            this.refuse();
          }
          return EMPTY;
        })))
    ).subscribe();
  }

  private refuse(): void {
    this.stopHeartbeat();
    if (this.gameMenu.autoSave()) {
      this.gameMenu.toggleAutoSave();
    }
    this.refusedState.set(true);
  }

  /** The id is shared by all tabs, so one browser counts as one auto saver. */
  private options(): { withCredentials: boolean; params: { client: string } } {
    let client = localStorage.getItem(CLIENT_KEY);
    if (!client) {
      client = `${Date.now().toString(36)}-${Math.random().toString(36).slice(2)}`;
      localStorage.setItem(CLIENT_KEY, client);
    }
    return { withCredentials: true, params: { client } };
  }

  private stopHeartbeat(): void {
    this.heartbeats?.unsubscribe();
    this.heartbeats = null;
  }
}
