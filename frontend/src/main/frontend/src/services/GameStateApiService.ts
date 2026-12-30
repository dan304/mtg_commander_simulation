import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Card, CardFace } from '../entities/Card';
import { CardType } from '../entities/CardType';
import { Counter } from '../entities/Counter';
import { CounterType } from '../entities/CounterType';
import { Phase } from '../entities/Phase';
import { Player } from '../entities/Player';
import { API_BASE_URL } from '../environments/api';

interface CardTypeDto {
  name: string;
  category?: string | null;
}

interface CounterDto {
  type: string;
  amount: number;
  name: string;
}

interface CardDto {
  gameInstanceId: number | null;
  id: number | null;
  sfyllId: string | null;
  scryfallId: string | null;
  name: string;
  text: string;
  manaAsString: string | null;
  manaCost: string | null;
  typeLine: string | null;
  type: CardTypeDto[];
  colour: string[];
  power: string | null;
  toughness: string | null;
  tapped: boolean;
  summoningSick: boolean;
  isToken: boolean;
  legendary: boolean;
  temporaryToken: boolean;
  isCommander: boolean;
  commanderManaTax: number;
  planeswalkerLoyalty: number;
  powerIncreaseFromText: number;
  toughnessIncreaseFromText: number;
  inExile: boolean;
  inGraveyard: boolean;
  faceDown: boolean;
  foretold: boolean;
  canBePlayedFromExile: boolean;
  canBePlayedFromGraveyard: boolean;
  inExilePlayable: boolean;
  counters: CounterDto[];
  attached: CardDto[];
  imagePath?: string | null;
  frontFace?: boolean | null;
  faces?: CardFace[] | null;
}

interface PlayerDto {
  playerId: number;
  name: string;
  lifePoints: number;
  poisonCounters: number;
  humanPlayer: boolean;
  commanderDamageByPlayerId: Record<number, number>;
  floatingMana?: Record<string, number>;
  floatingManaExpires?: boolean;
  commander: CardDto | null;
  deck: CardDto[];
  hand: CardDto[];
  graveyard: CardDto[];
  battlefield: CardDto[];
  exiled: CardDto[];
  lands: CardDto[];
  commandZone: CardDto[];
}

export interface GameStateDto {
  interactionKey?: string | null;
  slotKey: string;
  turnNumber: number;
  currentPhase: string;
  currentPlayerId: number | null;
  version: number;
  players: PlayerDto[];
  rules?: GameRulesDto;
}

export interface GameRulesDto {
  gameMode: 'COMMANDER' | 'BRAWL' | 'CUSTOM';
  playerCount: number;
  startingLife: number;
  manaRule: 'MTG' | 'HEARTSTONE';
  peaceTimeTurns: number;
}

export const DEFAULT_GAME_RULES: GameRulesDto = {
  gameMode: 'COMMANDER',
  playerCount: 4,
  startingLife: 40,
  manaRule: 'MTG',
  peaceTimeTurns: 0
};

export interface LoadedGameState {
  interactionKey?: string | null;
  slotKey: string;
  turnNumber: number;
  currentPhase: Phase;
  currentPlayer: number;
  version: number;
  players: Player[];
  rules: GameRulesDto;
}

export interface CommanderReturn {
  id: number; slotKey: string; seat: number; commanderId: number; name: string;
  destinationZone: string; commanderTax: number; version: number; state: string;
}

export interface PlayableCardHints {
  handIndexes: number[]; commanderPlayable: boolean; commanderInstanceId: number | null; commanderSourceZone: string | null;
}

@Injectable({ providedIn: 'root' })
export class GameStateApiService {
  private readonly apiUrl = `${API_BASE_URL}/game`;
  private readonly aiApiUrl = `${API_BASE_URL}/ai/v1`;

  constructor(private readonly http: HttpClient) {}

  load(slot: string): Observable<GameStateDto> {
    return this.http.get<GameStateDto>(`${this.apiUrl}/${encodeURIComponent(slot)}`, { withCredentials: true });
  }

  save(slot: string, state: LoadedGameState): Observable<GameStateDto> {
    return this.http.put<GameStateDto>(`${this.apiUrl}/${encodeURIComponent(slot)}`,
      this.toStateDto(slot, state), this.commanderMutationOptions());
  }

  saveLatest(state: LoadedGameState): Observable<GameStateDto> {
    return this.http.put<GameStateDto>(`${this.apiUrl}/latest`,
      this.toStateDto(state.slotKey, state), { withCredentials: true });
  }

  getPlayableCardIndices(state: LoadedGameState): Observable<number[]> {
    return this.http.post<number[]>(`${this.apiUrl}/playable-card-indices`,
      this.toPlayablePreviewDto(state), this.commanderMutationOptions());
  }

  getPlayableCardHints(state: LoadedGameState): Observable<PlayableCardHints> {
    return this.http.post<PlayableCardHints>(`${this.apiUrl}/playable-card-hints`,
      this.toPlayablePreviewDto(state), this.commanderMutationOptions());
  }

  activeState(interactionKey: string): Observable<GameStateDto> {
    return this.http.get<GameStateDto>(`${this.apiUrl}/active-state`,
      { withCredentials: true, params: { interactionKey } });
  }

  pendingCommanderReturns(slotKey: string, seat: number): Observable<CommanderReturn[]> {
    return this.http.get<CommanderReturn[]>(`${API_BASE_URL}/player/commander-returns`,
      { withCredentials: true, params: { slotKey, seat } });
  }

  chooseCommanderReturn(action: CommanderReturn, returnToCommandZone: boolean, interactionKey: string | null): Observable<unknown> {
    return this.http.post(`${API_BASE_URL}/player/commander-returns/${action.id}/choose`,
      { version: action.version, returnToCommandZone, interactionKey },
      { ...this.commanderMutationOptions(), params: { slotKey: action.slotKey, seat: action.seat } });
  }

  castCard(state: LoadedGameState, seat: number, cardInstanceId: number,
    sourceZone: 'HAND' | 'COMMAND_ZONE', tapped = false): Observable<{ status: string }> {
    return this.http.post<{ status: string }>(`${API_BASE_URL}/player/commander-casts`,
      { slotKey: state.slotKey, gameVersion: state.version, interactionKey: state.interactionKey, seat, cardInstanceId,
        sourceZone, tapped },
      this.commanderMutationOptions());
  }

  removeCommander(state: LoadedGameState, actingSeat: number, commanderId: number,
    cause: 'REMOVE' | 'DESTROY' | 'SACRIFICE' | 'EXILE'): Observable<CommanderReturn> {
    return this.http.post<CommanderReturn>(`${API_BASE_URL}/player/commander-removals`,
      { slotKey: state.slotKey, gameVersion: state.version, interactionKey: state.interactionKey, actingSeat, commanderId, cause },
      this.commanderMutationOptions());
  }

  private commanderMutationOptions(): { withCredentials: boolean; headers: Record<string, string> } {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return { withCredentials: true, headers: { 'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : '' } };
  }

  createSave(title: string, state: LoadedGameState): Observable<GameStateDto> {
    return this.http.post<GameStateDto>(`${this.apiUrl}/saves`,
      { title, state: this.toStateDto(state.slotKey, state) }, { withCredentials: true });
  }

  getPlannedPlay(): Observable<unknown> {
    return this.http.get(`${this.aiApiUrl}/game/planned-play`, { withCredentials: true });
  }

  updatePlannedPlay(play: unknown): Observable<unknown> {
    return this.http.put(`${this.aiApiUrl}/game/planned-play`, play, { withCredentials: true });
  }

  createTokens(slot: string, request: unknown): Observable<GameStateDto> {
    return this.http.post<GameStateDto>(`${this.apiUrl}/${encodeURIComponent(slot)}/tokens`,
      request, { withCredentials: true });
  }

  actOnStack(slot: string, request: unknown): Observable<unknown> {
    return this.http.post(`${this.apiUrl}/${encodeURIComponent(slot)}/battlefield/stacks/action`,
      request, { withCredentials: true });
  }

  toStateDto(slot: string, state: LoadedGameState): GameStateDto {
    return {
      slotKey: slot,
      interactionKey: state.interactionKey,
      turnNumber: state.turnNumber,
      currentPhase: state.currentPhase,
      currentPlayerId: state.currentPlayer,
      version: state.version,
      rules: state.rules ?? DEFAULT_GAME_RULES,
      players: state.players.map(player => ({
        playerId: player.playerId,
        name: player.name,
        lifePoints: player.lifePoints,
        poisonCounters: player.poisonCounters,
        humanPlayer: player.humanPlayer,
        commanderDamageByPlayerId: player.commanderDamageByPlayerId,
        floatingMana: { ...player.floatingMana },
        floatingManaExpires: player.floatingManaExpires,
        commander: player.commander ? this.toCardDto(player.commander) : null,
        deck: player.deck.map(card => this.toCardDto(card)),
        hand: player.hand.map(card => this.toCardDto(card)),
        graveyard: player.graveyard.map(card => this.toCardDto(card)),
        battlefield: player.battlefield.map(card => this.toCardDto(card)),
        exiled: player.exiled.map(card => this.toCardDto(card)),
        lands: player.lands.map(card => this.toCardDto(card)),
        commandZone: player.commandZone.map(card => this.toCardDto(card))
      }))
    };
  }

  private toPlayablePreviewDto(state: LoadedGameState): GameStateDto {
    const player = state.players.find(candidate => candidate.playerId === state.currentPlayer);
    return {
      slotKey: state.slotKey,
      turnNumber: state.turnNumber,
      currentPhase: state.currentPhase,
      currentPlayerId: state.currentPlayer,
      version: state.version,
      rules: state.rules ?? DEFAULT_GAME_RULES,
      players: player ? [{
        playerId: player.playerId,
        name: player.name,
        lifePoints: player.lifePoints,
        poisonCounters: player.poisonCounters,
        humanPlayer: player.humanPlayer,
        commanderDamageByPlayerId: {},
        commander: player.commander ? this.toCardDto(player.commander) : null,
        deck: [],
        hand: player.hand.map(card => this.toCardDto(card)),
        graveyard: [],
        battlefield: player.battlefield.map(card => this.toCardDto(card)),
        exiled: [],
        lands: player.lands.map(card => this.toCardDto(card)),
        commandZone: player.commandZone.map(card => this.toCardDto(card))
      }] : []
    };
  }

  hydrate(dto: GameStateDto): LoadedGameState {
    const cardsByInstanceId = new Map<number, Card>();
    const cardsByDto = new Map<CardDto, Card>();
    const seenDtos: CardDto[] = [];

    const hydrateCard = (cardDto: CardDto): Card => {
      const byInstanceId = cardDto.gameInstanceId === null
        ? undefined
        : cardsByInstanceId.get(cardDto.gameInstanceId);
      if (byInstanceId) {
        cardsByDto.set(cardDto, byInstanceId);
        return byInstanceId;
      }

      const types = (cardDto.type ?? []).map(type => CardType.from(type.name));
      const manaCost = cardDto.manaAsString ?? cardDto.manaCost ?? '';
      const card = new Card(
        cardDto.name,
        cardDto.text ?? '',
        manaCost,
        types,
        this.toNumber(cardDto.power),
        this.toNumber(cardDto.toughness)
      );
      card.id = cardDto.id;
      card.gameInstanceId = cardDto.gameInstanceId;
      card.sfyllId = cardDto.scryfallId ?? cardDto.sfyllId;
      card.imagePath = cardDto.imagePath ?? null;
      card.frontFace = cardDto.frontFace ?? null;
      card.faces = cardDto.faces ?? null;
      card.colour = [...(cardDto.colour ?? [])];
      card.tapped = cardDto.tapped;
      card.summoningSick = cardDto.summoningSick ?? false;
      card.isToken = cardDto.isToken;
      card.legendary = cardDto.legendary ?? false;
      card.temporaryToken = cardDto.temporaryToken ?? false;
      card.isCommander = cardDto.isCommander;
      card.commanderManaTax = cardDto.commanderManaTax;
      card.planeswalkerLoyalty = cardDto.planeswalkerLoyalty;
      card.powerIncreaseFromText = cardDto.powerIncreaseFromText;
      card.toughnessIncreaseFromText = cardDto.toughnessIncreaseFromText;
      card.inExile = cardDto.inExile;
      card.inGraveyard = cardDto.inGraveyard;
      card.faceDown = cardDto.faceDown;
      card.foretold = cardDto.foretold;
      card.canBePlayedFromExile = cardDto.canBePlayedFromExile;
      card.canBePlayedFromGraveyard = cardDto.canBePlayedFromGraveyard;
      card.inExilePlayable = cardDto.inExilePlayable;
      card.counters = (cardDto.counters ?? []).map(counter => new Counter(
        this.counterType(counter.type),
        counter.amount,
        counter.name
      ));

      if (card.gameInstanceId !== null) {
        cardsByInstanceId.set(card.gameInstanceId, card);
      }
      cardsByDto.set(cardDto, card);
      seenDtos.push(cardDto);
      return card;
    };

    const players = dto.players.map(playerDto => {
      const player = new Player(playerDto.name, playerDto.playerId);
      player.lifePoints = playerDto.lifePoints;
      player.poisonCounters = playerDto.poisonCounters;
      player.humanPlayer = playerDto.humanPlayer;
      player.commanderDamageByPlayerId = { ...(playerDto.commanderDamageByPlayerId ?? {}) };
      player.floatingMana = { ...(playerDto.floatingMana ?? {}) };
      player.floatingManaExpires = playerDto.floatingManaExpires ?? true;
      player.deck = (playerDto.deck ?? []).map(hydrateCard);
      player.hand = (playerDto.hand ?? []).map(hydrateCard);
      player.graveyard = (playerDto.graveyard ?? []).map(hydrateCard);
      player.battlefield = (playerDto.battlefield ?? []).map(hydrateCard);
      player.exiled = (playerDto.exiled ?? []).map(hydrateCard);
      player.lands = (playerDto.lands ?? []).map(hydrateCard);
      player.commandZone = (playerDto.commandZone ?? []).map(hydrateCard);
      player.commander = playerDto.commander ? hydrateCard(playerDto.commander) : null;
      if (player.commander) {
        player.commander.inCommanderZone = player.commandZone.includes(player.commander);
      }
      return player;
    });

    for (const cardDto of seenDtos) {
      const card = cardsByDto.get(cardDto);
      if (card) {
        card.setAttachedEquipmentOrAuras(
          (cardDto.attached ?? []).map(attached => hydrateCard(attached))
        );
      }
    }

    return {
      slotKey: dto.slotKey,
      interactionKey: dto.interactionKey,
      turnNumber: dto.turnNumber,
      currentPhase: this.phase(dto.currentPhase),
      currentPlayer: dto.currentPlayerId ?? 1,
      version: dto.version,
      players,
      rules: dto.rules ?? DEFAULT_GAME_RULES
    };
  }

  private toCardDto(card: Card, includeAttachments = true): CardDto {
    return {
      gameInstanceId: card.gameInstanceId,
      id: card.id,
      sfyllId: card.sfyllId,
      scryfallId: card.sfyllId,
      imagePath: card.imagePath,
      frontFace: card.frontFace,
      name: card.getName(),
      text: card.getText(),
      manaAsString: card.manaAsString,
      manaCost: card.getManaCost(),
      typeLine: null,
      type: card.getType().map(type => ({ name: type.name })),
      colour: card.colour,
      power: String(card.getPower()),
      toughness: String(card.getToughness()),
      tapped: card.tapped,
      summoningSick: card.summoningSick,
      isToken: card.isToken,
      legendary: card.legendary,
      temporaryToken: card.temporaryToken,
      isCommander: card.isCommander,
      commanderManaTax: card.commanderManaTax,
      planeswalkerLoyalty: card.planeswalkerLoyalty,
      powerIncreaseFromText: card.powerIncreaseFromText,
      toughnessIncreaseFromText: card.toughnessIncreaseFromText,
      inExile: card.inExile,
      inGraveyard: card.inGraveyard,
      faceDown: card.faceDown,
      foretold: card.foretold,
      canBePlayedFromExile: card.canBePlayedFromExile,
      canBePlayedFromGraveyard: card.canBePlayedFromGraveyard,
      inExilePlayable: card.inExilePlayable,
      counters: card.counters.map(counter => ({
        type: counter.getType(),
        amount: counter.getAmount(),
        name: counter.getName()
      })),
      attached: includeAttachments
        ? card.getAttachedEquipmentOrAuras().map(attached => this.toCardDto(attached, false))
        : []
    };
  }

  private counterType(value: string): CounterType {
    return Object.values(CounterType).find(type => type === value) ?? CounterType.OTHER;
  }

  private phase(value: string): Phase {
    return Object.values(Phase).find(phase => phase === value) ?? Phase.UPKEEP;
  }

  private toNumber(value: string | null): number {
    if (value === null || value.trim() === '') {
      return 0;
    }
    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : 0;
  }
}
