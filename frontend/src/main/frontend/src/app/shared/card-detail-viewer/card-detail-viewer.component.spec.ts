import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { Card } from '../../../entities/Card';
import { Player } from '../../../entities/Player';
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

  it('expands selected art between mana and text, follows selection and collapses when cleared', () => {
    const first = new Card('First', 'Card text', '{1}', []);
    first.imagePath = 'First #1.jpg';
    fixture.componentRef.setInput('card', first);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const toggle = root.querySelector<HTMLButtonElement>('.art-toggle')!;
    expect(toggle.getAttribute('aria-expanded')).toBe('false');
    expect(root.querySelector('.detail-card-art')).toBeNull();

    toggle.click();
    fixture.detectChanges();
    expect(toggle.getAttribute('aria-expanded')).toBe('true');
    expect(toggle.querySelector('.pi-caret-down')).not.toBeNull();
    const art = root.querySelector<HTMLElement>('.detail-card-art')!;
    expect(art.previousElementSibling?.classList.contains('card-cost-line')).toBeTrue();
    expect(art.nextElementSibling?.classList.contains('card-text')).toBeTrue();
    expect(art.querySelector('img')?.getAttribute('src'))
      .toBe('http://localhost:8082/api/card-art/First%20%231.jpg');

    toggle.click();
    fixture.detectChanges();
    expect(toggle.getAttribute('aria-expanded')).toBe('false');
    expect(toggle.querySelector('.pi-caret-right')).not.toBeNull();
    expect(root.querySelector('.detail-card-art')).toBeNull();
    toggle.click();
    fixture.detectChanges();

    const second = new Card('Second', '', '', []);
    second.imagePath = 'Second.jpg';
    fixture.componentRef.setInput('card', second);
    fixture.detectChanges();
    expect(root.querySelector('.detail-card-art img')?.getAttribute('alt')).toBe('Card art for Second');
    fixture.componentRef.setInput('card', null);
    fixture.detectChanges();
    expect(root.querySelector('.detail-card-art')).toBeNull();
    fixture.componentRef.setInput('card', first);
    fixture.detectChanges();
    expect(root.querySelector('.art-toggle')?.getAttribute('aria-expanded')).toBe('false');
  });

  it('shows a placeholder and reports unavailable art and placeholder failures', () => {
    const card = new Card('Missing', '', '', []);
    card.imagePath = 'missing.jpg';
    fixture.componentRef.setInput('card', card);
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    root.querySelector<HTMLButtonElement>('.art-toggle')!.click();
    fixture.detectChanges();
    root.querySelector<HTMLImageElement>('.detail-card-art img')!.dispatchEvent(new Event('error'));
    fixture.detectChanges();
    const placeholder = root.querySelector<HTMLImageElement>('.detail-card-art img')!;
    expect(placeholder.getAttribute('src')).toBe('assets/placeholder-missing-card-art.jpg');
    expect(root.querySelector('[role="status"]')?.textContent).toContain('Card art could not be loaded');
    placeholder.dispatchEvent(new Event('error'));
    fixture.detectChanges();
    expect(root.querySelector('.detail-card-art img')).toBeNull();
    expect(root.querySelector('[role="status"]')?.textContent).toContain('placeholder could not be loaded');

    fixture.componentRef.setInput('card', new Card('No image', '', '', []));
    fixture.detectChanges();
    expect(root.querySelector('.detail-card-art img')?.getAttribute('alt')).toBe('No card art available for No image');
    expect(root.querySelector('[role="status"]')).toBeNull();
  });

  it('renders art at its natural size with horizontal scrolling', async () => {
    fixture.componentRef.setInput('card', new Card('Card', '', '', []));
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    root.style.width = '200px';
    root.querySelector<HTMLButtonElement>('.art-toggle')!.click();
    fixture.detectChanges();
    const container = root.querySelector<HTMLElement>('.detail-card-art')!;
    const image = container.querySelector('img')!;
    const loaded = new Promise<void>((resolve, reject) => {
      image.onload = () => resolve();
      image.onerror = () => reject(new Error('Could not load test image'));
    });
    image.src = 'data:image/svg+xml,' + encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="420" height="90"></svg>');
    await loaded;
    expect(image.naturalWidth).toBe(420);
    expect(image.getBoundingClientRect().width).toBe(420);
    expect(container.scrollWidth).toBeGreaterThan(container.clientWidth);
    expect(getComputedStyle(container).overflowX).toBe('auto');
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

  it('offers the optional counter choice inside the dialog and resets it when reopened', () => {
    component.card = token();
    component.allowOptionalCounters = true;
    component.openCounterDialog();
    fixture.detectChanges();
    const dialog = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(dialog.textContent).toContain('May add counters');
    component.counterMayAdd = true;
    spyOn(component.tokenStackAction, 'emit');
    component.addCounter();
    expect(component.tokenStackAction.emit).toHaveBeenCalledWith(jasmine.objectContaining({ mayAdd: true }));
    component.closeDialog();
    component.openCounterDialog();
    expect(component.counterMayAdd).toBeFalse();
  });

  it('sends an optional removal to the chosen recipient without changing counters locally', () => {
    component.card = token();
    component.allowOptionalCounters = true;
    component.openCounterDialog();
    component.counterRecipientSeat = 2;
    component.counterMayRemove = true;
    const additional = token();
    component.additionalCounterTargets = [additional];
    spyOn(component.tokenStackAction, 'emit');
    component.removeCounter();
    expect(component.tokenStackAction.emit).toHaveBeenCalledWith(jasmine.objectContaining({
      action: 'REMOVE_COUNTER', mayAdd: true, recipientSeat: 2, additionalTargets: [additional]
    }));
    expect(component.card.counters).toEqual([]);
  });

  it('selects addition targets from the combined battlefield and land area', () => {
    const first = new Player('First', 1);
    const second = new Player('Second', 2);
    const source = new Card('Knight', '', '', ['Creature', 'Knight']);
    const land = new Card('Tower', '', '', ['Land']);
    const other = new Card('Angel', '', '', ['Creature', 'Angel']);
    source.gameInstanceId = 11;
    land.gameInstanceId = 22;
    other.gameInstanceId = 33;
    first.battlefield = [source];
    second.lands = [land];
    second.battlefield = [other];
    component.card = source;
    component.counterPlayers = [first, second];
    component.openCounterDialog();
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const area = root.querySelector('[aria-label="Counter target cards"]')!;
    expect(area.textContent).toContain('Knight');
    expect(area.textContent).toContain('Tower');
    expect(area.textContent).toContain('Angel');
    const checkbox = area.querySelector<HTMLInputElement>('[aria-label="Second: Tower (#22)"]')!;
    checkbox.click();
    fixture.detectChanges();
    spyOn(component.tokenStackAction, 'emit');
    component.addCounter();
    expect(component.tokenStackAction.emit).toHaveBeenCalledWith(jasmine.objectContaining({
      action: 'ADD_COUNTER', additionalTargets: [land]
    }));
    component.counterTargetFilter = 'Angel';
    fixture.detectChanges();
    expect(area.textContent).toContain('Angel');
    expect(area.textContent).not.toContain('Tower');
    expect(component.additionalCounterTargets).toEqual([land]);
    component.selectMatchingCounterTargets();
    expect(component.additionalCounterTargets).toEqual([land, other]);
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
