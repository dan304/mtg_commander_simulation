import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { GameSession } from '../entities/GameSession';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class SharedService {

  private readonly baseUrl = 'http://localhost:8080/api/game';

  constructor(private http: HttpClient) { }

  getSaveSlots(): Observable<GameSession[]> {
    return this.http.get<GameSession[]>(this.baseUrl + '/slots');
  }
}
