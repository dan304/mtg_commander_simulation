import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { Card } from '../../../entities/Card';
import { CardDetailViewerComponent } from './card-detail-viewer.component';

describe('CardDetailViewerComponent token actions', () => {
  let fixture: ComponentFixture<CardDetailViewerComponent>;
  let component: CardDetailViewerComponent;
  const token = () => {
    const card = new Card('Spirit', 'Flying', '', ['Creature'], 1, 1);
    card.isToken = true;
    return card;
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CardDetailViewerComponent],
      imports: [FormsModule]
    }).compileComponents();
    fixture = TestBed.createComponent(CardDetailViewerComponent);
    component = fixture.componentInstance;
  });

  it('shows quantity controls only for stacks and switches the tap action', () => {
    const first = token();
    component.card = first;
    component.selectedBattlefield = [first, token()];
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[aria-label="Number of tokens for actions"]')).not.toBeNull();
    component.openCounterDialog();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[aria-label="Number of tokens for counters"]')).not.toBeNull();
    component.closeDialog();
    component.selectedBattlefield = [first];
    first.tapped = true;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[aria-label="Number of tokens for actions"]')).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Untap');
    component.openCounterDialog();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[aria-label="Number of tokens for counters"]')).toBeNull();
  });

  it('rejects invalid quantities before emitting a counter action', () => {
    const first = token();
    component.card = first;
    component.selectedBattlefield = [first, token()];
    spyOn(component.tokenStackAction, 'emit');
    component.counterStackQuantity = 3;
    component.addCounter();
    expect(component.tokenStackAction.emit).not.toHaveBeenCalled();
    expect(component.counterMessage).toContain('1 to 2');
  });

  it('replaces bounce with remove for tokens and emits the chosen destroy or exile quantity', () => {
    const first = token();
    component.card = first;
    component.selectedBattlefield = [first, token()];
    component.stackQuantity = 2;
    spyOn(component.tokenStackAction, 'emit');
    fixture.detectChanges();
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('.actions-section button')) as HTMLButtonElement[];
    expect(buttons.map(button => button.textContent?.trim())).toEqual(
      ['Destroy', 'Remove', 'Exile', 'Move Control To', 'Create Token', 'Tap']
    );
    buttons[0].click();
    expect(component.tokenStackAction.emit).toHaveBeenCalledWith({ source: first, quantity: 2, action: 'DESTROY' });
    buttons[2].click();
    expect(component.tokenStackAction.emit).toHaveBeenCalledWith({ source: first, quantity: 1, action: 'EXILE' });

    component.card = new Card('Regular card', '', '', []);
    fixture.detectChanges();
    const text = fixture.nativeElement.querySelector('.actions-section').textContent;
    expect(text).toContain('Bounce to Hand');
    expect(text).not.toContain('Remove');
  });
});
