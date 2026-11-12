import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-database-overview',
  templateUrl: './database-overview.component.html',
  styleUrls: ['./database-overview.component.scss']
})
export class DatabaseOverviewComponent implements OnInit {
  cardCount = 0;
  playerCount = 0;
  potentialCommandersCount = 0;
  lastImportDate = 'never';
  cardsImported = 0;
  uniqueTypesImported = 0;
  version = '0.2';

  constructor() { }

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
}