import { Component, OnInit } from '@angular/core';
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
    
    // Call the import service to start the import process
    this.importService.importCards(10000, false).subscribe({
      next: (response) => {
        console.log('Import started successfully:', response);
        this.importInProgress = false;
        // Refresh stats after import
        this.loadDatabaseStats();
      },
      error: (error) => {
        console.error('Import failed:', error);
        this.importInProgress = false;
        alert('Import failed. Check console for details.');
      }
    });
  }

  startTestImport(): void {
    this.importInProgress = true;
    
    // Call the import service to start a test import process
    this.importService.importCards(1000, true).subscribe({
      next: (response) => {
        console.log('Test import started successfully:', response);
        this.importInProgress = false;
        // Refresh stats after import
        this.loadDatabaseStats();
      },
      error: (error) => {
        console.error('Test import failed:', error);
        this.importInProgress = false;
        alert('Test import failed. Check console for details.');
      }
    });
  }
}