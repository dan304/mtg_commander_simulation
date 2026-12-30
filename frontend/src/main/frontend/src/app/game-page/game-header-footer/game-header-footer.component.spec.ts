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
      { id: 8, slotKey: 'template-x', sessionTitle: null, defaultTemplate: true, activeGame: false },
      { id: 9, slotKey: 'first', sessionTitle: 'Tournament', defaultTemplate: false, activeGame: true },
      { id: 10, slotKey: 'second', sessionTitle: '  ', defaultTemplate: false, activeGame: false }
    ];
    fixture.componentInstance.saveSlot = 'template-x';
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('displays titles and fallback labels while emitting the selected slot key and load event', () => {
    const component = fixture.componentInstance;
    const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
    expect(Array.from(select.options).map(option => option.textContent?.trim()))
      .toEqual(['Default', 'Tournament (Active)', 'Save-10', 'New Save']);
    const selected = spyOn(component.saveSlotChange, 'emit');
    const load = spyOn(component.loadGame, 'emit');
    select.value = 'second';
    select.dispatchEvent(new Event('change'));
    expect(selected).toHaveBeenCalledOnceWith('second');
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.footer-controls button');
    buttons[1].click();
    fixture.detectChanges();
    expect(load).not.toHaveBeenCalled();
    expect(fixture.nativeElement.querySelector('.dialog p').textContent)
      .toContain('Are you sure you want to load Save Default?');
    fixture.nativeElement.querySelector('.dialog-buttons button').click();
    expect(load).toHaveBeenCalledTimes(1);
    expect(buttons[0].disabled).toBeTrue();
  });

  it('filters the save slots without dropping the selected one', async () => {
    const component = fixture.componentInstance;
    const filter: HTMLInputElement = fixture.nativeElement.querySelector('.save-slot-filter');
    filter.value = 'TOURN';
    filter.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    await fixture.whenStable();
    const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');

    expect(component.filteredSlots.map(slot => slot.slotKey)).toEqual(['template-x', 'first']);
    expect(Array.from(select.options).map(option => option.textContent?.trim()))
      .toEqual(['Default', 'Tournament (Active)', 'New Save']);
  });

  it('asks for a name before saving as a new slot', () => {
    const component = fixture.componentInstance;
    const created = spyOn(component.saveNewGame, 'emit');
    component.saveSlot = component.newSaveSlot;
    component.canSave = true;
    component.onSave();
    component.newSaveTitle = ' My Save ';
    component.confirmNewSave();
    expect(created).toHaveBeenCalledOnceWith({
      title: 'My Save',
      rules: {
        gameMode: 'COMMANDER',
        playerCount: 4,
        startingLife: 40,
        manaRule: 'MTG',
        peaceTimeTurns: 0
      }
    });
  });
});
