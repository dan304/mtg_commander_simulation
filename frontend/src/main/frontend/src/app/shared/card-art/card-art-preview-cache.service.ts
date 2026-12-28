import { HttpClient } from '@angular/common/http';
import { Injectable, OnDestroy } from '@angular/core';
import { Observable, ReplaySubject, Subscription } from 'rxjs';
import { cardArtUrl } from './card-art';

interface CachedArt {
  result: ReplaySubject<string>;
  objectUrl: string | null;
  request: Subscription | null;
}

@Injectable({ providedIn: 'root' })
export class CardArtPreviewCacheService implements OnDestroy {
  private readonly entries = new Map<string, CachedArt>();
  private readonly capacity = 50;

  constructor(private readonly http: HttpClient) {}

  get(path: string): { cached: boolean; image: Observable<string> } {
    const url = cardArtUrl(path);
    if (!url) {
      throw new Error('A card art path is required.');
    }
    let entry = this.entries.get(path);
    if (entry) {
      return { cached: entry.objectUrl !== null, image: entry.result.asObservable() };
    }

    if (this.entries.size === this.capacity) {
      const oldest = this.entries.keys().next().value;
      if (oldest !== undefined) {
        this.evict(oldest);
      }
    }
    entry = { result: new ReplaySubject<string>(1), objectUrl: null, request: null };
    this.entries.set(path, entry);
    const current = entry;
    current.request = this.http.get(url, { responseType: 'blob' }).subscribe({
      next: blob => {
        current.objectUrl = URL.createObjectURL(blob);
        current.result.next(current.objectUrl);
        current.result.complete();
      },
      error: error => {
        if (this.entries.get(path) === current) {
          this.entries.delete(path);
        }
        console.warn(`Could not load card art for ${path}.`, error);
        current.result.error(error);
      }
    });
    return { cached: false, image: current.result.asObservable() };
  }

  ngOnDestroy(): void {
    for (const path of this.entries.keys()) {
      this.evict(path);
    }
  }

  discard(path: string): void {
    this.evict(path);
  }

  private evict(path: string): void {
    const entry = this.entries.get(path);
    if (!entry) {
      return;
    }
    this.entries.delete(path);
    entry.request?.unsubscribe();
    if (entry.objectUrl) {
      URL.revokeObjectURL(entry.objectUrl);
    } else {
      entry.result.error(new Error('Card art was removed from the preview cache before loading.'));
    }
  }
}
