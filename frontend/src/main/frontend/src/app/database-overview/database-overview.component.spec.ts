import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject, of, Subject, throwError } from 'rxjs';
import { ImportService } from '../import.service';
import { AdminApiService } from '../../services/AdminApiService';
import { AdminAuthService } from '../../services/AdminAuthService';
import { DatabaseOverviewComponent } from './database-overview.component';

describe('DatabaseOverviewComponent imports', () => {
  it('disables the full import, removes test import, and refreshes deck statistics after upload', async () => {
    const upload = new Subject<string>();
    const authenticated = new BehaviorSubject(false);
    const service = jasmine.createSpyObj('ImportService', [
      'getDatabaseOverview',
      'getImportStats',
      'getTableInfo',
      'importDeck',
      'importCardArtUris',
      'syncCardArt'
    ]);
    service.getDatabaseOverview.and.returnValue(of({
      cardCount: 123, playerCount: 4, potentialCommandersCount: 10,
      lastImportStats: { importDate: null, cardsImported: 123, uniqueTypesImported: 2 }
    }));
    service.getImportStats.and.returnValue(of({ importDate: '2026-01-01', cardsImported: 6, uniqueTypesImported: 0 }));
    service.getTableInfo.and.returnValue(of([]));
    service.importDeck.and.returnValue(upload);
    await TestBed.configureTestingModule({
      declarations: [DatabaseOverviewComponent],
      imports: [CommonModule],
      providers: [
        { provide: ImportService, useValue: service },
        { provide: AdminApiService, useValue: jasmine.createSpyObj('AdminApiService', ['post']) },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated$: authenticated.asObservable() } }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();
    const fixture = TestBed.createComponent(DatabaseOverviewComponent);
    fixture.detectChanges();
    const buttons: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('.import-controls button'));
    expect(buttons.length).toBe(4);
    expect(buttons[0].disabled).toBeTrue();
    expect(buttons.slice(1).every(button => button.disabled)).toBeTrue();
    buttons[1].click();
    buttons[2].click();
    buttons[3].click();
    expect(service.importDeck).not.toHaveBeenCalled();
    expect(service.importCardArtUris).not.toHaveBeenCalled();
    expect(service.syncCardArt).not.toHaveBeenCalled();
    authenticated.next(true);
    fixture.detectChanges();
    expect(buttons[0].disabled).toBeTrue();
    expect(buttons.slice(1).every(button => !button.disabled)).toBeTrue();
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
    const sync = new Subject<{ downloaded: number; reused: number; skipped: number; unmatched: number; failed: number; persisted: number }>();
    service.syncCardArt.and.returnValue(sync);
    buttons[3].click();
    fixture.detectChanges();
    expect(buttons[2].disabled).toBeTrue();
    expect(buttons[3].disabled).toBeTrue();
    sync.next({ downloaded: 1, reused: 2, skipped: 3, unmatched: 4, failed: 5, persisted: 6 });
    expect(fixture.componentInstance.importMessage).toContain('5 failed');
    expect(fixture.componentInstance.importInProgress).toBeFalse();
    authenticated.next(false);
    fixture.detectChanges();
    expect(buttons.slice(1).every(button => button.disabled)).toBeTrue();
  });

  it('submits one backup and displays the saved filename', async () => {
    const backup = new Subject<{ fileName: string }>();
    const admin = jasmine.createSpyObj('AdminApiService', ['post']);
    admin.post.and.returnValue(backup);
    const service = jasmine.createSpyObj('ImportService', ['getDatabaseOverview', 'getImportStats', 'getTableInfo']);
    service.getDatabaseOverview.and.returnValue(of({
      lastImportStats: { importDate: null, cardsImported: 0, uniqueTypesImported: 0 }
    }));
    service.getImportStats.and.returnValue(of({ importDate: null, cardsImported: 0, uniqueTypesImported: 0 }));
    service.getTableInfo.and.returnValue(of([]));
    await TestBed.configureTestingModule({
      declarations: [DatabaseOverviewComponent],
      imports: [CommonModule],
      providers: [
        { provide: ImportService, useValue: service },
        { provide: AdminApiService, useValue: admin },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated$: of(false) } }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();
    const fixture = TestBed.createComponent(DatabaseOverviewComponent);
    fixture.detectChanges();
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.backup-controls button');
    button.click();
    fixture.detectChanges();
    expect(admin.post).toHaveBeenCalledOnceWith('/database/backup');
    expect(button.disabled).toBeTrue();
    backup.next({ fileName: 'test.dump' });
    backup.complete();
    fixture.detectChanges();
    expect(button.disabled).toBeFalse();
    expect(fixture.nativeElement.querySelector('.backup-controls [role=status]').textContent).toContain('test.dump');
    admin.post.and.returnValue(throwError(() => new HttpErrorResponse({ status: 401 })));
    button.click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.backup-controls [role=alert]').textContent)
      .toContain('log in as an administrator');
  });
});
