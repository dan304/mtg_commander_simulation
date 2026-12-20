import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { CardArtPreviewCacheService } from './card-art-preview-cache.service';

describe('CardArtPreviewCacheService', () => {
  let service: CardArtPreviewCacheService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(CardArtPreviewCacheService);
    http = TestBed.inject(HttpTestingController);
    let nextUrl = 0;
    spyOn(URL, 'createObjectURL').and.callFake(() => `blob:art-${nextUrl++}`);
    spyOn(URL, 'revokeObjectURL');
  });

  afterEach(() => {
    http.verify();
    service.ngOnDestroy();
  });

  it('deduplicates requests and evicts the oldest of 50 images without refreshing its order', () => {
    const first = service.get('0.jpg');
    let firstUrl = '';
    first.image.subscribe(url => firstUrl = url);
    expect(first.cached).toBeFalse();
    expect(service.get('0.jpg').cached).toBeFalse();
    http.expectOne('http://localhost:8082/api/card-art/0.jpg').flush(new Blob(['0']));
    expect(firstUrl).toBe('blob:art-0');
    for (let index = 1; index < 50; index++) {
      service.get(`${index}.jpg`);
      http.expectOne(`http://localhost:8082/api/card-art/${index}.jpg`).flush(new Blob([`${index}`]));
    }
    expect(service.get('0.jpg').cached).toBeTrue();
    service.get('50.jpg');
    expect(URL.revokeObjectURL).toHaveBeenCalledOnceWith('blob:art-0');
    http.expectOne('http://localhost:8082/api/card-art/50.jpg').flush(new Blob(['50']));
    expect(service.get('1.jpg').cached).toBeTrue();
    expect(service.get('0.jpg').cached).toBeFalse();
    http.expectOne('http://localhost:8082/api/card-art/0.jpg').flush(new Blob(['new']));
  });

  it('removes failed downloads and permits another attempt', () => {
    spyOn(console, 'warn');
    let failed = false;
    service.get('missing.jpg').image.subscribe({ error: () => failed = true });
    http.expectOne('http://localhost:8082/api/card-art/missing.jpg')
      .flush(new Blob(['missing']), { status: 404, statusText: 'Not Found' });
    expect(failed).toBeTrue();
    expect(console.warn).toHaveBeenCalled();
    expect(service.get('missing.jpg').cached).toBeFalse();
    http.expectOne('http://localhost:8082/api/card-art/missing.jpg').flush(new Blob(['restored']));
    expect(service.get('missing.jpg').cached).toBeTrue();
  });

  it('cancels an evicted download and notifies a waiting preview', () => {
    let failed = false;
    service.get('pending.jpg').image.subscribe({ error: () => failed = true });
    const pending = http.expectOne('http://localhost:8082/api/card-art/pending.jpg');
    for (let index = 0; index < 50; index++) {
      service.get(`${index}.jpg`);
      http.expectOne(`http://localhost:8082/api/card-art/${index}.jpg`).flush(new Blob([`${index}`]));
    }
    expect(pending.cancelled).toBeTrue();
    expect(failed).toBeTrue();
    expect(service.get('pending.jpg').cached).toBeFalse();
    http.expectOne('http://localhost:8082/api/card-art/pending.jpg').flush(new Blob(['retry']));
  });
});
