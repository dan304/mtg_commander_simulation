import { CommonModule } from '@angular/common';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { GameHeaderFooterComponent } from './game-header-footer.component';

describe('GameHeaderFooterComponent', () => {
  let fixture: ComponentFixture<GameHeaderFooterComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GameHeaderFooterComponent],
      imports: [CommonModule, FormsModule]
    }).compileComponents();
    fixture = TestBed.createComponent(GameHeaderFooterComponent);
    fixture.componentInstance.saveSlots = [
      { id: 8, slotKey: 'template-x', sessionTitle: null, defaultTemplate: true },
      { id: 9, slotKey: 'first', sessionTitle: 'Tournament', defaultTemplate: false },
      { id: 10, slotKey: 'second', sessionTitle: '  ', defaultTemplate: false }
    ];
    fixture.componentInstance.saveSlot = 'template-x';
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('displays titles and fallback labels while emitting the selected slot key and load event', () => {
    const component = fixture.componentInstance;
    const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
    expect(Array.from(select.options).map(option => option.textContent?.trim()))
      .toEqual(['Default', 'Tournament', 'Save-10']);
    const selected = spyOn(component.saveSlotChange, 'emit');
    const load = spyOn(component.loadGame, 'emit');
    select.value = 'second';
    select.dispatchEvent(new Event('change'));
    expect(selected).toHaveBeenCalledOnceWith('second');
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.footer-controls button');
    buttons[1].click();
    expect(load).toHaveBeenCalledTimes(1);
    expect(buttons[0].disabled).toBeTrue();
  });
});
