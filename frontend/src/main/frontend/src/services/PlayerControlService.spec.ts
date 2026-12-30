import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { BehaviorSubject } from 'rxjs';
import { AdminAuthService } from './AdminAuthService';
import { PlayerControlService } from './PlayerControlService';
import { DisplayPreferencesService } from '../app/display-preferences.service';

describe('PlayerControlService', () => {
  let auth: BehaviorSubject<boolean>;
  let http: HttpTestingController;
  let service: PlayerControlService;
  const clearPreferences = () => document.cookie = 'commander_display_preferences=; Max-Age=0; Path=/; SameSite=Lax';

  beforeEach(() => {
    clearPreferences();
    auth = new BehaviorSubject(false);
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [{ provide: AdminAuthService, useValue: {
        isAdminAuthenticated$: auth.asObservable(), authResolved$: new BehaviorSubject(true).asObservable()
      } }]
    });
    http = TestBed.inject(HttpTestingController);
    service = TestBed.inject(PlayerControlService);
  });

  afterEach(() => {
    http.verify();
    clearPreferences();
  });

  it('reconciles a stale cookie to the authenticated server state without changing the server', () => {
    document.cookie = 'commander_display_preferences=dark.art.1; Max-Age=34560000; Path=/; SameSite=Lax';
    http.expectOne(request => request.url.endsWith('/player/session'))
      .flush({ authenticated: false, hasProtectedSeats: true });
    expect(service.isControlled(1)).toBeFalse();
    expect(service.canUseSeat(1)).toBeFalse();
    auth.next(true);
    http.expectOne(request => request.url.endsWith('/admin/control'))
      .flush({ adminControlledSeats: [2, 4], skipApproval: false });
    expect(service.isControlled(1)).toBeFalse();
    expect(service.isControlled(2)).toBeTrue();
    expect(TestBed.inject(DisplayPreferencesService).read()).toEqual({
      darkMode: true, cardArtSide: true, adminControlledSeats: [2, 4], autoPayOnCast: true, autoSave: false
    });
    http.expectNone(request => request.method === 'PUT');
  });

  it('does not grant control from the cookie when the admin settings request fails', () => {
    document.cookie = 'commander_display_preferences=light.ui.1; Max-Age=34560000; Path=/; SameSite=Lax';
    http.expectOne(request => request.url.endsWith('/player/session')).flush({ authenticated: false });
    auth.next(true);
    http.expectOne(request => request.url.endsWith('/admin/control'))
      .flush('offline', { status: 503, statusText: 'Unavailable' });
    expect(service.ready()).toBeFalse();
    expect(service.isControlled(1)).toBeFalse();
    expect(service.error()).toContain('permissions');
    expect(TestBed.inject(DisplayPreferencesService).read().adminControlledSeats).toEqual([1]);
  });

  it('updates the cookie only after confirmed changes and removes converted AI seats', () => {
    http.expectOne(request => request.url.endsWith('/player/session')).flush({ authenticated: false });
    auth.next(true);
    http.expectOne(request => request.url.endsWith('/admin/control'))
      .flush({ adminControlledSeats: [1], skipApproval: false });
    const preferences = TestBed.inject(DisplayPreferencesService);
    service.setControlled(2, true).subscribe({ error: () => undefined });
    http.expectOne(request => request.url.endsWith('/admin/control/seats/2'))
      .flush('failed', { status: 500, statusText: 'Failure' });
    expect(preferences.read().adminControlledSeats).toEqual([1]);
    service.setControlled(2, true).subscribe();
    http.expectOne(request => request.url.endsWith('/admin/control/seats/2'))
      .flush({ adminControlledSeats: [1, 2], skipApproval: false });
    expect(preferences.read().adminControlledSeats).toEqual([1, 2]);
    service.forgetControlledSeat(1);
    expect(preferences.read().adminControlledSeats).toEqual([2]);
    service.setControlled(2, false).subscribe();
    http.expectOne(request => request.url.endsWith('/admin/control/seats/2'))
      .flush({ adminControlledSeats: [], skipApproval: false });
    expect(preferences.read().adminControlledSeats).toEqual([]);
  });

  it('distinguishes an authenticated human seat from an admin-controlled seat', () => {
    http.expectOne(request => request.url.endsWith('/player/session'))
      .flush({ authenticated: true, seat: 1 });
    expect(service.canUseSeat(1)).toBeTrue();
    expect(service.canUseSeat(2)).toBeFalse();
    expect(service.needsPlayerWorkflow(1)).toBeTrue();
    auth.next(true);
    http.expectOne(request => request.url.endsWith('/admin/control'))
      .flush({ adminControlledSeats: [1, 3], skipApproval: false });
    expect(service.isControlled(1)).toBeTrue();
    expect(service.isControlled(3)).toBeTrue();
    expect(service.canUseSeat(2)).toBeTrue();
    expect(service.needsPlayerWorkflow(2)).toBeFalse();
  });

  it('keeps permissions unavailable when the session query fails', () => {
    http.expectOne(request => request.url.endsWith('/player/session'))
      .flush('offline', { status: 503, statusText: 'Unavailable' });
    expect(service.ready()).toBeFalse();
    expect(service.canUseSeat(1)).toBeFalse();
    expect(service.error()).toContain('permissions');
  });

  it('disables anonymous edits when any seat requires a PIN', () => {
    http.expectOne(request => request.url.endsWith('/player/session'))
      .flush({ authenticated: false, hasProtectedSeats: true });
    expect(service.canUseSeat(1)).toBeFalse();
  });

  it('updates the shared approval setting from the server response', () => {
    http.expectOne(request => request.url.endsWith('/player/session')).flush({ authenticated: false });
    auth.next(true);
    http.expectOne(request => request.url.endsWith('/admin/control'))
      .flush({ adminControlledSeats: [1], skipApproval: false });
    service.setSkipApproval(true).subscribe();
    const request = http.expectOne(value => value.url.endsWith('/admin/control/approval'));
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ skipApproval: true });
    request.flush({ adminControlledSeats: [1], skipApproval: true });
    expect(service.settings()?.skipApproval).toBeTrue();
  });
});
