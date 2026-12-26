import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActiveGameAdministrationApiService } from './ActiveGameAdministrationApiService';

describe('ActiveGameAdministrationApiService', () => {
  it('uses authenticated admin requests to inspect and add versioned floating mana', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const service = TestBed.inject(ActiveGameAdministrationApiService);
    const http = TestBed.inject(HttpTestingController);
    document.cookie = 'XSRF-TOKEN=mana-test-token; path=/';
    service.getFloatingMana().subscribe();
    const current = http.expectOne('http://localhost:8082/api/admin/floating-mana');
    expect(current.request.withCredentials).toBeTrue();
    current.flush({});
    service.addFloatingMana('save', 3, '1:0', 2, { U: 2 }).subscribe();
    const add = http.expectOne('http://localhost:8082/api/admin/floating-mana');
    expect(add.request.body).toEqual({ slotKey: 'save', gameVersion: 3, interactionKey: '1:0', seat: 2, mana: { U: 2 } });
    expect(add.request.headers.get('X-XSRF-TOKEN')).toBe('mana-test-token');
    add.flush({});
    service.setFloatingManaExpires('save', 4, '1:0', 2, false).subscribe();
    const expiration = http.expectOne('http://localhost:8082/api/admin/floating-mana/expiration');
    expect(expiration.request.body).toEqual({
      slotKey: 'save', gameVersion: 4, interactionKey: '1:0', seat: 2, floatingManaExpires: false
    });
    expect(expiration.request.withCredentials).toBeTrue();
    expect(expiration.request.headers.get('X-XSRF-TOKEN')).toBe('mana-test-token');
    expiration.flush({});
    document.cookie = 'XSRF-TOKEN=; Max-Age=0; path=/';
    http.verify();
  });

  it('posts the selected seat and message and accepts a queued response', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const service = TestBed.inject(ActiveGameAdministrationApiService);
    const http = TestBed.inject(HttpTestingController);
    service.getActiveGame().subscribe();
    const game = http.expectOne('http://localhost:8082/api/admin/active-game');
    expect(game.request.withCredentials).toBeTrue();
    game.flush({ slotKey: 'save', turnNumber: 1, currentPhase: 'UPKEEP', currentPlayerId: 2, version: 3 });
    service.sendTextMessage('save', 3, 'Edited message', null).subscribe();
    const request = http.expectOne('http://localhost:8082/api/admin/messages');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ slotKey: 'save', seat: 3, text: 'Edited message', parentId: null });
    expect(request.request.withCredentials).toBeTrue();
    request.flush({ id: 1, aiResponseStatus: 'PENDING' }, { status: 201, statusText: 'Created' });
    http.verify();
  });
});
