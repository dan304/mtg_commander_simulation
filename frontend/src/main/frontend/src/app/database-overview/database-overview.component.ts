import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ImportService } from '../import.service';

@Component({
    selector: 'app-database-overview',
    templateUrl: './database-overview.component.html',
    styleUrls: ['./database-overview.component.scss'],
    standalone: false
})
export class DatabaseOverviewComponent implements OnInit {
  cardCount = 0;
  playerCount = 0;
  potentialCommandersCount = 0;
  lastImportDate = 'never';
  cardsImported = 0;
  uniqueTypesImported = 0;
  importInProgress = false;
  importMessage = '';
  importError = '';

  constructor(private importService: ImportService) { }

  ngOnInit(): void {
    this.loadDatabaseStats();
  }

  loadDatabaseStats(): void {
    // In a real implementation, this would call the backend API
    // For now, we'll use mock data to demonstrate the structure
    
    // Mock data - in a real app this would come from the API
    this.cardCount = 12500;
    this.playerCount = 0; // No explicit player entities in current model
    this.potentialCommandersCount = 3750;
    this.lastImportDate = '2026-11-12';
    this.cardsImported = 12500;
    this.uniqueTypesImported = 14;
  }

  startImport(): void {
    this.importInProgress = true;

    this.importMessage = '';
    this.importError = '';
    this.importService.importCards(0, false).subscribe({
      next: (response) => {
        this.importMessage = response;
        this.importInProgress = false;
      },
      error: (error) => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  startTestImport(): void {
    this.importInProgress = true;

    this.importMessage = '';
    this.importError = '';
    this.importService.importCards(1000, true).subscribe({
      next: (response) => {
        this.importMessage = response;
        this.importInProgress = false;
      },
      error: (error) => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }

  private getErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      return typeof error.error === 'string' ? error.error : error.message;
    }
    return error instanceof Error ? error.message : 'An unknown import error occurred.';
  }
}