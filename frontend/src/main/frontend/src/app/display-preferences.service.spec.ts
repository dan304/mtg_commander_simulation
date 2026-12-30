import { DisplayPreferencesService } from './display-preferences.service';

describe('DisplayPreferencesService', () => {
  const cookieName = 'commander_display_preferences';
  const clearCookie = () => document.cookie = `${cookieName}=; Max-Age=0; Path=/; SameSite=Lax`;

  beforeEach(clearCookie);
  afterEach(clearCookie);

  it('persists and restores both choices independently with a long-lived cookie', () => {
    const cookieWrites = spyOnProperty(document, 'cookie', 'set').and.callThrough();
    const preferences = new DisplayPreferencesService(document);
    expect(preferences.read()).toEqual({ darkMode: false, cardArtSide: null, adminControlledSeats: null, autoPayOnCast: true, autoSave: false });
    preferences.setDarkMode(true);
    expect(preferences.read()).toEqual({ darkMode: true, cardArtSide: null, adminControlledSeats: null, autoPayOnCast: true, autoSave: false });
    preferences.setCardArtSide(true);
    expect(cookieWrites.calls.mostRecent().args[0]).toContain(
      `${cookieName}=dark.art; Max-Age=34560000; Path=/; SameSite=Lax`
    );
    const restored = new DisplayPreferencesService(document);
    expect(restored.read()).toEqual({ darkMode: true, cardArtSide: true, adminControlledSeats: null, autoPayOnCast: true, autoSave: false });
    restored.setDarkMode(false);
    expect(new DisplayPreferencesService(document).read()).toEqual({
      darkMode: false, cardArtSide: true, adminControlledSeats: null, autoPayOnCast: true, autoSave: false
    });
    restored.setCardArtSide(false);
    expect(new DisplayPreferencesService(document).read()).toEqual({
      darkMode: false, cardArtSide: false, adminControlledSeats: null, autoPayOnCast: true, autoSave: false
    });
    restored.setAutoPayOnCast(false);
    expect(new DisplayPreferencesService(document).read().autoPayOnCast).toBeFalse();
    restored.setAutoSave(true);
    expect(document.cookie).toContain(`${cookieName}=light.ui.manualpay.autosave`);
    expect(new DisplayPreferencesService(document).read().autoSave).toBeTrue();
  });

  it('keeps confirmed seats alongside display choices and reads old cookies', () => {
    document.cookie = `${cookieName}=dark.art; Max-Age=34560000; Path=/; SameSite=Lax`;
    const preferences = new DisplayPreferencesService(document);
    expect(preferences.read().adminControlledSeats).toBeNull();
    preferences.setAdminControlledSeats([3, 1, 3]);
    expect(document.cookie).toContain(`${cookieName}=dark.art.13`);
    expect(new DisplayPreferencesService(document).read()).toEqual({
      darkMode: true, cardArtSide: true, adminControlledSeats: [1, 3], autoPayOnCast: true, autoSave: false
    });
    preferences.setCardArtSide(false);
    preferences.setDarkMode(false);
    expect(preferences.read()).toEqual({ darkMode: false, cardArtSide: false, adminControlledSeats: [1, 3], autoPayOnCast: true, autoSave: false });
    preferences.setAdminControlledSeats([]);
    expect(preferences.read().adminControlledSeats).toEqual([]);
    expect(document.cookie).toContain(`${cookieName}=light.ui.-`);
    const warn = spyOn(console, 'warn');
    preferences.setAdminControlledSeats([5]);
    expect(warn).toHaveBeenCalledWith('Could not save invalid admin-controlled seats in the preferences cookie.');
    expect(preferences.read().adminControlledSeats).toEqual([]);
  });

  it('ignores malformed cookies and warns when cookies cannot be saved', () => {
    const warn = spyOn(console, 'warn');
    document.cookie = `${cookieName}=invalid; Path=/; SameSite=Lax`;
    const preferences = new DisplayPreferencesService(document);
    expect(preferences.read()).toEqual({ darkMode: false, cardArtSide: null, adminControlledSeats: null, autoPayOnCast: true, autoSave: false });
    expect(warn).toHaveBeenCalledWith('Ignoring invalid display preferences cookie.');
    clearCookie();
    spyOnProperty(document, 'cookie', 'set').and.stub();
    preferences.setDarkMode(true);
    expect(warn).toHaveBeenCalledWith('Could not save display preferences cookie. Check browser cookie settings.');
  });
});
