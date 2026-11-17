import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ImportService {
  private readonly baseUrl = 'http://localhost:8080/api/import';

  constructor(private http: HttpClient) { }

  importCards(lines: number, testOnly: boolean): Observable<string> {
    const params = new HttpParams()
      .set('lines', lines)
      .set('testOnly', testOnly);
    return this.http.post(`${this.baseUrl}/cards`, null, {
      params,
      responseType: 'text'
    });
  }
}