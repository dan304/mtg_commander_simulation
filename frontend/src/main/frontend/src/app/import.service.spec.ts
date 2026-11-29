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
    const upload = http.expectOne('http://localhost:8080/api/import/deck');
    expect(upload.request.method).toBe('POST');
    expect(upload.request.body instanceof FormData).toBeTrue();
    expect((upload.request.body as FormData).get('file')).toBe(file);
    upload.flush('Imported');
    service.getImportStats(true).subscribe();
    const stats = http.expectOne('http://localhost:8080/api/import/statistics?deckImport=true');
    stats.flush({ importDate: null, cardsImported: 0, uniqueTypesImported: 0 });
    http.verify();
  });
});
