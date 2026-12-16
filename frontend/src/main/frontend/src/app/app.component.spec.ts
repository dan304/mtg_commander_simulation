import { Component } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { DialogModule } from 'primeng/dialog';
import { PasswordModule } from 'primeng/password';
import { Subject, throwError } from 'rxjs';
import { AppComponent } from './app.component';
import { GameMenuService } from './game-menu.service';
import { AdminApiService } from '../services/AdminApiService';

@Component({ template: '', standalone: false })
class TestPageComponent {}

describe('AppComponent game menu', () => {
  it('shows game actions only on the game route and toggles bulk card sides', async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent, TestPageComponent],
      imports: [
        HttpClientTestingModule,
        FormsModule,
        NoopAnimationsModule,
        DialogModule,
        PasswordModule,
        RouterTestingModule.withRoutes([
          { path: '', component: TestPageComponent },
          { path: 'cmdgame', component: TestPageComponent }
        ])
      ]
    }).compileComponents();
    const router = TestBed.inject(Router);
    const service = TestBed.inject(GameMenuService);
    const fixture = TestBed.createComponent(AppComponent);
    await router.navigateByUrl('/');
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const gameButton = Array.from(root.querySelectorAll('button')).find(button => button.textContent?.trim() === 'Game')!;
    gameButton.click();
    fixture.detectChanges();
    expect(root.querySelector('[aria-label="Game"]')?.textContent).not.toContain('Show Card Art');
    expect(root.querySelector('[aria-label="Game"]')?.textContent).toContain('Current Game');

    await router.navigateByUrl('/cmdgame?test=1');
    fixture.detectChanges();
    let action = Array.from(root.querySelectorAll('button')).find(button => button.textContent?.includes('Show Card Art'))!;
    action.click();
    fixture.detectChanges();
    expect(service.cardArtSide()).toBeTrue();
    gameButton.click();
    fixture.detectChanges();
    action = Array.from(root.querySelectorAll('button')).find(button => button.textContent?.includes('Show Card UI'))!;
    action.click();
    expect(service.cardArtSide()).toBeFalse();

    const request = spyOn(service.freshGameRequested, 'next');
    const confirmation = spyOn(window, 'confirm').and.returnValue(false);
    gameButton.click();
    fixture.detectChanges();
    const freshButton = Array.from(root.querySelectorAll('button')).find(button => button.textContent?.includes('Start Fresh Game'))!;
    freshButton.click();
    await fixture.whenStable();
    expect(request).not.toHaveBeenCalled();
    confirmation.and.returnValue(true);
    gameButton.click();
    fixture.detectChanges();
    Array.from(root.querySelectorAll('button')).find(button => button.textContent?.includes('Start Fresh Game'))!.click();
    await fixture.whenStable();
    expect(request).toHaveBeenCalledTimes(1);
  });

  it('shows a masked admin password and clearly unavailable player login', async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [HttpClientTestingModule, FormsModule, NoopAnimationsModule, DialogModule, PasswordModule,
        RouterTestingModule]
    }).compileComponents();
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    root.querySelector<HTMLButtonElement>('[aria-label="Login"]')!.click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(root.querySelector<HTMLInputElement>('#admin-password')?.type).toBe('password');
    root.querySelector<HTMLButtonElement>('[aria-label="Show password"]')!.click();
    fixture.detectChanges();
    expect(root.querySelector<HTMLInputElement>('#admin-password')?.type).toBe('text');
    root.querySelector<HTMLButtonElement>('[aria-label="Hide password"]')!.click();
    fixture.detectChanges();
    expect(root.querySelector<HTMLInputElement>('#admin-password')?.type).toBe('password');
    const select = root.querySelector<HTMLSelectElement>('#login-role')!;
    select.value = 'player';
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(root.querySelector<HTMLInputElement>('#player-pin')?.type).toBe('text');
    expect(root.textContent).toContain('Player login is not available yet');
    expect(root.querySelector<HTMLButtonElement>('.login-form button[type=submit]')?.disabled).toBeTrue();
    const login = spyOn(TestBed.inject(AdminApiService), 'login');
    fixture.componentInstance.playerPin = '1234';
    fixture.componentInstance.submitLogin();
    expect(login).not.toHaveBeenCalled();
  });

  it('reports incorrect admin passwords and clears the credential', async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [HttpClientTestingModule, FormsModule, NoopAnimationsModule, DialogModule, PasswordModule,
        RouterTestingModule]
    }).compileComponents();
    const fixture = TestBed.createComponent(AppComponent);
    const component = fixture.componentInstance;
    const login = spyOn(TestBed.inject(AdminApiService), 'login')
      .and.returnValue(throwError(() => new Error('Invalid admin password.')));
    component.openLogin();
    component.adminPassword = 'incorrect';
    component.submitLogin();
    fixture.detectChanges();
    expect(login).toHaveBeenCalledOnceWith('incorrect');
    expect(component.adminPassword).toBe('');
    expect(component.loginError).toBe('Invalid admin password.');
    expect(component.loginBusy).toBeFalse();
  });

  it('prevents duplicate submissions and reports login lockout', async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [HttpClientTestingModule, FormsModule, NoopAnimationsModule, DialogModule, PasswordModule,
        RouterTestingModule]
    }).compileComponents();
    const component = TestBed.createComponent(AppComponent).componentInstance;
    const response = new Subject<unknown>();
    const login = spyOn(TestBed.inject(AdminApiService), 'login').and.returnValue(response);
    component.openLogin();
    component.adminPassword = 'password';
    component.submitLogin();
    component.submitLogin();
    expect(login).toHaveBeenCalledTimes(1);
    expect(component.loginBusy).toBeTrue();
    response.error({ status: 429 });
    expect(component.loginError).toContain('Too many login attempts');
    expect(component.loginBusy).toBeFalse();
    expect(component.adminPassword).toBe('');
  });
});
