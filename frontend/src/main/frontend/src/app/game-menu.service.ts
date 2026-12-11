import { Injectable, signal } from '@angular/core';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class GameMenuService {
  readonly cardArtSide = signal<boolean | null>(null);
  readonly freshGameRequested = new Subject<void>();
}
