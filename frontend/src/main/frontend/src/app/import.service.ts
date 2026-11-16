import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ImportService {
  private baseUrl = 'http://localhost:8081/api/import';

  constructor(private http: HttpClient) { }

  /**
   * Start the card import process
   * @param lines Number of lines to import (default 10000)
   * @param testOnly Whether to run in test mode (default true)
   */
  importCards(lines: number = 10000, testOnly: boolean = true): Observable<any> {
    const url = `${this.baseUrl}/cards?lines=${lines}&testOnly=${testOnly}`;
    return this.http.post(url, {});
  }

  /**
   * Get the latest import statistics
   */
  getImportStatistics(): Observable<any> {
    const url = `${this.baseUrl}/statistics`;
    return this.http.get(url);
  }
}