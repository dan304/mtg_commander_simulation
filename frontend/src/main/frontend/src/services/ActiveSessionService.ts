import { Injectable } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { API_BASE_URL } from '../environments/api';

export interface ActiveSessionState {
  interactionKey: string | null;
  slotKey: string | null;
  connected: boolean;
  gameVersion?: number | null;
}

@Injectable({ providedIn: 'root' })
export class ActiveSessionService {
  readonly changes = new Observable<ActiveSessionState>(subscriber => {
    const source = new EventSource(`${API_BASE_URL}/game/session-events`, { withCredentials: true });
    const disconnected = () => subscriber.next({ interactionKey: null, slotKey: null, connected: false });
    source.addEventListener('session', event => {
      let state: unknown;
      try {
        state = JSON.parse((event as MessageEvent<string>).data);
      } catch (error) {
        console.error('Invalid active-session event.', error);
        disconnected();
        return;
      }
      if (!state || typeof state !== 'object' || !('interactionKey' in state) || !('slotKey' in state)
        || (state.interactionKey !== null && typeof state.interactionKey !== 'string')
        || (state.slotKey !== null && typeof state.slotKey !== 'string')
        || ('gameVersion' in state && state.gameVersion !== null
          && (typeof state.gameVersion !== 'number' || !Number.isSafeInteger(state.gameVersion) || state.gameVersion < 0))) {
        console.error('Invalid active-session event shape.');
        disconnected();
        return;
      }
      subscriber.next({ interactionKey: state.interactionKey, slotKey: state.slotKey, connected: true,
        ...('gameVersion' in state ? { gameVersion: state.gameVersion as number | null } : {}) });
    });
    source.onerror = () => {
      console.warn('Active-session connection lost; waiting for automatic reconnection.');
      disconnected();
    };
    return () => source.close();
  }).pipe(shareReplay({ bufferSize: 1, refCount: true }));
}
