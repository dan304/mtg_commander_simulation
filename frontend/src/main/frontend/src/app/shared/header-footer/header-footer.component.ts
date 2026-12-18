import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of } from 'rxjs';
import { API_BASE_URL } from '../../../environments/api';

export const APP_VERSION = 'version 0.8.9';

@Component({
  selector: 'app-header-footer',
  templateUrl: './header-footer.component.html',
  styleUrls: ['./header-footer.component.scss'],
  standalone: false
})
export class HeaderFooterComponent {
  readonly version$: Observable<string>;

  constructor(http: HttpClient) {
    this.version$ = http.get<{version: string}>(`${API_BASE_URL}/version`).pipe(
      map(response => `version ${response.version}`),
      catchError(() => of(APP_VERSION))
    );
  }
}
