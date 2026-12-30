import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { GameMenuService } from '../app/game-menu.service';
import { API_BASE_URL } from '../environments/api';
import { AUTO_SAVE_HEARTBEAT_MS, AutoSaveService } from './AutoSaveService';

describe('AutoSaveService', () => {
  const api = `${API_BASE_URL}/game/auto-save`;
  const isAutoSave = (request: { url: string }) => request.url === api;
  const clearCookie = () => document.cookie = 'commander_display_preferences=; Max-Age=0; Path=/';

  beforeEach(() => {
    clearCookie();
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
  });
  afterEach(clearCookie);

  it('is off by default and sends nothing', fakeAsync(() => {
    const service = TestBed.inject(AutoSaveService);
    service.resume();
    tick(AUTO_SAVE_HEARTBEAT_MS);
    TestBed.inject(HttpTestingController).verify();
    expect(TestBed.inject(GameMenuService).autoSave()).toBeFalse();
  }));

  it('reports unsaved moves while on, survives errors and stops when switched off', fakeAsync(() => {
    const service = TestBed.inject(AutoSaveService);
    const menu = TestBed.inject(GameMenuService);
    const http = TestBed.inject(HttpTestingController);
    service.toggle();
    tick();
    const first = http.expectOne(isAutoSave);
    expect(first.request.body).toEqual({ board: null });
    const client = first.request.params.get('client');
    expect(client).toBeTruthy();
    first.flush('down', { status: 500, statusText: 'Server Error' });

    menu.unsavedBoard = () => ({ slotKey: 'save-1' });
    tick(AUTO_SAVE_HEARTBEAT_MS);
    const second = http.expectOne(isAutoSave);
    expect(second.request.body).toEqual({ board: { slotKey: 'save-1' } });
    second.flush(null);

    service.toggle();
    const stop = http.expectOne(isAutoSave);
    expect(stop.request.method).toBe('DELETE');
    expect(stop.request.params.get('client')).toBe(client);
    tick(AUTO_SAVE_HEARTBEAT_MS);
    http.verify();
  }));

  it('switches itself off when another browser already auto saves', fakeAsync(() => {
    const service = TestBed.inject(AutoSaveService);
    const http = TestBed.inject(HttpTestingController);
    service.toggle();
    tick();
    http.expectOne(isAutoSave).flush({}, { status: 409, statusText: 'Conflict' });

    expect(TestBed.inject(GameMenuService).autoSave()).toBeFalse();
    expect(service.refused()).toBeTrue();
    tick(AUTO_SAVE_HEARTBEAT_MS);
    http.verify();
  }));
});
