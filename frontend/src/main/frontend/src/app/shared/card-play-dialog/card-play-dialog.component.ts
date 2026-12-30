import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Card } from '../../../entities/Card';
import type { CardAreaKey } from '../card-area/card-area.component';

export interface PlayCardSubmission {
  card: Card | null;
  token: CreateTokenSubmission | null;
  asToken?: boolean;
  tapped?: boolean;
}

export interface CreateTokenSubmission {
  playerId: number;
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
}

@Component({
  selector: 'app-card-play-dialog',
  templateUrl: './card-play-dialog.component.html',
  styleUrls: ['./card-play-dialog.component.scss'],
  standalone: false
})
export class CardPlayDialogComponent implements OnInit {
  @Input() areaTitle = 'Cards';
  @Input() areaKey: CardAreaKey = 'hand';
  @Input() playerId = 0;
  @Input() sourceCards: Card[] = [];
  @Input() commandZoneCards: Card[] = [];
  @Input() battlefieldCards: Card[] = [];
  @Input() playOptionsId = '';
  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<PlayCardSubmission>();
  @Output() sourceChanged = new EventEmitter<boolean>();

  playCardName = '';
  playFromDeck = false;
  playAsToken = false;
  playTapped = false;
  playError = '';
  showTokenSection = false;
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
  tokenTypeSearch = '';

  readonly tokenColourOptions = ['White', 'Blue', 'Black', 'Red', 'Green', 'Colourless'];
  readonly tokenKeywordOptions = ['Flying', 'Deathtouch', 'Trample', 'Lifelink', 'Vigilance', 'Haste', 'Indestructible'];
  readonly tokenTypeOptions = ['Creature', 'Soldier', 'Knight', 'Squirrel', 'Spirit', 'Hero', 'Bird', 'Angel'];

  ngOnInit(): void {
    this.reset();
  }

  get filteredTokenTypes(): string[] {
    const search = this.tokenTypeSearch.trim().toLocaleLowerCase();
    return search
      ? this.tokenTypeOptions.filter(type => type.toLocaleLowerCase().includes(search))
      : this.tokenTypeOptions;
  }

  get playCardNames(): string[] {
    return [...new Set([...this.sourceCards, ...this.commandZoneCards].map(card => card.getName()))];
  }

  get canAddSelectedCard(): boolean {
    return this.findSelectedPlayCard() !== null;
  }

  reset(): void {
    this.playCardName = '';
    this.playFromDeck = false;
    this.playAsToken = false;
    this.playTapped = false;
    this.playError = '';
    this.showTokenSection = false;
    this.tokenMode = 'custom';
    this.tokenCopySource = null;
    this.tokenLegendary = false;
    this.tokenName = '';
    this.tokenPower = '1';
    this.tokenToughness = '1';
    this.tokenColours = [];
    this.tokenKeywords = [];
    this.tokenTypes = ['Creature'];
    this.tokenTemporary = false;
    this.tokenQuantity = 1;
    this.tokenTypeSearch = '';
  }

  toggleTokenSection(): void {
    this.showTokenSection = !this.showTokenSection;
  }

  onPlaySourceChanged(): void {
    this.playCardName = '';
    this.playError = '';
    this.sourceChanged.emit(this.playFromDeck);
  }

  submit(): void {
    if (this.showTokenSection) {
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

      this.submitted.emit({
        card: null,
        token: {
          playerId: this.playerId,
          copySource: this.tokenMode === 'copy' ? this.tokenCopySource : null,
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
        }
      });
      return;
    }

    const card = this.findSelectedPlayCard();
    if (!card) {
      this.playError = 'Select a card name from the suggestions.';
      return;
    }
    this.submitted.emit({ card, token: null, asToken: this.playAsToken, tapped: this.playTapped });
  }

  private findSelectedPlayCard(): Card | null {
    const selectedName = this.playCardName.trim();
    return selectedName
      ? [...this.sourceCards, ...this.commandZoneCards].find(card => card.getName() === selectedName) ?? null
      : null;
  }
}
