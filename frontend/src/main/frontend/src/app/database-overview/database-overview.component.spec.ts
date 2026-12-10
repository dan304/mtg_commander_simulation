import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { of, Subject } from 'rxjs';
import { ImportService } from '../import.service';
import { DatabaseOverviewComponent } from './database-overview.component';

describe('DatabaseOverviewComponent imports', () => {
  it('disables the full import, removes test import, and refreshes deck statistics after upload', async () => {
    const upload = new Subject<string>();
    const service = jasmine.createSpyObj('ImportService', [
      'getDatabaseOverview',
      'getImportStats',
      'importDeck',
      'importCardArtUris'
    ]);
    service.getDatabaseOverview.and.returnValue(of({
      cardCount: 123, playerCount: 4, potentialCommandersCount: 10,
      lastImportStats: { importDate: null, cardsImported: 123, uniqueTypesImported: 2 }
    }));
    service.getImportStats.and.returnValue(of({ importDate: '2026-01-01', cardsImported: 6, uniqueTypesImported: 0 }));
    service.importDeck.and.returnValue(upload);
    await TestBed.configureTestingModule({
      declarations: [DatabaseOverviewComponent],
      imports: [CommonModule],
      providers: [{ provide: ImportService, useValue: service }],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();
    const fixture = TestBed.createComponent(DatabaseOverviewComponent);
    fixture.detectChanges();
    const buttons: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('.import-controls button'));
    expect(buttons.length).toBe(3);
    expect(buttons[0].disabled).toBeTrue();
    expect(fixture.componentInstance.cardCount).toBe(123);
    const file = new File(['Name Test\nDeck\n1 Card'], 'deck.txt', { type: 'text/plain' });
    fixture.componentInstance.preparedDeckFile = file;
    buttons[1].click();
    expect(service.importDeck).toHaveBeenCalledOnceWith(file);
    expect(service.getImportStats).toHaveBeenCalledTimes(1);
    upload.next('Imported');
    upload.complete();
    expect(service.getImportStats).toHaveBeenCalledTimes(2);
    expect(fixture.componentInstance.deckCardsImported).toBe(6);
  });
});
