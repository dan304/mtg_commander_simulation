import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ImportService } from './import.service';

describe('ImportService', () => {
  it('sends the selected deck as a multipart file and uses the statistics endpoint', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), ImportService] });
    const service = TestBed.inject(ImportService);
    const http = TestBed.inject(HttpTestingController);
    const file = new File(['deck'], 'deck.txt', { type: 'text/plain' });
    service.importDeck(file).subscribe();
    const upload = http.expectOne('http://localhost:8082/api/import/deck');
    expect(upload.request.method).toBe('POST');
    expect(upload.request.body instanceof FormData).toBeTrue();
    expect((upload.request.body as FormData).get('file')).toBe(file);
    upload.flush('Imported');
    service.getImportStats(true).subscribe();
    const stats = http.expectOne('http://localhost:8082/api/import/statistics?deckImport=true');
    stats.flush({ importDate: null, cardsImported: 0, uniqueTypesImported: 0 });
    service.syncCardArt().subscribe(result => expect(result.failed).toBe(2));
    const sync = http.expectOne('http://localhost:8082/api/import/card-art-sync');
    expect(sync.request.method).toBe('POST');
    sync.flush({ downloaded: 1, reused: 0, skipped: 0, unmatched: 0, failed: 2, persisted: 1 });
    service.syncDeckCardArt(7).subscribe();
    const deckSync = http.expectOne('http://localhost:8082/api/admin/card-art-sync/7');
    expect(deckSync.request.method).toBe('POST');
    expect(deckSync.request.withCredentials).toBeTrue();
    expect(deckSync.request.headers.has('X-XSRF-TOKEN')).toBeTrue();
    deckSync.flush({ downloaded: 1, reused: 0, skipped: 0, unmatched: 0, failed: 0, persisted: 1 });
    http.verify();
  });
});
