import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActiveGameAdministrationApiService } from './ActiveGameAdministrationApiService';

describe('ActiveGameAdministrationApiService', () => {
  it('posts the selected seat and edited message as JSON to the future admin endpoint', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const service = TestBed.inject(ActiveGameAdministrationApiService);
    const http = TestBed.inject(HttpTestingController);
    service.getActiveGame().subscribe();
    const game = http.expectOne('http://localhost:8082/api/admin/active-game');
    expect(game.request.withCredentials).toBeTrue();
    game.flush({ slotKey: 'save', turnNumber: 1, currentPhase: 'UPKEEP', currentPlayerId: 2, version: 3 });
    service.sendMessage(3, 'Edited message').subscribe();
    const request = http.expectOne('http://localhost:8082/api/admin/ai/messages');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ targetSeat: 3, message: 'Edited message' });
    expect(request.request.withCredentials).toBeTrue();
    request.flush({});
    http.verify();
  });
});
