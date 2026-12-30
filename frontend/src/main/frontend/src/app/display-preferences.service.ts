import { DOCUMENT } from '@angular/common';
import { Inject, Injectable } from '@angular/core';

interface DisplayPreferences {
  darkMode: boolean;
  cardArtSide: boolean | null;
  adminControlledSeats: number[] | null;
  autoPayOnCast: boolean;
  autoSave: boolean;
}

@Injectable({ providedIn: 'root' })
export class DisplayPreferencesService {
  private readonly cookieName = 'commander_display_preferences';
  private readonly maxAgeSeconds = 400 * 24 * 60 * 60;

  constructor(@Inject(DOCUMENT) private readonly document: Document) {
    const saved = this.readCookie();
    if (saved) {
      this.writeCookie(saved);
    }
  }

  read(): DisplayPreferences {
    return this.readCookie()
      ?? { darkMode: false, cardArtSide: null, adminControlledSeats: null, autoPayOnCast: true, autoSave: false };
  }

  setAutoSave(autoSave: boolean): void {
    this.writeCookie({ ...this.read(), autoSave });
  }

  setDarkMode(darkMode: boolean): void {
    this.writeCookie({ ...this.read(), darkMode });
  }

  setCardArtSide(cardArtSide: boolean): void {
    this.writeCookie({ ...this.read(), cardArtSide });
  }

  setAutoPayOnCast(autoPayOnCast: boolean): void {
    this.writeCookie({ ...this.read(), autoPayOnCast });
  }

  setAdminControlledSeats(seats: number[]): void {
    if (seats.some(seat => !Number.isInteger(seat) || seat < 1 || seat > 4)) {
      console.warn('Could not save invalid admin-controlled seats in the preferences cookie.');
      return;
    }
    this.writeCookie({ ...this.read(), adminControlledSeats: [...new Set(seats)].sort((a, b) => a - b) });
  }

  private readCookie(): DisplayPreferences | null {
    const prefix = `${this.cookieName}=`;
    const cookie = this.document.cookie.split(';').map(part => part.trim())
      .find(part => part.startsWith(prefix));
    if (!cookie) {
      return null;
    }
    const match = /^(light|dark)\.(unset|ui|art)(?:\.(-|[1-4]{1,4}))?(\.manualpay)?(\.autosave)?$/
      .exec(cookie.slice(prefix.length));
    if (!match || (match[3] && match[3] !== '-' && new Set(match[3]).size !== match[3].length)) {
      console.warn('Ignoring invalid display preferences cookie.');
      return null;
    }
    return {
      darkMode: match[1] === 'dark',
      cardArtSide: match[2] === 'unset' ? null : match[2] === 'art',
      adminControlledSeats: match[3] === undefined ? null : match[3] === '-' ? [] : [...match[3]].map(Number),
      autoPayOnCast: match[4] === undefined,
      autoSave: match[5] !== undefined
    };
  }

  private writeCookie(preferences: DisplayPreferences): void {
    const theme = preferences.darkMode ? 'dark' : 'light';
    const cardSide = preferences.cardArtSide === null ? 'unset' : preferences.cardArtSide ? 'art' : 'ui';
    const seats = preferences.adminControlledSeats;
    const value = `${theme}.${cardSide}${seats === null ? '' : `.${seats.length ? seats.join('') : '-'}`}`
      + (preferences.autoPayOnCast ? '' : '.manualpay') + (preferences.autoSave ? '.autosave' : '');
    const secure = this.document.location?.protocol === 'https:' ? '; Secure' : '';
    this.document.cookie = `${this.cookieName}=${value}; Max-Age=${this.maxAgeSeconds}; Path=/; SameSite=Lax${secure}`;
    if (!this.document.cookie.split(';').some(part => part.trim() === `${this.cookieName}=${value}`)) {
      console.warn('Could not save display preferences cookie. Check browser cookie settings.');
    }
  }
}
