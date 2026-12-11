import { Component } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { AppComponent } from './app.component';
import { GameMenuService } from './game-menu.service';

@Component({ template: '', standalone: false })
class TestPageComponent {}

describe('AppComponent game menu', () => {
  it('shows game actions only on the game route and toggles bulk card sides', async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent, TestPageComponent],
      imports: [
        HttpClientTestingModule,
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
});
