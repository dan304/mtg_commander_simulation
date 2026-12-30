import { CommonModule } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { Card } from '../../../entities/Card';
import { CardBoxComponent } from './card-box.component';

describe('CardBoxComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CardBoxComponent],
      imports: [CommonModule]
    }).compileComponents();
  });

  it('flips between details and the locally served card image', () => {
    const fixture = TestBed.createComponent(CardBoxComponent);
    const card = new Card('Card name', '', '{1}', ['Creature'], 2, 3);
    card.imagePath = 'Card name #1.jpg';
    fixture.componentInstance.card = card;
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    const button = root.querySelector<HTMLButtonElement>('.flip-button')!;
    expect(button.getAttribute('aria-label')).toBe('Show card art');
    expect(button.getAttribute('aria-pressed')).toBe('false');
    expect(root.querySelector('.card-name')).not.toBeNull();

    button.click();
    fixture.detectChanges();
    const image = root.querySelector<HTMLImageElement>('.card-art')!;
    expect(image.getAttribute('src')).toBe('http://localhost:8082/api/card-art/Card%20name%20%231.jpg');
    expect(image.alt).toBe('Card art for Card name');
    expect(root.querySelector('.card-name')).toBeNull();
    expect(root.querySelector('select')).toBeNull();
    expect(button.getAttribute('aria-label')).toBe('Show card details');
    expect(button.getAttribute('aria-pressed')).toBe('true');

    button.click();
    fixture.detectChanges();
    expect(root.querySelector('.card-art')).toBeNull();
    expect(root.querySelector('.card-name')).not.toBeNull();
    expect(button.getAttribute('aria-pressed')).toBe('false');
  });

  it('uses the bundled placeholder for missing or unavailable art', () => {
    const fixture = TestBed.createComponent(CardBoxComponent);
    const card = new Card('No image', '', '', []);
    fixture.componentInstance.card = card;
    fixture.detectChanges();
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.flip-button');
    button.click();
    fixture.detectChanges();
    let placeholder: HTMLImageElement = fixture.nativeElement.querySelector('img');
    expect(placeholder.getAttribute('src')).toBe('assets/placeholder-missing-card-art.jpg');
    expect(placeholder.alt).toBe('No card art available for No image');
    card.imagePath = 'missing.jpg';
    fixture.detectChanges();
    const image: HTMLImageElement = fixture.nativeElement.querySelector('img');
    image.dispatchEvent(new Event('error'));
    fixture.detectChanges();
    placeholder = fixture.nativeElement.querySelector('img');
    expect(placeholder.getAttribute('src')).toBe('assets/placeholder-missing-card-art.jpg');
    expect(fixture.nativeElement.querySelector('.missing-art').textContent).toContain('Card art could not be loaded');
    placeholder.dispatchEvent(new Event('error'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('img')).toBeNull();
    expect(fixture.nativeElement.querySelector('.missing-art').textContent)
      .toContain('Card art placeholder could not be loaded');
  });

  it('offers a face button only for double-faced cards and switches the active side', () => {
    const fixture = TestBed.createComponent(CardBoxComponent);
    const single = new Card('Single', '', '', []);
    fixture.componentInstance.card = single;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.face-button')).toBeNull();

    const card = new Card('Front', '', '', []);
    card.faces = [
      { name: 'Front', text: '', manaCost: '{W}', typeLine: 'Creature', power: '2', toughness: '2',
        imagePath: 'front.jpg' },
      { name: 'Back', text: '', manaCost: '', typeLine: 'Artifact', power: null, toughness: null,
        imagePath: 'back.jpg' }
    ];
    card.showFace(true);
    fixture.componentRef.setInput('card', card);
    const changed = jasmine.createSpy('changed');
    fixture.componentInstance.cardStateChanged.subscribe(changed);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.face-button').click();
    fixture.detectChanges();

    expect(card.frontFace).toBeFalse();
    expect(card.imagePath).toBe('back.jpg');
    expect(fixture.nativeElement.querySelector('.card-name').value).toBe('Back');
    expect(changed).toHaveBeenCalled();
  });

  it('isolates flip clicks, keyboard events and drags from card selection', () => {
    const fixture = TestBed.createComponent(CardBoxComponent);
    fixture.componentInstance.card = new Card('Card', '', '', []);
    fixture.componentInstance.draggable = true;
    const selected = spyOn(fixture.componentInstance.cardSelected, 'emit');
    const dragged = spyOn(fixture.componentInstance.cardDragStarted, 'emit');
    fixture.detectChanges();
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.flip-button');
    for (const key of ['Enter', ' ']) {
      button.dispatchEvent(new KeyboardEvent('keydown', { key, bubbles: true, cancelable: true }));
    }
    const drag = new DragEvent('dragstart', { bubbles: true, cancelable: true });
    button.dispatchEvent(drag);
    button.click();
    expect(drag.defaultPrevented).toBeTrue();
    expect(selected).not.toHaveBeenCalled();
    expect(dragged).not.toHaveBeenCalled();
  });
});
