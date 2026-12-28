import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { HumanScryApiService, ScryView } from './HumanScryApiService';
import { API_BASE_URL } from '../environments/api';

describe('HumanScryApiService surveil', () => {
  let api: HumanScryApiService;
  let http: HttpTestingController;
  const view: ScryView = {
    id: 3, slotKey: 'game', seat: 1, amount: 2, version: 4, cards: [],
    stack: [], top: [7], bottom: [], graveyard: [8], stale: false
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(HumanScryApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends an explicit graveyard partition instead of bottom cards to the surveil endpoint', () => {
    api.complete(view, { version: 4, stack: [], top: [7], bottom: [8] }, 'surveil').subscribe();
    const request = http.expectOne(`${API_BASE_URL}/player/surveil/3/complete?slotKey=game&seat=1`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ version: 4, stack: [], top: [7], bottom: [], graveyard: [8] });
    expect(request.request.withCredentials).toBeTrue();
    request.flush({ previousGameVersion: 4, gameVersion: 5, libraryIds: [7], graveyardIds: [8] });
  });

  it('preserves administrator approval for a protected human initiating surveil', () => {
    api.start('game', 4, 1, 2, [7, 8], 'surveil').subscribe();
    http.expectOne(`${API_BASE_URL}/player/session`).flush({ authenticated: true, seat: 1 });
    const request = http.expectOne(`${API_BASE_URL}/player/interactions`);
    expect(request.request.body).toEqual({
      slotKey: 'game', gameVersion: 4, seat: 1, amount: 2, libraryIds: [7, 8], action: 'SURVEIL'
    });
    request.flush({ status: 'PENDING', decisionId: 9, gameVersion: null, playerState: null });
  });

  it('uses the shared administrator action endpoint for an AI seat', () => {
    api.start('game', 4, 2, 2, [7, 8], 'surveil', true).subscribe();
    const request = http.expectOne(`${API_BASE_URL}/admin/actions/surveil`);
    expect(request.request.body).toEqual({ slotKey: 'game', gameVersion: 4, seat: 2, amount: 2, libraryIds: [7, 8] });
    request.flush(view);
  });
});
