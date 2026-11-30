import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of } from 'rxjs';

export const APP_VERSION = 'version 0.8.3';

@Component({
    selector: 'app-header-footer',
    templateUrl: './header-footer.component.html',
    styleUrls: ['./header-footer.component.scss'],
    standalone: false
})
export class HeaderFooterComponent {
  readonly version$: Observable<string>;

  constructor(http: HttpClient) {
    this.version$ = http.get<{version: string}>('http://localhost:8080/api/version').pipe(
      map(response => `version ${response.version}`),
      catchError(() => of(APP_VERSION))
    );
  }
}