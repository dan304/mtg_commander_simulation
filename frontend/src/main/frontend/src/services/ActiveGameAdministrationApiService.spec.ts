import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActiveGameAdministrationApiService } from './ActiveGameAdministrationApiService';

describe('ActiveGameAdministrationApiService', () => {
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
