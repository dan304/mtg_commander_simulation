import { Component, EventEmitter, Input, OnDestroy, Output, ViewChild, ElementRef } from '@angular/core';
import { Subscription, switchMap, tap, timer } from 'rxjs';
import { Card } from '../../../entities/Card';
import { tokenStack } from '../../../entities/TokenStacks';
import { cardArtPreviewPosition } from '../card-art/card-art';
import { CardArtPreviewCacheService } from '../card-art/card-art-preview-cache.service';
import type { PlayCardSubmission } from '../card-play-dialog/card-play-dialog.component';

export type CardAreaKey = 'hand' | 'battlefield' | 'graveyard' | 'exiled' | 'lands' | 'commandZone';

export interface CardDragStartedEvent {
  card: Card;
  playerId: number;
  area: CardAreaKey;
}

export interface PlayRequestedEvent extends CardDragStartedEvent {
  asToken?: boolean;
  tapped?: boolean;
}

export interface CardDropTargetEvent {
  playerId: number;
  area: CardAreaKey;
}

export interface CreateTokenEvent {
  playerId: number;
  copySourceInstanceId: number | null;
  legendary: boolean;
  name: string;
  power: string;
  toughness: string;
  colours: string[];
  keywords: string[];
  types: string[];
  temporary: boolean;
  quantity: number;
}

@Component({
  selector: 'app-card-area',
  templateUrl: './card-area.component.html',
  styleUrls: ['./card-area.component.scss'],
  standalone: false
})
export class CardAreaComponent implements OnDestroy {
  private static nextPlayOptionsId = 0;

  @ViewChild('cardStrip') cardStripRef!: ElementRef<HTMLDivElement>;

  @Input() areaTitle = 'Cards';
  @Input() compact = false;
  @Input() commanderTax = 0;
  @Input() areaKey: CardAreaKey = 'hand';
  @Input() playerId = 0;
  @Input() playerName = '';
  @Input() isHumanPlayer = true;
  @Input() isCurrentPlayer = false;
  @Input() payLifePlayableCards: Card[] = [];
  @Input() cards: Card[] = [];
  @Input() playerHand: Card[] = [];
  @Input() playerDeck: Card[] = [];
  @Input() commandZoneCards: Card[] = [];
  @Input() expanded = false;
  @Input() selectedCard: Card | null = null;
  @Input() battlefieldCards: Card[] = [];
  @Input() bulkArtSide: boolean | null = null;
  @Output() cardSelected = new EventEmitter<Card>();
  @Output() cardStateChanged = new EventEmitter<void>();
  @Output() cardDragStarted = new EventEmitter<CardDragStartedEvent>();
  @Output() cardDragEnded = new EventEmitter<void>();
  @Output() cardDropped = new EventEmitter<CardDropTargetEvent>();
  @Output() cardPlayed = new EventEmitter<CardAreaKey>();
  @Output() playRequested = new EventEmitter<PlayRequestedEvent>();
  @Output() tokenCreateRequested = new EventEmitter<CreateTokenEvent>();

  readonly playOptionsId = `card-area-play-options-${CardAreaComponent.nextPlayOptionsId++}`;
  searchTerm = '';
  isDragOver = false;
  showPlayDialog = false;
  artPreview: {
    card: Card; name: string; path: string; url: string | null; loading: boolean; left: number; top: number;
  } | null = null;
  private previewSubscription: Subscription | null = null;
  playCardName = '';
  playFromDeck = false;
  playAsToken = false;
  playTapped = false;
  playError = '';
  tokenMode: 'copy' | 'custom' = 'custom';
  tokenCopySource: Card | null = null;
  tokenLegendary = false;
  tokenName = '';
  tokenPower = '1';
  tokenToughness = '1';
  tokenColours: string[] = [];
  tokenKeywords: string[] = [];
  tokenTypes: string[] = ['Creature'];
  tokenTemporary = false;
  tokenQuantity = 1;
  showTokenSection = false;
  tokenTypeSearch = '';
  readonly tokenColourOptions = ['White', 'Blue', 'Black', 'Red', 'Green', 'Colourless'];
  readonly tokenKeywordOptions = ['Flying', 'Deathtouch', 'Trample', 'Lifelink', 'Vigilance', 'Haste', 'Indestructible'];
  readonly tokenTypeOptions = ['Creature', 'Soldier', 'Knight', 'Squirrel', 'Spirit', 'Hero', 'Bird', 'Angel'];

  constructor(private readonly artCache: CardArtPreviewCacheService) {}

  ngOnDestroy(): void {
    this.hideArtPreview();
  }

  showArtPreview(card: Card, event: MouseEvent): void {
    this.hideArtPreview();
    const target = event.currentTarget;
    if (!(target instanceof HTMLElement) || !card.imagePath || card.faceDown) {
      return;
    }
    const path = card.imagePath;
    const { cached, image } = this.artCache.get(path);
    this.previewSubscription = timer(cached ? 1000 : 3000).pipe(
      tap(() => {
        if (target.isConnected && !card.faceDown) {
          this.artPreview = { card, name: card.getName(), path, url: null, loading: true,
            ...cardArtPreviewPosition(target) };
        }
      }),
      switchMap(() => image)
    ).subscribe({
      next: url => {
        if (target.isConnected && !card.faceDown) {
          this.artPreview = { card, name: card.getName(), path, url, loading: false,
            ...cardArtPreviewPosition(target) };
        }
      },
      error: () => {
        if (target.isConnected && !card.faceDown) {
          this.artPreview = { card, name: card.getName(), path, url: null, loading: false,
            ...cardArtPreviewPosition(target) };
        }
      }
    });
  }

  hideArtPreview(): void {
    this.previewSubscription?.unsubscribe();
    this.previewSubscription = null;
    this.artPreview = null;
  }

  artPreviewFailed(): void {
    if (this.artPreview) {
      console.warn(`Could not display card art for ${this.artPreview.name}.`);
      this.artCache.discard(this.artPreview.path);
      this.artPreview.url = null;
    }
  }

  get filteredTokenTypes(): string[] {
    const search = this.tokenTypeSearch.trim().toLocaleLowerCase();
    if (!search) {
      return this.tokenTypeOptions;
    }
    return this.tokenTypeOptions.filter(type =>
      type.toLocaleLowerCase().includes(search)
    );
  }

  get playSourceCards(): Card[] {
    return this.playFromDeck ? this.playerDeck : this.playerHand;
  }

  get playCardNames(): string[] {
    return [...new Set(this.playSourceCards.map(card => card.getName()))];
  }

  get canAddSelectedCard(): boolean {
    return this.findSelectedPlayCard() !== null;
  }

  get filteredCards(): Card[] {
    const searchTerm = this.searchTerm.trim().toLocaleLowerCase();
    const matches = this.cards.filter(card =>
      card.getName().toLocaleLowerCase().includes(searchTerm)
    );
    if (this.areaKey !== 'battlefield') {
      return matches;
    }
    const result: Card[] = [];
    const grouped = new Set<Card>();
    for (const card of matches) {
      if (grouped.has(card)) {
        continue;
      }
      const members = card.isToken ? tokenStack(this.cards, card, this.battlefieldCards) : [card];
      members.forEach(member => {
        grouped.add(member);
        member.stackCount = members.length;
      });
      result.push(card);
    }
    return result;
  }

  updateSearch(event: Event): void {
    this.hideArtPreview();
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.searchTerm = target.value;
    }
  }

  canToggleExpanded(): boolean {
    // Hand areas can only be expanded for human players
    if (this.areaKey === 'hand' && !this.isHumanPlayer) {
      return false;
    }
    return true;
  }

  toggleExpanded(): void {
    if (this.canToggleExpanded()) {
      this.hideArtPreview();
      this.expanded = !this.expanded;
    }
  }

  selectCard(card: Card): void {
    this.cardSelected.emit(card);
  }

  isSelected(card: Card): boolean {
    return this.selectedCard === card;
  }

  isAttachedToSelected(card: Card): boolean {
    return this.selectedCard?.attached.includes(card) ?? false;
  }

  isPayLifePlayable(card: Card): boolean {
    return this.areaKey === 'hand'
      && this.isHumanPlayer
      && this.isCurrentPlayer
      && this.payLifePlayableCards.includes(card);
  }

  openPlayDialog(): void {
    if (this.compact) {return;}
    this.playFromDeck = false;
    this.showPlayDialog = true;
  }

  onDialogSubmitted(submission: PlayCardSubmission): void {
    if (submission.token) {
      this.createTokenCards(submission.token);
      this.cardPlayed.emit(this.areaKey);
      this.closePlayDialog();
      return;
    }

    const card = submission.card;
    if (!card) {
      return;
    }
    const fromCommandZone = this.commandZoneCards.includes(card);
    const sourceCards = fromCommandZone ? this.commandZoneCards
      : this.playFromDeck ? this.playerDeck : this.playerHand;
    const cardIndex = sourceCards.indexOf(card);
    if (cardIndex === -1) {
      return;
    }
    // Entering the battlefield from hand or command zone goes through the same paid move as drag and drop.
    if (this.areaKey === 'battlefield' && (fromCommandZone || !this.playFromDeck)) {
      this.playRequested.emit({
        card, playerId: this.playerId, area: fromCommandZone ? 'commandZone' : 'hand',
        asToken: submission.asToken, tapped: submission.tapped
      });
      this.closePlayDialog();
      return;
    }
    sourceCards.splice(cardIndex, 1);
    card.isToken = !!submission.asToken;
    card.tapped = !!submission.tapped;
    if (fromCommandZone) {
      // A token commander would be deleted as soon as it left the battlefield.
      card.isToken = false;
      card.inCommanderZone = false;
    }
    if (this.areaKey === 'battlefield') {
      card.applySummoningSickness();
    }
    this.cards.push(card);
    this.cardPlayed.emit(this.areaKey);
    this.closePlayDialog();
  }

  onDialogSourceChanged(fromDeck: boolean): void {
    this.playFromDeck = fromDeck;
  }

  private createTokenCards(token: {
    copySource: Card | null;
    copySourceInstanceId: number | null;
    legendary: boolean;
    name: string;
    power: string;
    toughness: string;
    colours: string[];
    keywords: string[];
    types: string[];
    temporary: boolean;
    quantity: number;
  }): void {
    const source = token.copySource;

    for (let i = 0; i < token.quantity; i++) {
      let tokenCard: Card;
      if (source) {
        tokenCard = new Card(source.getName(), source.getText(), source.getManaCost(),
          source.getTypes(), source.getPower(), source.getToughness());
        tokenCard.colour = [...source.colour];
        tokenCard.legendary = token.legendary;
      } else {
        tokenCard = new Card(token.name, token.keywords.join(', '), '',
          token.types.length > 0 ? token.types : ['Creature'],
          Number(token.power), Number(token.toughness));
        tokenCard.colour = [...token.colours];
        tokenCard.legendary = token.legendary;
      }
      tokenCard.isToken = true;
      tokenCard.temporaryToken = token.temporary;
      tokenCard.tapped = false;
      if (this.areaKey === 'battlefield') {
        tokenCard.applySummoningSickness();
      }
      this.cards.push(tokenCard);
    }
  }

  toggleTokenSection(): void {
    this.showTokenSection = !this.showTokenSection;
  }

  onPlaySourceChanged(): void {
    this.playCardName = '';
    this.playError = '';
  }

  addSelectedPlayCard(): void {
    const card = this.findSelectedPlayCard();
    if (!card) {
      this.playError = 'Select a card name from the suggestions.';
      return;
    }

    const sourceCards = this.playSourceCards;
    const cardIndex = sourceCards.indexOf(card);
    if (cardIndex === -1) {
      this.playError = 'The selected card is no longer in the source area.';
      return;
    }

    sourceCards.splice(cardIndex, 1);
    card.isToken = this.playAsToken;
    card.tapped = this.playTapped;
    if (this.areaKey === 'battlefield') {
      card.applySummoningSickness();
    }
    this.cards.push(card);
    this.cardPlayed.emit(this.areaKey);
    this.closePlayDialog();
  }

  closePlayDialog(): void {
    this.showPlayDialog = false;
    this.playCardName = '';
    this.playError = '';
  }

  createToken(): void {
    if (this.tokenMode === 'copy' && !this.tokenCopySource) {
      this.playError = 'Select an existing battlefield card to copy.';
      return;
    }
    if (this.tokenMode === 'custom' && !this.tokenName.trim()) {
      this.playError = 'Enter a token name.';
      return;
    }
    if (!Number.isInteger(this.tokenQuantity) || this.tokenQuantity < 1 || this.tokenQuantity > 99) {
      this.playError = 'Quantity must be from 1 to 99.';
      return;
    }
    if (this.tokenMode === 'custom'
        && (!/^[0-9]$/.test(this.tokenPower) || !/^[0-9]$/.test(this.tokenToughness))) {
      this.playError = 'Power and toughness must be one digit.';
      return;
    }

    this.tokenCreateRequested.emit({
      playerId: this.playerId,
      copySourceInstanceId: this.tokenMode === 'copy'
        ? this.tokenCopySource?.gameInstanceId ?? null
        : null,
      legendary: this.tokenLegendary,
      name: this.tokenMode === 'custom' ? this.tokenName.trim() : '',
      power: this.tokenPower,
      toughness: this.tokenToughness,
      colours: this.tokenColours,
      keywords: this.tokenKeywords,
      types: this.tokenTypes,
      temporary: this.tokenTemporary,
      quantity: this.tokenQuantity
    });
    this.showTokenSection = false;
  }

  private findSelectedPlayCard(): Card | null {
    const selectedName = this.playCardName.trim();
    return selectedName
      ? this.playSourceCards.find(card => card.getName() === selectedName) ?? null
      : null;
  }

  startCardDrag(event: DragEvent, card: Card): void {
    if (this.playerId <= 0) {
      event.preventDefault();
      return;
    }

    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', `${this.playerId}:${this.areaKey}`);
    }
    this.cardDragStarted.emit({
      card,
      playerId: this.playerId,
      area: this.areaKey
    });
  }

  endCardDrag(): void {
    this.cardDragEnded.emit();
  }

  allowCardDrop(event: DragEvent): void {
    if (this.playerId <= 0) {
      return;
    }

    event.preventDefault();
    if (event.dataTransfer) {
      event.dataTransfer.dropEffect = 'move';
    }
  }

  enterCardDropArea(event: DragEvent): void {
    if (this.playerId > 0) {
      event.preventDefault();
      this.isDragOver = true;
    }
  }

  leaveCardDropArea(): void {
    this.isDragOver = false;
  }

  dropCard(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver = false;
    if (this.playerId > 0) {
      this.cardDropped.emit({
        playerId: this.playerId,
        area: this.areaKey
      });
    }
  }

  onCardStripWheel(event: WheelEvent): void {
    const cardStrip = this.cardStripRef?.nativeElement;
    if (!cardStrip) {
      return;
    }

    // Check if the card strip has horizontal overflow (scrollbar present)
    const hasHorizontalOverflow = cardStrip.scrollWidth > cardStrip.clientWidth;

    if (!hasHorizontalOverflow) {
      return; // No scrolling needed, let default behavior occur
    }

    // Prevent default vertical scrolling when we're handling horizontal scroll
    event.preventDefault();

    // Scroll right when scrolling down (positive deltaY), left when scrolling up (negative deltaY)
    const scrollAmount = Math.abs(event.deltaY) > 0
      ? event.deltaY * 0.5  // Scale down for smoother scrolling
      : 0;

    cardStrip.scrollLeft += scrollAmount;
  }

}
