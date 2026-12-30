import { Component, HostListener, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { EMPTY, Observable, Subject, Subscription, catchError, finalize, forkJoin, map, merge, of, switchMap, tap, throwError, timer } from 'rxjs';
import { ActiveSessionService, ActiveSessionState } from '../../services/ActiveSessionService';
import { SharedService } from '../shared.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Card } from '../../entities/Card';
import { CardType } from '../../entities/CardType';
import { tokenStack } from '../../entities/TokenStacks';
import { Player } from '../../entities/Player';
import { Counter } from '../../entities/Counter';
import { CounterType } from '../../entities/CounterType';
import { Phase } from '../../entities/Phase';
import { shuffleDeck } from '../../services/DeckShuffler';
import { CommanderReturn, DEFAULT_GAME_RULES, GameRulesDto, GameStateApiService, GameStateDto, LoadedGameState } from '../../services/GameStateApiService';
import { GameSession, NEW_SAVE_SLOT } from '../../entities/GameSession';
import type {
  CardAreaKey,
  CardDragStartedEvent,
  CardDropTargetEvent,
  PlayRequestedEvent
} from '../shared/card-area/card-area.component';
import type { TokenStackActionEvent } from '../shared/card-detail-viewer/card-detail-viewer.component';
import type { NewSaveConfiguration } from './game-header-footer/game-header-footer.component';
import { GameMenuService } from '../game-menu.service';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { ScryNotificationsComponent } from './scry-notifications/scry-notifications.component';
import { DrawActionApiService, DrawActionView } from '../../services/DrawActionApiService';
import { SearchActionApiService, SearchActionResult } from '../../services/SearchActionApiService';
import { LifeAction, LifeActionApiService, LifeDirection } from '../../services/LifeActionApiService';
import { CounterActionApiService } from '../../services/CounterActionApiService';
import { PlayerControlService, PlayerInteractionAction, PlayerInteractionRequest, PlayerInteractionResult } from '../../services/PlayerControlService';
import { isExpectedEmptyNotificationError } from '../shared/game-notification.directive';

type PlayerInteraction = 'draw' | 'poison' | 'commander-damage' | 'life' | 'hand' | 'scry' | 'surveil' | 'search';
type TopCardDestination = 'top' | 'bottom' | 'graveyard';

interface PendingCardMove extends PlayRequestedEvent {
  targetPlayerId: number;
  targetArea: CardAreaKey;
}

@Component({
  selector: 'app-game-page',
  templateUrl: './game-page.component.html',
  styleUrls: ['./game-page.component.scss'],
  standalone: false
})
export class GamePageComponent implements OnInit, OnDestroy {
  @ViewChild('scryNotifications') scryNotifications?: ScryNotificationsComponent;
  @ViewChild('surveilNotifications') surveilNotifications?: ScryNotificationsComponent;
  title: string = 'Commander Game';
  selectedCard: Card | null = null;
  battlefieldCards: Card[] = [];
  draggedCard: CardDragStartedEvent | null = null;
  pendingCardMove: PendingCardMove | null = null;
  cardMoveError = '';
  currentPlayer: number = 1;
  turnNumber = 1;
  currentPhase = Phase.UPKEEP;
  saveSlot = '';
  saveSlots: GameSession[] = [];
  loadedSlot = '';
  gameStateVersion = 0;
  gameStateError = '';
  private gameStateStatusText = '';
  gameStateStatusSeverity: 'info' | 'success' = 'info';

  get gameStateStatus(): string {
    return this.gameStateStatusText;
  }

  set gameStateStatus(value: string) {
    this.gameStateStatusText = value;
    this.gameStateStatusSeverity = 'info';
  }
  isSavingGame = false;
  isLoadingGame = false;
  serverStateChanged = false;
  interactionsAvailable = true;
  private interactionKey: string | null = null;
  private sessionState: ActiveSessionState | null = null;
  private canConfirmSession = false;

  players: Player[] = [];
  selectedPlayerName: string = '';
  interactionMenuPlayerId: number | null = null;
  interactionPlayer: Player | null = null;
  activeInteraction: PlayerInteraction | null = null;
  interactionAmount = 1;
  interactionError = '';
  drawMayBeDeclined = false;
  lifeDirection: LifeDirection = 'GAIN';
  lifeMayBeDeclined = false;
  searchMode: 'ALL' | 'FILTERED' | 'SECTION' = 'ALL';
  searchTextFilter = '';
  searchTypesText = '';
  searchFirstHalf = true;
  searchDestination: 'HAND' | 'BATTLEFIELD' | 'LIBRARY_TOP' | 'LIBRARY_BOTTOM' = 'HAND';
  searchReveal = false;
  searchShuffle = true;
  searchTapped = false;
  startingScry = false;
  submittingInteraction = false;
  handDraft: Card[] = [];
  deckDraft: Card[] = [];
  commanderDamageSourcePlayerId: number | null = null;
  selectedDeckCard: Card | null = null;
  interactionPreviewCards: Card[] = [];
  interactionCardDestinations: TopCardDestination[] = [];
  expandedPlayerId: number | null = null;
  plannedPlayText = '';
  plannedPlayFeedback = '';
  plannedPlayStatus = 'PENDING';
  payLifePlayableCards: Card[] = [];
  playableCardHintError = '';
  commanderPlayable: boolean | null = null;
  commanderReturns: CommanderReturn[] = [];
  commanderChoice: CommanderReturn | null = null;
  commanderBusy = false;
  commanderError = '';
  commanderPollError = '';
  counterBusy = false;
  private readonly commanderRefresh = new Subject<void>();
  private readonly hiddenCommanderChoices = new Set<number>();
  private savedBoard = '';
  gameRules: GameRulesDto = { ...DEFAULT_GAME_RULES };
  private readonly menuSubscription = new Subscription();
  private pendingFreshGame = false;
  private playableHintTimer: ReturnType<typeof setTimeout> | null = null;
  private playableHintRequestVersion = 0;

  constructor(
    private readonly gameStateApi: GameStateApiService,
    private sharedService: SharedService,
    readonly gameMenu: GameMenuService,
    private readonly adminApi: ActiveGameAdministrationApiService,
    readonly playerControl: PlayerControlService,
    private readonly sessions: ActiveSessionService,
    private readonly drawActions: DrawActionApiService,
    private readonly searchActions: SearchActionApiService,
    private readonly lifeActions: LifeActionApiService,
    private readonly counterActions: CounterActionApiService
  ) {}

  toggleExpanded(player: Player): void {
    this.expandedPlayerId = this.expandedPlayerId === player.playerId ? null : player.playerId;
  }

  @HostListener('document:keydown', ['$event'])
  onKeydown(event: KeyboardEvent): void {
    if (this.expandedPlayerId === null || this.players.length === 0) {
      return;
    }
    if (event.key !== 'ArrowLeft' && event.key !== 'ArrowRight') {
      return;
    }
    const target = event.target as HTMLElement | null;
    if (target && (target.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName))) {
      return;
    }
    const index = this.players.findIndex(player => player.playerId === this.expandedPlayerId);
    const step = event.key === 'ArrowRight' ? 1 : -1;
    const next = (Math.max(index, 0) + step + this.players.length) % this.players.length;
    this.expandedPlayerId = this.players[next].playerId;
    event.preventDefault();
  }

  ngOnInit(): void {
    this.menuSubscription.add(this.sessions.changes.subscribe(state => {
      this.sessionState = state;
      if (!this.interactionKey) {return;}
      this.checkSession();
      if (state.connected && state.interactionKey === this.interactionKey
          && state.gameVersion !== null && state.gameVersion !== undefined
          && state.gameVersion !== this.gameStateVersion && !this.isSavingGame && !this.isLoadingGame && !this.commanderBusy) {
        if (JSON.stringify(this.currentState()) === this.savedBoard) {
          this.refreshActiveBoard();
        } else {
          this.serverStateChanged = true;
          this.gameStateError = 'The saved board changed. Reload before continuing; your unsaved changes have been retained.';
        }
      }
      this.commanderRefresh.next();
    }));
    this.menuSubscription.add(merge(timer(0, 5000), this.commanderRefresh).pipe(
      switchMap(() => {
        const slot = this.scrySlotKey;
        const key = this.interactionKey;
        if (!slot || !this.interactionsAvailable || this.commanderBusy) { return of([]); }
        const seats = this.players.filter(player => player.humanPlayer && this.playerControl.canUseSeat(player.playerId));
        return (seats.length ? forkJoin(seats.map(player => this.gameStateApi.pendingCommanderReturns(slot, player.playerId)))
          .pipe(map(results => results.flat())) : of([])).pipe(catchError(error => {
          if (slot !== this.scrySlotKey || key !== this.interactionKey || !this.interactionsAvailable) {
            return EMPTY;
          }
          this.commanderPollError = isExpectedEmptyNotificationError(error,
            this.commanderReturns.length > 0 || !!this.commanderChoice)
            ? '' : this.getRequestError(error, 'Could not load commander return choices.');
          if ([401, 403, 404, 409].includes(error?.status)) {
            this.commanderChoice = null;
            this.commanderReturns = [];
          }
          return EMPTY;
        }), map(actions => slot === this.scrySlotKey && key === this.interactionKey && this.interactionsAvailable ? actions : []));
      })
    ).subscribe(actions => {
      if (this.commanderBusy) { return; }
      this.commanderPollError = '';
      this.commanderReturns = actions;
      if (this.commanderChoice) {
        this.commanderChoice = actions.find(action => action.id === this.commanderChoice?.id) ?? null;
      }
      if (!this.commanderChoice) {
        this.commanderChoice = actions.find(action => !this.hiddenCommanderChoices.has(action.id)) ?? null;
      }
    }));
    this.menuSubscription.add(this.gameMenu.freshGameRequested.subscribe(() => {
      if (this.isSavingGame) {
        this.gameStateError = 'Wait for the current save to finish before starting a fresh game.';
        return;
      }
      this.pendingFreshGame = true;
      this.startPendingFreshGame();
    }));
    this.gameMenu.unsavedBoard = () => this.savedBoard && JSON.stringify(this.currentState()) !== this.savedBoard
      ? this.gameStateApi.toStateDto(this.loadedSlot, this.currentState())
      : null;
    this.init();
  }

  ngOnDestroy(): void {
    this.gameMenu.unsavedBoard = null;
    this.menuSubscription.unsubscribe();
    if (this.playableHintTimer !== null) {
      clearTimeout(this.playableHintTimer);
    }
    this.playableHintRequestVersion++;
  }

  init(): void {
    this.isLoadingGame = true;
    this.sharedService.getSaveSlots().subscribe({
      next: slots => {
        const template = slots.find(slot => slot.defaultTemplate);
        if (!template) {
          this.gameStateError = 'The default starting template is missing.';
          this.isLoadingGame = false;
          this.pendingFreshGame = false;
          return;
        }
        this.saveSlots = [template, ...slots.filter(slot => !slot.defaultTemplate)];

        // Priority: 1) Active game, 2) Last saved slot, 3) Default template
        const activeGame = this.saveSlots.find(slot => slot.activeGame && !slot.defaultTemplate);
        const lastSaved = this.saveSlots.find(slot => slot.slotKey === 'last_saved' && !slot.defaultTemplate);

        if (activeGame) {
          this.saveSlot = activeGame.slotKey;
        } else if (lastSaved) {
          // Load the last saved slot by default - this will also activate it on the backend
          this.saveSlot = lastSaved.slotKey;
        } else {
          this.saveSlot = template.slotKey;
        }

        this.isLoadingGame = false;
        this.loadGame();
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not load the save slots.');
        this.isLoadingGame = false;
        this.pendingFreshGame = false;
      }
    });
  }

  loadGame(): void {
    if (!this.saveSlot || this.saveSlot === NEW_SAVE_SLOT || this.isLoadingGame || this.isSavingGame) {
      return;
    }
    this.gameStateError = '';
    this.gameStateStatus = '';
    this.isLoadingGame = true;
    const requestedSlot = this.saveSlot;
    this.gameStateApi.load(requestedSlot).subscribe({
      next: state => {
        this.loadedSlot = state.slotKey;
        this.applyGameState(this.gameStateApi.hydrate(state));
        if (state.slotKey === requestedSlot) {
          const loadedSlot = this.saveSlots.find(slot => slot.slotKey === state.slotKey);
          this.markActiveSlot(loadedSlot && !loadedSlot.defaultTemplate ? state.slotKey : null);
        } else {
          // Loading an auto save continues in a working copy, which the list does not know yet.
          this.saveSlot = state.slotKey;
          this.refreshSaveSlots();
        }
        this.isLoadingGame = false;
        this.commanderRefresh.next();
        this.startPendingFreshGame();
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not load the game from PostgreSQL.');
        this.isLoadingGame = false;
        this.startPendingFreshGame();
      }
    });
  }

  private refreshSaveSlots(): void {
    this.sharedService.getSaveSlots().subscribe({
      next: slots => {
        const template = slots.find(slot => slot.defaultTemplate);
        this.saveSlots = template ? [template, ...slots.filter(slot => !slot.defaultTemplate)] : slots;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not load the save slots.');
      }
    });
  }

  reloadAfterPlayerAction(): void {
    if (!this.serverStateChanged || !window.confirm('Reload the saved game? Unsaved board changes will be lost.')) {
      return;
    }
    this.saveSlot = this.loadedSlot;
    this.loadGame();
  }

  private startPendingFreshGame(): void {
    if (!this.pendingFreshGame || this.isLoadingGame) {
      return;
    }
    this.pendingFreshGame = false;
    const template = this.saveSlots.find(slot => slot.defaultTemplate);
    if (!template) {
      this.gameStateError = 'The default starting template is missing.';
      return;
    }
    this.isLoadingGame = true;
    this.gameStateError = '';
    this.gameStateStatus = '';

    // Clear the message queue for the current active game before starting a fresh game
    this.adminApi.deleteAllQueueItems().subscribe({
      next: () => {
        // Queue cleared successfully, now load the fresh game template
        this.loadFreshGameTemplate(template);
      },
      error: (error) => {
        // If there's no active game or queue is already empty, that's fine - continue with fresh game
        // Only show error if it's a different type of failure
        if (error instanceof HttpErrorResponse && error.status !== 404) {
          this.gameStateError = this.getRequestError(error, 'Could not clear the message queue.');
          this.isLoadingGame = false;
          return;
        }
        // Continue with fresh game even if queue clearing failed
        this.loadFreshGameTemplate(template);
      }
    });
  }

  private loadFreshGameTemplate(template: GameSession): void {
    this.gameStateApi.load(template.slotKey).subscribe({
      next: dto => {
        const state = this.gameStateApi.hydrate(dto);
        if (state.players.length !== 4 || state.players.some(player =>
          player.deck.length + player.hand.length > 0 && player.hand.length !== 7)) {
          this.gameStateError = 'The default starting template did not provide a seven-card hand for each assigned deck.';
          this.isLoadingGame = false;
          this.startPendingFreshGame();
          return;
        }
        state.players.forEach(player => {
          player.lifePoints = DEFAULT_GAME_RULES.startingLife;
        });
        state.rules = { ...DEFAULT_GAME_RULES };
        state.turnNumber = 1;
        state.currentPhase = Phase.UPKEEP;
        state.currentPlayer = 1;
        this.closeInteraction();
        this.interactionMenuPlayerId = null;
        this.draggedCard = null;
        this.pendingCardMove = null;
        this.cardMoveError = '';
        this.loadedSlot = template.slotKey;
        this.applyGameState(state);
        this.saveSlot = NEW_SAVE_SLOT;
        this.markActiveSlot(null);
        this.gameStateStatus = 'Fresh game started. Select Save to create a new save.';
        this.isLoadingGame = false;
        this.startPendingFreshGame();
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not start a fresh game.');
        this.isLoadingGame = false;
        this.startPendingFreshGame();
      }
    });
  }

  get canSaveGame(): boolean {
    if (this.serverStateChanged) {return false;}
    if (this.saveSlot === NEW_SAVE_SLOT) {
      return this.players.length >= 2;
    }
    const slot = this.saveSlots.find(item => item.slotKey === this.saveSlot);
    return this.players.length === this.gameRules.playerCount
      && this.loadedSlot === this.saveSlot
      && !!slot
      && !slot.defaultTemplate;
  }

  saveNewGame(configuration: NewSaveConfiguration): void {
    const title = configuration.title;
    if (!this.canSaveGame || this.saveSlot !== NEW_SAVE_SLOT || this.isSavingGame || this.isLoadingGame) {
      return;
    }
    this.gameRules = { ...configuration.rules };
    this.isSavingGame = true;
    this.gameStateError = '';
    this.gameStateStatus = '';
    // A game in progress keeps its life totals; a fresh game starts at the starting life.
    const freshGame = this.saveSlots.find(slot => slot.slotKey === this.loadedSlot)?.defaultTemplate ?? true;
    const state: LoadedGameState = {
      slotKey: this.loadedSlot,
      interactionKey: this.interactionKey,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players.slice(0, this.gameRules.playerCount).map(player => {
        if (freshGame) {
          player.lifePoints = this.gameRules.startingLife;
        }
        if (this.gameRules.manaRule === 'HEARTSTONE') {
          player.deck = player.deck.filter(card =>
            !card.getTypes().some(type => type.toLocaleLowerCase() === 'land'));
          player.hand = player.hand.filter(card =>
            !card.getTypes().some(type => type.toLocaleLowerCase() === 'land'));
        }
        return player;
      }),
      rules: this.gameRules
    };
    this.gameStateApi.createSave(title, state).subscribe({
      next: saved => {
        const created: GameSession = {
          id: 0,
          slotKey: saved.slotKey,
          sessionTitle: title,
          defaultTemplate: false,
          activeGame: true
        };
        this.sharedService.getSaveSlots().subscribe({
          next: slots => {
            const template = slots.find(slot => slot.defaultTemplate);
            this.saveSlots = template ? [template, ...slots.filter(slot => !slot.defaultTemplate)] : slots;
            this.finishNewSave(saved, title);
          },
          error: () => {
            this.saveSlots = [...this.saveSlots.map(slot => ({ ...slot, activeGame: false })), created];
            this.finishNewSave(saved, title);
          }
        });
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not create the save.');
        this.isSavingGame = false;
      }
    });
  }

  private finishNewSave(saved: GameStateDto, title: string): void {
    this.loadedSlot = saved.slotKey;
    this.applyGameState(this.gameStateApi.hydrate(saved));
    this.saveSlot = saved.slotKey;
    this.markActiveSlot(saved.slotKey);
    this.gameStateStatus = `Saved as "${title}".`;
    this.isSavingGame = false;
  }

  saveGame(): void {
    if (!this.canSaveGame || this.isSavingGame || this.isLoadingGame) {
      return;
    }
    this.isSavingGame = true;
    this.gameStateError = '';
    this.gameStateStatus = '';
    const state: LoadedGameState = {
      slotKey: this.saveSlot,
      interactionKey: this.interactionKey,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    };
    this.gameStateApi.save(this.saveSlot, state).subscribe({
      next: saved => {
        this.applyGameState(this.gameStateApi.hydrate(saved));
        this.gameStateStatus = `Saved to ${this.saveSlot}.`;
        this.isSavingGame = false;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not save the game.');
        this.isSavingGame = false;
      }
    });
  }

  postPlannedPlay(status: 'PENDING' | 'CONFIRMED' | 'INVALIDATED' = 'PENDING'): void {
    const play = {
      turnNumber: this.turnNumber,
      phase: this.currentPhase,
      playerSeatId: this.currentPlayer,
      gameVersion: this.gameStateVersion,
      status,
      newToBattlefield: [],
      newToLandsZone: [],
      playExplanationText: this.plannedPlayText
    };
    this.gameStateApi.updatePlannedPlay(play).subscribe({
      next: () => {
        this.plannedPlayStatus = status;
        this.gameStateStatus = status === 'INVALIDATED'
          ? 'Planned play marked invalid.'
          : status === 'CONFIRMED'
            ? 'Planned play confirmed.'
            : 'Planned play posted.';
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not update planned play.');
      }
    });
  }

  private applyGameState(state: LoadedGameState): void {
    if (this.interactionKey !== (state.interactionKey ?? null)) {
      this.commanderChoice = null;
      this.commanderReturns = [];
      this.commanderPollError = '';
      this.hiddenCommanderChoices.clear();
    }
    this.canConfirmSession = this.isLoadingGame || this.isSavingGame;
    this.interactionKey = state.interactionKey ?? null;
    this.interactionsAvailable = true;
    this.serverStateChanged = false;
    this.players = state.players;
    this.gameRules = state.rules ?? { ...DEFAULT_GAME_RULES };
    this.turnNumber = state.turnNumber;
    this.currentPhase = state.currentPhase;
    this.currentPlayer = state.currentPlayer;
    this.gameStateVersion = state.version;
    this.savedBoard = JSON.stringify(this.currentState());
    this.checkSession();
    this.selectedCard = null;
    this.selectedPlayerName = '';
    this.refreshBattlefieldCards();
    this.refreshPlayableCardHints();
    this.gameStateApi.getPlannedPlay().subscribe({
      next: (play: unknown) => {
        if (play && typeof play === 'object') {
          const planned = play as { status?: string; playExplanationText?: string };
          this.plannedPlayStatus = planned.status ?? 'PENDING';
          this.plannedPlayText = planned.playExplanationText ?? '';
        }
      },
      error: () => {
        this.plannedPlayText = '';
        this.plannedPlayStatus = 'PENDING';
      }
    });
  }

  private checkSession(): void {
    if (!this.sessionState || !this.interactionKey) {return;}
    if (this.sessionState.connected && this.sessionState.interactionKey === this.interactionKey) {
      if (this.canConfirmSession) {
        this.serverStateChanged = false;
        this.interactionsAvailable = true;
        this.canConfirmSession = false;
      }
      return;
    }
    if (!this.sessionState.connected || this.sessionState.interactionKey !== this.interactionKey) {
      this.interactionsAvailable = false;
      this.serverStateChanged = true;
      this.draggedCard = null;
      this.pendingCardMove = null;
      this.commanderChoice = null;
      this.commanderReturns = [];
      this.activeInteraction = null;
      this.interactionPlayer = null;
      this.interactionMenuPlayerId = null;
      this.gameStateError = this.sessionState.connected
        ? 'The active game changed. Reload a save to continue; old interactions have been removed.'
        : 'Session updates are disconnected. Reload after the connection recovers to continue safely.';
    }
  }

  onDiscardChanged(): void {
    this.serverStateChanged = true;
    this.gameStateError = 'Discard or hand limit updated. Reload the saved game before changing the board.';
  }

  onDrawChanged(): void {
    this.refreshActiveBoard();
  }

  readonly saveBoard = (): Observable<unknown> => {
    if (this.serverStateChanged || this.isSavingGame || this.isLoadingGame) {
      return throwError(() => new Error('Reload the saved game first.'));
    }
    if (JSON.stringify(this.currentState()) === this.savedBoard) { return of(null); }
    const slot = this.loadedSlot;
    this.isSavingGame = true;
    return this.gameStateApi.save(slot, this.currentState()).pipe(
      tap(saved => {
        if (this.loadedSlot === slot) { this.applyGameState(this.gameStateApi.hydrate(saved)); }
      }),
      finalize(() => this.isSavingGame = false)
    );
  };

  private markActiveSlot(slotKey: string | null): void {
    this.saveSlots = this.saveSlots.map(slot => ({ ...slot, activeGame: slot.slotKey === slotKey }));
  }

  private getRequestError(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }

  startCardDrag(event: CardDragStartedEvent): void {
    this.draggedCard = event;
    this.cardMoveError = '';
  }

  endCardDrag(): void {
    this.draggedCard = null;
  }

  onCardPlayed(area: CardAreaKey): void {
    if (area === 'battlefield') {
      this.refreshBattlefieldCards();
    }
    this.refreshPlayableCardHints();
  }

  onPlayerStateChanged(): void {
    this.refreshPlayableCardHints();
  }

  private refreshPlayableCardHints(): void {
    this.playableHintRequestVersion++;
    const requestVersion = this.playableHintRequestVersion;
    if (this.playableHintTimer !== null) {
      clearTimeout(this.playableHintTimer);
      this.playableHintTimer = null;
    }
    this.payLifePlayableCards = [];
    this.commanderPlayable = null;
    this.playableCardHintError = '';

    const player = this.players.find(candidate => candidate.playerId === this.currentPlayer);
    if (!player?.humanPlayer || !this.loadedSlot || this.players.length === 0) {
      return;
    }

    const state: LoadedGameState = {
      slotKey: this.loadedSlot,
      interactionKey: this.interactionKey,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    };
    this.playableHintTimer = setTimeout(() => {
      this.playableHintTimer = null;
      this.gameStateApi.getPlayableCardHints(state).subscribe({
        next: hints => {
          if (requestVersion !== this.playableHintRequestVersion
              || this.currentPlayer !== player.playerId) {
            return;
          }
          this.commanderPlayable = hints.commanderPlayable;
          this.payLifePlayableCards = hints.handIndexes
            .map(index => player.hand[index])
            .filter((card): card is Card => card !== undefined);
        },
        error: error => {
          if (requestVersion === this.playableHintRequestVersion) {
            this.playableCardHintError = this.getRequestError(
              error,
              'Could not calculate cards playable by paying life.'
            );
          }
        }
      });
    }, 100);
  }

  get selectedBattlefield(): Card[] {
    return this.players.find(player => this.selectedCard && player.battlefield.includes(this.selectedCard))
      ?.battlefield ?? [];
  }

  onTokenStackAction(event: TokenStackActionEvent): void {
    const areas: CardAreaKey[] = ['battlefield', 'lands', 'hand', 'graveyard', 'exiled'];
    const player = this.players.find(candidate =>
      areas.some(area => this.getPlayerArea(candidate, area).includes(event.source)));
    const area = player && areas.find(key => this.getPlayerArea(player, key).includes(event.source));
    const cards = player && area ? this.getPlayerArea(player, area) : [];
    const members = area === 'battlefield' && event.source.isToken
      ? tokenStack(cards, event.source, this.battlefieldCards)
      : cards.includes(event.source) ? [event.source] : [];
    if (!Number.isInteger(event.quantity) || event.quantity < 1 || event.quantity > members.length) {
      this.gameStateError = 'The token stack has changed. Select it again.';
      return;
    }
    const chosen = [event.source, ...members.filter(card => card !== event.source)].slice(0, event.quantity);
    if (event.action === 'ADD_COUNTER' || event.action === 'REMOVE_COUNTER') {
      const removal = event.action === 'REMOVE_COUNTER';
      const targets = [...new Set([...chosen, ...(event.additionalTargets ?? [])])];
      if (this.counterBusy) { return; }
      if (!this.scrySlotKey || (area !== 'battlefield' && area !== 'lands')
          || targets.some(card => card.gameInstanceId === null)) {
        this.gameStateError = 'Save and activate the game and select battlefield cards before changing counters.';
        return;
      }
      if (!event.counterType || !event.counterName || !event.counterAmount || event.counterAmount < 1) {
        this.gameStateError = 'A valid counter and amount are required.';
        return;
      }
      const request = {
        slotKey: this.loadedSlot, gameVersion: this.gameStateVersion,
        cardIds: targets.map(card => card.gameInstanceId!), counterType: event.counterType,
        counterName: event.counterName, amount: event.counterAmount, mayAdd: !!event.mayAdd,
        removal, recipientSeat: event.recipientSeat ?? null
      };
      const requester = this.playerControl.playerSeat() ?? this.currentPlayer;
      this.counterBusy = true;
      const result$ = this.playerControl.admin() ? this.counterActions.start(request)
        : this.counterActions.request(request, requester);
      result$.subscribe({
        next: result => {
          this.counterBusy = false;
          if (request.slotKey !== this.loadedSlot) { return; }
          this.gameStateError = '';
          this.gameStateStatus = result.state === 'PROPOSED' ? 'Counter request sent to the administrator.'
            : result.state === 'LEASED' ? 'Counter offer sent to the player.'
              : removal ? 'Counters removed.' : 'Counters added.';
          if (result.state === 'COMPLETED') { this.refreshActiveBoard(); }
        },
        error: error => {
          this.counterBusy = false;
          this.gameStateError = this.getRequestError(error, 'Could not submit the counter action.');
        }
      });
      return;
    }
    if (event.action === 'TAP' || event.action === 'UNTAP') {
      chosen.forEach(card => card.tapped = event.action === 'TAP');
    } else if (event.action === 'REMOVE' || event.action === 'DESTROY' || event.action === 'EXILE') {
      this.removeTokens(cards, chosen);
    }
    this.gameStateError = '';
    this.refreshPlayableCardHints();
  }

  dropCardOnArea(target: CardDropTargetEvent): void {
    const draggedCard = this.draggedCard;
    this.draggedCard = null;
    if (!draggedCard ||
        (draggedCard.playerId === target.playerId && draggedCard.area === target.area)) {
      return;
    }

    const move: PendingCardMove = {
      ...draggedCard,
      targetPlayerId: target.playerId,
      targetArea: target.area
    };

    if (move.playerId !== move.targetPlayerId) {
      this.pendingCardMove = move;
      this.cardMoveError = '';
      return;
    }
    this.moveCard(move);
  }

  onPlayRequested(play: PlayRequestedEvent): void {
    this.moveCard({ ...play, targetPlayerId: play.playerId, targetArea: 'battlefield' });
  }

  get cardMoveConfirmationText(): string {
    const move = this.pendingCardMove;
    if (!move) {
      return '';
    }
    const sourcePlayer = this.players.find(player => player.playerId === move.playerId);
    const targetPlayer = this.players.find(player => player.playerId === move.targetPlayerId);
    if (move.card.isToken && (move.targetArea === 'hand' || move.targetArea === 'graveyard' || move.targetArea === 'exiled')) {
      return `Remove ${move.card.getName()} from ${sourcePlayer?.name ?? `Player ${move.playerId}`}? Tokens cannot remain in that zone.`;
    }
    return `Are you sure you want to move ${move.card.getName()} from ` +
      `${sourcePlayer?.name ?? `Player ${move.playerId}`} to ` +
      `${targetPlayer?.name ?? `Player ${move.targetPlayerId}`}?`;
  }

  confirmCardMove(): void {
    if (!this.pendingCardMove) {
      return;
    }
    if (this.moveCard(this.pendingCardMove)) {
      this.pendingCardMove = null;
      this.cardMoveError = '';
    }
  }

  cancelCardMove(): void {
    this.pendingCardMove = null;
    this.cardMoveError = '';
  }

  private moveCard(move: PendingCardMove): boolean {
    if (this.serverStateChanged || !this.playerControl.canUseSeat(move.playerId)) {
      this.cardMoveError = 'This player cannot move cards in the current game.';
      return false;
    }
    const sourcePlayer = this.players.find(player => player.playerId === move.playerId);
    const targetPlayer = this.players.find(player => player.playerId === move.targetPlayerId);
    if (!sourcePlayer || !targetPlayer) {
      this.cardMoveError = 'The source or destination player could not be found.';
      return false;
    }

    const sourceCards = this.getPlayerArea(sourcePlayer, move.area);
    const targetCards = this.getPlayerArea(targetPlayer, move.targetArea);
    const cardIndex = sourceCards.indexOf(move.card);
    if (cardIndex === -1) {
      this.cardMoveError = 'The card is no longer in its original area.';
      return false;
    }
    if (this.commanderBusy) {
      this.cardMoveError = 'Wait for the current card action to finish.';
      return false;
    }
    if (move.card.isCommander && move.area === 'commandZone' && move.targetArea === 'battlefield'
        && move.playerId !== move.targetPlayerId) {
      this.cardMoveError = 'Cast the commander onto its own battlefield.';
      return false;
    }
    if (this.costsMana(move)) {
      this.performServerMove(move, 'CAST');
      return true;
    }
    if (move.card.isCommander && move.area === 'battlefield'
        && (move.targetArea === 'graveyard' || move.targetArea === 'exiled')) {
      this.performServerMove(move, move.targetArea === 'exiled' ? 'EXILE' : 'REMOVE');
      return true;
    }
    if (move.card.isCommander && move.targetArea === 'commandZone') {
      const choice = this.commanderReturns.find(action => action.commanderId === move.card.gameInstanceId);
      if (choice) {
        this.openCommanderChoice(choice);
        return true;
      }
      this.cardMoveError = 'A commander can return only through its pending Yes/No choice after removal.';
      return false;
    }
    if (move.targetArea === 'commandZone'
        && (move.card !== targetPlayer.commander || targetCards.length !== 0)) {
      this.cardMoveError = 'Only this player\'s commander can be placed in the Command Zone.';
      return false;
    }

    if (move.card.isToken && (move.targetArea === 'hand' || move.targetArea === 'graveyard' || move.targetArea === 'exiled')) {
      const members = move.area === 'battlefield'
        ? tokenStack(sourceCards, move.card, this.battlefieldCards)
        : [move.card];
      this.removeTokens(sourceCards, members);
      return true;
    }

    const [card] = sourceCards.splice(cardIndex, 1);
    if (!card) {
      this.cardMoveError = 'The card could not be moved.';
      return false;
    }
    if (move.area === 'exiled' && move.targetArea !== 'exiled') {
      card.foretold = false;
      card.faceDown = false;
    }
    const onBattlefield = (area: CardAreaKey) => area === 'battlefield' || area === 'lands';
    if (onBattlefield(move.area) && !onBattlefield(move.targetArea)) {
      card.showFace(true);
    }
    targetCards.push(card);
    if (move.tapped !== undefined) {
      card.tapped = move.tapped;
    }
    if (move.asToken !== undefined) {
      card.isToken = move.asToken && !card.isCommander;
    }
    if (card.isCommander) {
      card.inCommanderZone = move.targetArea === 'commandZone';
    }
    if (move.targetArea === 'battlefield' && move.area !== 'battlefield') {
      card.applySummoningSickness();
    }

    if (this.selectedCard === card) {
      this.selectedPlayerName = targetPlayer.name;
    }
    if (move.area === 'battlefield' || move.targetArea === 'battlefield') {
      this.refreshBattlefieldCards();
    }
    this.refreshPlayableCardHints();
    return true;
  }

  // Only casting from hand or command zone onto the own battlefield costs mana; lands and tokens are free.
  private costsMana(move: PendingCardMove): boolean {
    if (!this.gameMenu.autoPayOnCast()
        || move.targetArea !== 'battlefield' || move.playerId !== move.targetPlayerId) {
      return false;
    }
    if (move.area === 'commandZone') {
      return move.card.isCommander;
    }
    // Boards that are not the active game stay free to edit; a double-faced side may have no cost.
    return move.area === 'hand' && !!this.scrySlotKey && !move.card.isToken && !move.asToken
      && !move.card.getType().some(type => type.is(CardType.LAND))
      && (move.card.isCommander || !!move.card.manaAsString);
  }

  private currentState(): LoadedGameState {
    return { slotKey: this.loadedSlot, interactionKey: this.interactionKey, turnNumber: this.turnNumber,
      currentPhase: this.currentPhase, currentPlayer: this.currentPlayer, version: this.gameStateVersion,
      players: this.players, rules: this.gameRules };
  }

  private performServerMove(move: PendingCardMove, cause: 'CAST' | 'REMOVE' | 'EXILE'): void {
    if (this.commanderBusy || !this.scrySlotKey) {
      this.cardMoveError = 'Load an active game before acting on its commander.';
      return;
    }
    const isCommander = move.card.isCommander;
    const name = move.card.getName();
    this.commanderBusy = true;
    this.isSavingGame = true;
    this.commanderError = '';
    const slot = this.loadedSlot;
    this.menuSubscription.add(this.gameStateApi.save(slot, this.currentState()).pipe(
      switchMap(saved => {
        if (this.loadedSlot !== slot) { return EMPTY; }
        const state = this.gameStateApi.hydrate(saved);
        this.applyGameState(state);
        const id = move.card.gameInstanceId ?? (move.area === 'commandZone'
          ? state.players.find(player => player.playerId === move.playerId)?.commander?.gameInstanceId : null);
        if (id === null || id === undefined) { throw new Error(`${name} was not persisted.`); }
        return cause === 'CAST'
          ? this.gameStateApi.castCard(state, move.playerId, id,
            move.area === 'hand' ? 'HAND' : 'COMMAND_ZONE', !!move.tapped)
          : this.gameStateApi.removeCommander(state, move.playerId, id, cause);
      }),
      switchMap(result => {
        this.gameStateStatus = 'status' in result && result.status !== 'COMPLETED'
          ? `Casting ${name} awaits administrator approval.`
          : cause === 'CAST' ? `${name} was cast.` : 'Commander action applied.';
        return this.gameStateApi.activeState(this.interactionKey!);
      })
    ).subscribe({
      next: state => {
        this.commanderBusy = false;
        this.isSavingGame = false;
        if (this.loadedSlot === slot && state.interactionKey === this.interactionKey) {
          this.applyGameState(this.gameStateApi.hydrate(state));
          this.commanderRefresh.next();
        }
      },
      error: error => {
        this.commanderBusy = false;
        this.isSavingGame = false;
        this.cardMoveError = this.getRequestError(error, `Could not move ${name}.`);
        if (isCommander) {
          this.commanderError = this.cardMoveError;
        }
        this.commanderRefresh.next();
      },
      complete: () => { this.commanderBusy = false; this.isSavingGame = false; }
    }));
  }

  openCommanderChoice(choice: CommanderReturn): void {
    if (!this.commanderBusy && choice.slotKey === this.scrySlotKey) {
      this.commanderChoice = choice;
      this.hiddenCommanderChoices.delete(choice.id);
      this.commanderError = '';
    }
  }

  closeCommanderChoice(): void {
    if (!this.commanderBusy && this.commanderChoice) {
      this.hiddenCommanderChoices.add(this.commanderChoice.id);
      this.commanderChoice = null;
    }
  }

  answerCommanderChoice(answer: boolean): void {
    const choice = this.commanderChoice;
    if (!choice || this.commanderBusy || !this.interactionsAvailable || this.serverStateChanged) { return; }
    this.commanderBusy = true;
    this.isSavingGame = true;
    this.commanderError = '';
    this.menuSubscription.add(this.gameStateApi.save(this.loadedSlot, this.currentState()).pipe(
      switchMap(saved => {
        const state = this.gameStateApi.hydrate(saved);
        if (choice.slotKey !== this.scrySlotKey || state.interactionKey !== this.interactionKey) { return EMPTY; }
        this.applyGameState(state);
        return this.gameStateApi.chooseCommanderReturn(choice, answer, this.interactionKey);
      }),
      switchMap(() => this.gameStateApi.activeState(this.interactionKey!))
    ).subscribe({
      next: state => {
        this.commanderBusy = false;
        this.isSavingGame = false;
        if (state.interactionKey === this.interactionKey && choice.slotKey === this.scrySlotKey) {
          this.commanderReturns = this.commanderReturns.filter(action => action.id !== choice.id);
          this.commanderChoice = null;
          this.applyGameState(this.gameStateApi.hydrate(state));
          this.commanderRefresh.next();
        }
      },
      error: error => {
        this.commanderBusy = false;
        this.isSavingGame = false;
        this.commanderError = this.getRequestError(error, 'Could not answer the commander choice.');
        this.commanderRefresh.next();
      },
      complete: () => { this.commanderBusy = false; this.isSavingGame = false; }
    }));
  }

  private refreshActiveBoard(): void {
    if (!this.interactionKey || this.isLoadingGame) { return; }
    const key = this.interactionKey;
    const snapshot = JSON.stringify(this.currentState());
    this.isLoadingGame = true;
    this.menuSubscription.add(this.gameStateApi.activeState(key).subscribe({
      next: state => {
        if (this.interactionKey === key && state.interactionKey === key
            && JSON.stringify(this.currentState()) === snapshot) {
          this.applyGameState(this.gameStateApi.hydrate(state));
        } else if (this.interactionKey === key && state.interactionKey === key) {
          this.serverStateChanged = true;
          this.gameStateError = 'The saved board changed. Your unsaved changes have been retained; reload before continuing.';
        }
        this.isLoadingGame = false;
        this.commanderRefresh.next();
      },
      error: error => {
        this.isLoadingGame = false;
        this.gameStateError = this.getRequestError(error, 'Could not refresh the active board.');
      }
    }));
  }

  private removeTokens(sourceCards: Card[], tokens: Card[]): void {
    for (const token of tokens) {
      sourceCards.splice(sourceCards.indexOf(token), 1);
    }
    for (const player of this.players) {
      for (const card of player.battlefield) {
        card.attached = card.attached.filter(attached => !tokens.includes(attached));
      }
    }
    if (this.selectedCard && tokens.includes(this.selectedCard)) {
      this.selectedCard = null;
      this.selectedPlayerName = '';
    }
    this.refreshBattlefieldCards();
  }

  private getPlayerArea(player: Player, area: CardAreaKey): Card[] {
    switch (area) {
    case 'hand': return player.hand;
    case 'battlefield': return player.battlefield;
    case 'graveyard': return player.graveyard;
    case 'exiled': return player.exiled;
    case 'lands': return player.lands;
    case 'commandZone': return player.commandZone;
    }
  }

  private refreshBattlefieldCards(): void {
    this.battlefieldCards = this.players.flatMap(player => player.battlefield);
  }

  selectCard(card: Card, playerName: string): void {
    this.selectedCard = card;
    this.selectedPlayerName = playerName;
  }

  togglePlayerEdit(player: Player): void {
    player.editmode = !player.editmode;
  }

  toggleInteractionMenu(player: Player): void {
    if (this.serverStateChanged || !this.playerControl.canUseSeat(player.playerId)) {return;}
    this.interactionMenuPlayerId = this.interactionMenuPlayerId === player.playerId
      ? null
      : player.playerId;
  }

  shuffleDeck(player: Player): void {
    this.interactionMenuPlayerId = null;
    if (this.serverStateChanged || !this.playerControl.canUseSeat(player.playerId)) {return;}
    if (this.playerControl.needsPlayerWorkflow(player.playerId)) {
      this.sendPlayerInteraction(player, 'SHUFFLE');
      return;
    }
    player.deck = shuffleDeck(player.deck);
  }

  openInteraction(player: Player, interaction: PlayerInteraction): void {
    if (this.serverStateChanged || !this.playerControl.canUseSeat(player.playerId)) {return;}
    this.interactionMenuPlayerId = null;
    this.interactionPlayer = player;
    this.activeInteraction = interaction;
    this.interactionAmount = interaction === 'poison'
        ? player.poisonCounters
        : 1;
    this.interactionError = '';
    this.drawMayBeDeclined = false;
    this.lifeDirection = 'GAIN';
    this.lifeMayBeDeclined = false;
    this.searchMode = 'ALL';
    this.searchTextFilter = '';
    this.searchTypesText = '';
    this.searchFirstHalf = true;
    this.searchDestination = 'HAND';
    this.searchReveal = false;
    this.searchShuffle = true;
    this.searchTapped = false;
    this.selectedDeckCard = player.deck[0] ?? null;
    this.interactionPreviewCards = [];
    this.interactionCardDestinations = [];
    this.handDraft = [...player.hand];
    this.deckDraft = [...player.deck];
    this.commanderDamageSourcePlayerId = this.players.find(
      opponent => opponent.playerId !== player.playerId
    )?.playerId ?? null;

    if (interaction === 'commander-damage' && this.commanderDamageSourcePlayerId !== null) {
      this.interactionAmount =
        player.commanderDamageByPlayerId[this.commanderDamageSourcePlayerId] ?? 0;
    }

    if (interaction === 'scry' && !player.humanPlayer) {
      this.refreshTopCardPreview();
    }
  }

  getInteractionTitle(): string {
    switch (this.activeInteraction) {
    case 'draw': return 'Draw Cards';
    case 'poison': return 'Set Poison Counters';
    case 'commander-damage': return 'Set Commander Damage';
    case 'life': return 'Change Life';
    case 'hand': return 'Edit Hand';
    case 'scry': return 'Scry';
    case 'surveil': return 'Surveil';
    case 'search': return 'Search in Deck';
    default: return 'Player Interaction';
    }
  }

  getCommanderTooltip(commander: Card | null): string {
    if (!commander) {
      return '';
    }
    const base = commander.getManaCost() || '{0}';
    const tax = commander.isCommander ? commander.commanderManaTax : 0;
    const generic = base.match(/^\{(\d+)\}/);
    const effective = tax === 0 ? base : generic
      ? base.replace(/^\{\d+\}/, `{${Number(generic[1]) + tax}}`) : `{${tax}}${base}`;
    return `${commander.getName()}\nBase mana cost: ${base}\nEffective mana cost: ${effective}\n` +
      `Commander mana tax: ${tax}\n${commander.getText()}`;
  }

  floatingManaText(player: Player): string {
    return Object.entries(player.floatingMana).filter(([, amount]) => amount > 0)
      .map(([colour, amount]) => `${colour}: ${amount}`).join(', ');
  }

  selectCommander(player: Player): void {
    if (!player.commander) {
      return;
    }
    this.selectCard(player.commander, player.name);
  }

  closeInteraction(): void {
    this.activeInteraction = null;
    this.interactionPlayer = null;
    this.interactionError = '';
  }

  applyInteraction(): void {
    const player = this.interactionPlayer;
    if (!player || !this.activeInteraction) {
      return;
    }
    if (!this.playerControl.canUseSeat(player.playerId)) {
      this.interactionError = 'This player seat is not available.';
      return;
    }
    if (this.activeInteraction === 'draw') {
      this.submitDraw(player);
      return;
    }
    if (this.activeInteraction === 'life') {
      this.submitLife(player);
      return;
    }
    if (this.activeInteraction === 'surveil') {
      this.sendSurveil(player);
      return;
    }
    if (this.activeInteraction === 'search') {
      this.sendSearch(player);
      return;
    }
    if (this.playerControl.needsPlayerWorkflow(player.playerId)) {
      const actions: Record<PlayerInteraction, PlayerInteractionAction> = {
        draw: 'DRAW', poison: 'SET_POISON', 'commander-damage': 'SET_COMMANDER_DAMAGE',
        life: 'SET_LIFE', hand: 'EDIT_HAND', scry: 'SCRY', surveil: 'SURVEIL', search: 'SEARCH_IN_DECK'
      };
      this.sendPlayerInteraction(player, actions[this.activeInteraction]);
      return;
    }

    switch (this.activeInteraction) {
    case 'poison': {
      const amount = this.getInteractionAmount(0, 999);
      if (amount === null) {
        return;
      }
      player.poisonCounters = amount;
      this.closeInteraction();
      return;
    }
    case 'commander-damage': {
      const amount = this.getInteractionAmount(0, 999);
      const sourceId = this.commanderDamageSourcePlayerId;
      if (amount === null) {
        return;
      }
      if (sourceId === null || sourceId === player.playerId) {
        this.interactionError = 'Choose another player as the commander damage source.';
        return;
      }
      player.commanderDamageByPlayerId[sourceId] = amount;
      this.closeInteraction();
      return;
    }
    case 'scry':
      if (player.humanPlayer) {
        this.sendHumanScry(player);
        return;
      }
      if (this.applyTopCardAction(player, 'scry')) {
        this.closeInteraction();
      }
      return;
    case 'hand':
      return;
    }
  }

  private submitLife(player: Player): void {
    if (this.submittingInteraction) { return; }
    if (!this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before changing life.';
      return;
    }
    const isAdmin = this.playerControl.admin();
    const isRequest = !isAdmin && this.playerControl.playerSeat() === player.playerId;
    const amount = this.getInteractionAmount(1, isRequest ? 100 : 999);
    if (amount === null) { return; }
    const request = {
      slotKey: this.loadedSlot, gameVersion: this.gameStateVersion, seat: player.playerId,
      amount, direction: this.lifeDirection, mayChange: isAdmin && this.lifeMayBeDeclined
    };
    this.submittingInteraction = true;
    this.interactionError = '';
    const result$: Observable<LifeAction | void> = isAdmin ? this.lifeActions.start(request)
      : isRequest ? this.lifeActions.request(request) : this.lifeActions.direct(request);
    result$.subscribe({
      next: result => {
        this.submittingInteraction = false;
        if (this.loadedSlot !== request.slotKey) { return; }
        this.closeInteraction();
        this.gameStateStatus = isRequest ? 'Life request sent to the administrator.'
          : request.mayChange ? 'Life offer sent to the player.' : 'Life change completed.';
        if (result?.state === 'COMPLETED') {
          this.gameStateStatusSeverity = 'success';
          this.refreshActiveBoard();
        }
      },
      error: error => {
        this.submittingInteraction = false;
        this.interactionError = this.getRequestError(error, 'Could not submit the life action.');
      }
    });
  }

  private submitDraw(player: Player): void {
    if (this.submittingInteraction) {return;}
    if (!this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before requesting a draw.';
      return;
    }
    if (player.deck.some(card => card.gameInstanceId === null)) {
      this.interactionError = 'Save the game before requesting a draw.';
      return;
    }
    const amount = this.getInteractionAmount(1, 999);
    if (amount === null) {return;}
    const request = {
      slotKey: this.loadedSlot,
      gameVersion: this.gameStateVersion,
      seat: player.playerId,
      amount,
      mayDraw: this.playerControl.admin() && this.drawMayBeDeclined
    };
    this.submittingInteraction = true;
    this.interactionError = '';
    const request$: Observable<DrawActionView | void> = this.playerControl.admin()
      ? this.drawActions.startAdmin(request)
      : this.playerControl.playerSeat() === player.playerId
        ? this.drawActions.requestLease({ slotKey: request.slotKey, seat: request.seat, amount })
        : this.drawActions.drawDirectly({ ...request, mayDraw: false });
    request$.subscribe({
      next: result => {
        this.submittingInteraction = false;
        if (this.loadedSlot !== request.slotKey) {return;}
        this.closeInteraction();
        if (this.playerControl.admin()) {
          this.gameStateStatus = request.mayDraw ? 'Draw offer sent to the player.'
            : 'Draw action completed.';
        } else if (this.playerControl.playerSeat() === player.playerId) {
          this.gameStateStatus = 'Draw lease request sent to the administrator.';
        } else {
          this.gameStateStatus = 'Draw action completed.';
        }
        if (result && result.state === 'COMPLETED') {
          this.gameStateStatusSeverity = 'success';
          this.refreshActiveBoard();
        }
      },
      error: error => {
        this.submittingInteraction = false;
        this.interactionError = this.getRequestError(error, 'Could not submit the draw action.');
      }
    });
  }

  private sendHumanScry(player: Player): void {
    const amount = this.getInteractionAmount(1, 999);
    if (amount === null || this.startingScry) {
      return;
    }
    if (!this.scryNotifications || !this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before starting a scry.';
      return;
    }
    const slot = this.loadedSlot;
    this.startingScry = true;
    this.scryNotifications.start(player, amount, this.gameStateVersion).subscribe({
      next: () => {
        this.startingScry = false;
        if (this.loadedSlot === slot && this.interactionPlayer === player && this.activeInteraction === 'scry') {
          this.closeInteraction();
        }
      },
      error: error => {
        this.startingScry = false;
        if (this.loadedSlot === slot && this.interactionPlayer === player) {
          this.interactionError = this.getRequestError(error, 'Could not send the scry action.');
        }
      }
    });
  }

  private sendSurveil(player: Player): void {
    const amount = this.getInteractionAmount(1, 999);
    if (amount === null || this.startingScry) { return; }
    if (!this.surveilNotifications || !this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before starting a surveil.';
      return;
    }
    const slot = this.loadedSlot;
    this.startingScry = true;
    this.surveilNotifications.start(player, amount, this.gameStateVersion).subscribe({
      next: () => {
        this.startingScry = false;
        if (this.loadedSlot === slot && this.interactionPlayer === player && this.activeInteraction === 'surveil') {
          this.closeInteraction();
        }
      },
      error: error => {
        this.startingScry = false;
        if (this.loadedSlot === slot && this.interactionPlayer === player) {
          this.interactionError = this.getRequestError(error, 'Could not send the surveil action.');
        }
      }
    });
  }

  get scrySlotKey(): string {
    return !this.isLoadingGame && this.saveSlots.some(slot => slot.slotKey === this.loadedSlot && slot.activeGame)
      ? this.loadedSlot : '';
  }

  onScryCompleted(result: {
    slotKey: string; seat: number; previousGameVersion: number; gameVersion: number; libraryIds: number[];
  }): void {
    if (result.slotKey !== this.loadedSlot) {
      return;
    }
    const player = this.players.find(candidate => candidate.playerId === result.seat);
    const cards = new Map(player?.deck.map(card => [card.gameInstanceId, card]) ?? []);
    if (!player || cards.size !== result.libraryIds.length
        || result.libraryIds.some(id => !cards.has(id))) {
      this.serverStateChanged = true;
      this.gameStateError = 'Scry completed, but the local library changed. Reload the game before saving.';
      return;
    }
    if (this.gameStateVersion !== result.previousGameVersion) {
      this.serverStateChanged = true;
      this.gameStateError = 'Scry completed, but the game changed elsewhere. Reload it before saving.';
      return;
    }
    player.deck = result.libraryIds.map(id => cards.get(id)!);
    this.gameStateVersion = result.gameVersion;
    this.gameStateStatus = 'Scry completed.';
    this.gameStateStatusSeverity = 'success';
  }

  onSurveilCompleted(result: {
    slotKey: string; seat: number; previousGameVersion: number; gameVersion: number;
    libraryIds: number[]; graveyardIds?: number[];
  }): void {
    if (result.slotKey !== this.loadedSlot) { return; }
    const player = this.players.find(candidate => candidate.playerId === result.seat);
    const cards = new Map([...(player?.deck ?? []), ...(player?.graveyard ?? [])]
      .map(card => [card.gameInstanceId, card]));
    const ids = [...result.libraryIds, ...(result.graveyardIds ?? [])];
    if (!player || !result.graveyardIds || ids.length !== cards.size || new Set(ids).size !== ids.length
        || ids.some(id => !cards.has(id)) || this.gameStateVersion !== result.previousGameVersion) {
      this.serverStateChanged = true;
      this.gameStateError = 'Surveil completed, but the local game changed. Reload the game before saving.';
      return;
    }
    player.deck = result.libraryIds.map(id => cards.get(id)!);
    player.graveyard = result.graveyardIds.map(id => cards.get(id)!);
    this.gameStateVersion = result.gameVersion;
    this.gameStateStatus = 'Surveil completed.';
    this.gameStateStatusSeverity = 'success';
    this.refreshPlayableCardHints();
  }

  onSearchCompleted(result: SearchActionResult & { slotKey: string }): void {
    if (result.slotKey !== this.loadedSlot) {return;}
    const player = this.players.find(candidate => candidate.playerId === result.seat);
    const currentCards = [
      ...(player?.deck ?? []), ...(player?.hand ?? []),
      ...(player?.battlefield ?? []), ...(player?.lands ?? [])
    ];
    const cards = new Map<number, Card>();
    for (const card of currentCards) {
      if (card.gameInstanceId === null || cards.has(card.gameInstanceId)) {
        this.serverStateChanged = true;
        this.gameStateError = 'Search completed, but local card identities are incomplete. Reload the game before saving.';
        return;
      }
      cards.set(card.gameInstanceId, card);
    }
    const zones = [result.libraryIds, result.handIds, result.battlefieldIds, result.landIds];
    const ids = zones.flat();
    if (!player || this.gameStateVersion !== result.previousGameVersion
        || ids.length !== cards.size || new Set(ids).size !== ids.length
        || ids.some(id => !cards.has(id))) {
      this.serverStateChanged = true;
      this.gameStateError = 'Search completed, but the local game changed. Reload it before saving.';
      return;
    }
    player.deck = result.libraryIds.map(id => cards.get(id)!);
    player.hand = result.handIds.map(id => cards.get(id)!);
    player.battlefield = result.battlefieldIds.map(id => cards.get(id)!);
    player.lands = result.landIds.map(id => cards.get(id)!);
    this.gameStateVersion = result.gameVersion;
    this.gameStateStatus = 'Search completed.';
    this.gameStateStatusSeverity = 'success';
    this.refreshBattlefieldCards();
    this.refreshPlayableCardHints();
  }

  refreshTopCardPreview(): void {
    const player = this.interactionPlayer;
    const count = Number.isInteger(this.interactionAmount) && this.interactionAmount > 0
      ? this.interactionAmount
      : 0;
    this.interactionPreviewCards = player ? player.deck.slice(0, count) : [];
    this.interactionCardDestinations = this.interactionPreviewCards.map(() => 'top');
  }

  moveHandCardToDeck(player: Player, card: Card): void {
    if (!this.playerControl.canUseSeat(player.playerId)) {return;}
    const hand = this.playerControl.needsPlayerWorkflow(player.playerId) ? this.handDraft : player.hand;
    const deck = this.playerControl.needsPlayerWorkflow(player.playerId) ? this.deckDraft : player.deck;
    const cardIndex = hand.indexOf(card);
    if (cardIndex === -1) {
      return;
    }
    const [movedCard] = hand.splice(cardIndex, 1);
    if (movedCard) {
      deck.unshift(movedCard);
      if (!this.selectedDeckCard) {
        this.selectedDeckCard = movedCard;
      }
      this.refreshPlayableCardHints();
    }
  }

  moveDeckCardToHand(): void {
    const player = this.interactionPlayer;
    if (!player || !this.selectedDeckCard) {
      return;
    }
    if (!this.playerControl.canUseSeat(player.playerId)) {return;}
    const hand = this.playerControl.needsPlayerWorkflow(player.playerId) ? this.handDraft : player.hand;
    const deck = this.playerControl.needsPlayerWorkflow(player.playerId) ? this.deckDraft : player.deck;
    const cardIndex = deck.indexOf(this.selectedDeckCard);
    if (cardIndex === -1) {
      this.selectedDeckCard = null;
      return;
    }
    const [movedCard] = deck.splice(cardIndex, 1);
    if (movedCard) {
      hand.push(movedCard);
      this.refreshPlayableCardHints();
    }
    this.selectedDeckCard = deck[0] ?? null;
  }

  interactionHand(player: Player): Card[] {
    return this.playerControl.needsPlayerWorkflow(player.playerId) ? this.handDraft : player.hand;
  }

  interactionDeck(player: Player): Card[] {
    return this.playerControl.needsPlayerWorkflow(player.playerId) ? this.deckDraft : player.deck;
  }

  private sendPlayerInteraction(player: Player, action: PlayerInteractionAction): void {
    if (this.submittingInteraction) {return;}
    if (!this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before requesting an action.';
      if (action === 'SHUFFLE') {this.gameStateError = this.interactionError;}
      return;
    }
    const ids = (cards: Card[]): number[] | null =>
      cards.every(card => card.gameInstanceId !== null) ? cards.map(card => card.gameInstanceId!) : null;
    const libraryIds = ids(player.deck);
    const handIds = ids(player.hand);
    if (!libraryIds || !handIds) {
      this.interactionError = 'Save the game before requesting an action.';
      if (action === 'SHUFFLE') {this.gameStateError = this.interactionError;}
      return;
    }
    const request: PlayerInteractionRequest = {
      slotKey: this.loadedSlot, gameVersion: this.gameStateVersion, seat: player.playerId, action,
      libraryIds, handIds
    };
    if (!['SHUFFLE', 'EDIT_HAND'].includes(action)) {
      const minimum = action === 'SET_LIFE' ? -999 : action.startsWith('SET_') ? 0 : 1;
      const amount = this.getInteractionAmount(minimum, 999);
      if (amount === null) {return;}
      request.amount = amount;
    }
    if (action === 'SET_COMMANDER_DAMAGE') {
      if (this.commanderDamageSourcePlayerId === null || this.commanderDamageSourcePlayerId === player.playerId) {
        this.interactionError = 'Choose another player as the commander damage source.';
        return;
      }
      request.commanderSourceSeat = this.commanderDamageSourcePlayerId;
    }
    if (action === 'SURVEIL') {
      const top = this.interactionPreviewCards.filter((_, index) => this.interactionCardDestinations[index] === 'top');
      const graveyard = this.interactionPreviewCards.filter((_, index) => this.interactionCardDestinations[index] === 'graveyard');
      const keepOnTop = ids(top);
      const toGraveyard = ids(graveyard);
      if (!keepOnTop || !toGraveyard) {
        this.interactionError = 'Save the game before requesting an action.';
        return;
      }
      request.keepOnTop = keepOnTop;
      request.toGraveyard = toGraveyard;
    }
    if (action === 'EDIT_HAND') {
      const newHandIds = ids(this.handDraft);
      const newLibraryIds = ids(this.deckDraft);
      if (!newHandIds || !newLibraryIds) {
        this.interactionError = 'Save the game before requesting an action.';
        return;
      }
      request.newHandIds = newHandIds;
      request.newLibraryIds = newLibraryIds;
    }
    if (action === 'SEARCH_IN_DECK') {
      request.searchOptions = this.searchOptions();
    }
    this.submittingInteraction = true;
    this.interactionError = '';
    const snapshot = {
      life: player.lifePoints, poison: player.poisonCounters,
      commanderDamage: JSON.stringify(player.commanderDamageByPlayerId),
      library: [...player.deck], hand: [...player.hand], graveyard: [...player.graveyard]
    };
    this.playerControl.submitInteraction(request).subscribe({
      next: result => {
        this.submittingInteraction = false;
        if (this.loadedSlot !== request.slotKey) {return;}
        this.closeInteraction();
        if (result.status === 'PENDING') {
          this.gameStateStatus = action === 'SEARCH_IN_DECK'
            ? 'Search request sent for administrator approval.'
            : 'Action sent for administrator approval.';
        } else if (action === 'SEARCH_IN_DECK') {
          this.gameStateStatus = 'Search action sent to the player.';
        } else if (this.reconcileInteraction(player, request, result, snapshot)) {
          this.gameStateStatus = 'Action completed.';
          this.gameStateStatusSeverity = 'success';
        } else {
          this.serverStateChanged = true;
          this.gameStateStatus = 'Action completed. Reload the game to see the saved changes before saving.';
          this.gameStateError = 'The saved game changed. Reload it before making further changes or saving.';
        }

      },
      error: error => {
        this.submittingInteraction = false;
        this.interactionError = this.getRequestError(error, 'Could not submit the player action.');
        if (action === 'SHUFFLE') {this.gameStateError = this.interactionError;}
      }
    });
  }

  private searchOptions(): NonNullable<PlayerInteractionRequest['searchOptions']> {
    return {
      mode: this.searchMode,
      textFilter: this.searchMode === 'FILTERED' ? this.searchTextFilter.trim() : '',
      types: this.searchMode === 'FILTERED'
        ? this.searchTypesText.split(',').map(type => type.trim()).filter(Boolean) : [],
      searchFirstHalf: this.searchFirstHalf,
      destination: this.searchDestination,
      reveal: this.searchReveal,
      shuffle: this.searchShuffle,
      tapped: this.searchDestination === 'BATTLEFIELD' && this.searchTapped
    };
  }

  private sendSearch(player: Player): void {
    if (this.submittingInteraction) {return;}
    if (!this.scrySlotKey) {
      this.interactionError = 'Load a saved active game before starting a search.';
      return;
    }
    if (player.deck.some(card => card.gameInstanceId === null)) {
      this.interactionError = 'Save the game before requesting a search.';
      return;
    }
    if (this.getInteractionAmount(1, 999) === null) {return;}
    if (this.searchMode === 'FILTERED' && !this.searchTextFilter.trim()
        && !this.searchTypesText.split(',').some(type => type.trim())) {
      this.interactionError = 'Enter a card-text filter or at least one card type.';
      return;
    }
    if (this.playerControl.admin()) {
      const request = {
        slotKey: this.loadedSlot,
        gameVersion: this.gameStateVersion,
        seat: player.playerId,
        amount: this.interactionAmount,
        options: this.searchOptions(),
        libraryIds: player.deck.map(card => card.gameInstanceId)
          .filter((id): id is number => id !== null)
      };
      this.submittingInteraction = true;
      this.searchActions.startAdmin(request).subscribe({
        next: () => {
          this.submittingInteraction = false;
          if (this.loadedSlot === request.slotKey) {
            this.closeInteraction();
            this.gameStateStatus = 'Search action sent to the player.';
          }
        },
        error: error => {
          this.submittingInteraction = false;
          this.interactionError = this.getRequestError(error, 'Could not start the search action.');
        }
      });
      return;
    }
    const request = {
      slotKey: this.loadedSlot, gameVersion: this.gameStateVersion, seat: player.playerId,
      amount: this.interactionAmount, options: this.searchOptions(),
      libraryIds: player.deck.map(card => card.gameInstanceId).filter((id): id is number => id !== null)
    };
    this.submittingInteraction = true;
    this.searchActions.request(request).subscribe({
      next: () => {
        this.submittingInteraction = false;
        if (this.loadedSlot === request.slotKey) {
          this.closeInteraction();
          this.gameStateStatus = 'Search lease request sent to the administrator.';
        }
      },
      error: error => {
        this.submittingInteraction = false;
        this.interactionError = this.getRequestError(error, 'Could not request the search lease.');
      }
    });
  }

  private reconcileInteraction(player: Player, request: PlayerInteractionRequest, result: PlayerInteractionResult,
    before: { life: number; poison: number; commanderDamage: string; library: Card[]; hand: Card[]; graveyard: Card[] }): boolean {
    const state = result.playerState;
    if (!state || result.gameVersion === null || state.seat !== player.playerId
        || this.gameStateVersion !== request.gameVersion || !this.players.includes(player)) {return false;}
    const unchanged = (current: Card[], previous: Card[]) =>
      current.length === previous.length && current.every((card, i) => card === previous[i]);
    switch (request.action) {
    case 'SET_LIFE':
      if (player.lifePoints !== before.life) {return false;}
      player.lifePoints = state.life;
      break;
    case 'SET_POISON':
      if (player.poisonCounters !== before.poison) {return false;}
      player.poisonCounters = state.poison;
      break;
    case 'SET_COMMANDER_DAMAGE':
      if (JSON.stringify(player.commanderDamageByPlayerId) !== before.commanderDamage) {return false;}
      player.commanderDamageByPlayerId = state.commanderDamage;
      break;
    case 'SCRY':
      break;
    default: {
      if (!unchanged(player.deck, before.library) || !unchanged(player.hand, before.hand)
          || !unchanged(player.graveyard, before.graveyard)) {return false;}
      const all = [...player.deck, ...player.hand, ...player.graveyard];
      const cards = new Map(all.map(card => [card.gameInstanceId, card]));
      const ids = [...state.libraryIds, ...state.handIds, ...state.graveyardIds];
      if (cards.size !== all.length || ids.length !== all.length
          || new Set(ids).size !== ids.length || ids.some(id => !cards.has(id))) {return false;}
      player.deck = state.libraryIds.map(id => cards.get(id)!);
      player.hand = state.handIds.map(id => cards.get(id)!);
      player.graveyard = state.graveyardIds.map(id => cards.get(id)!);
    }
    }
    this.gameStateVersion = result.gameVersion;
    return true;
  }

  private getInteractionAmount(minimum: number, maximum: number): number | null {
    if (!Number.isInteger(this.interactionAmount) ||
        this.interactionAmount < minimum ||
        this.interactionAmount > maximum) {
      this.interactionError = `Enter a whole number between ${minimum} and ${maximum}.`;
      return null;
    }
    this.interactionError = '';
    return this.interactionAmount;
  }

  private applyTopCardAction(player: Player, action: 'scry' | 'surveil'): boolean {
    const maximum = player.deck.length;
    if (maximum === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }
    const amount = this.getInteractionAmount(1, maximum);
    if (amount === null) {
      return false;
    }

    const inspectedCards = player.deck.splice(0, Math.min(amount, this.interactionPreviewCards.length));
    if (inspectedCards.length === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }

    const cardsToKeepOnTop: Card[] = [];
    const cardsToPutOnBottom: Card[] = [];
    const cardsToPutInGraveyard: Card[] = [];
    inspectedCards.forEach((card, index) => {
      const destination = this.interactionCardDestinations[index] ?? 'top';
      if (destination === 'bottom') {
        cardsToPutOnBottom.push(card);
      } else if (destination === 'graveyard' && action === 'surveil') {
        cardsToPutInGraveyard.push(card);
      } else {
        cardsToKeepOnTop.push(card);
      }
    });

    player.deck = [...cardsToKeepOnTop, ...player.deck, ...cardsToPutOnBottom];
    player.graveyard.push(...cardsToPutInGraveyard);
    return true;
  }

  drawCard(playerId: number) {
    console.log(`Drawing card for player ${playerId}`);
  }

  playCard(playerId: number) {
    console.log(`Playing card for player ${playerId}`);
  }

  nextTurn() {
    if (this.serverStateChanged || this.players.length !== this.gameRules.playerCount || this.isSavingGame) {
      return;
    }
    const activeSlot = this.saveSlots.find(slot =>
      slot.slotKey === this.loadedSlot && slot.activeGame && !slot.defaultTemplate);
    if (activeSlot && this.currentPhase !== Phase.CLEANUP) {
      this.setPhase(Phase.CLEANUP);
      return;
    }
    const previousTurn = this.turnNumber;
    const previousPlayer = this.currentPlayer;
    const previousPhase = this.currentPhase;
    const battlefield = this.players.find(player => player.playerId === this.currentPlayer)?.battlefield ?? [];
    const sickness = battlefield.map(card => card.summoningSick);
    let addedCrystal: Card | null = null;
    this.turnNumber++;
    battlefield.forEach(card => {
      card.summoningSick = false;
    });
    this.currentPlayer = (this.currentPlayer % this.players.length) + 1;
    if (this.gameRules.manaRule === 'HEARTSTONE') {
      const crystal = new Card(
        'ManaCrystal',
        'Tap for 1 mana of any colour.',
        '',
        ['Land']
      );
      crystal.isToken = false;
      crystal.tapped = false;
      this.players.find(player => player.playerId === this.currentPlayer)?.lands.push(crystal);
      addedCrystal = crystal;
    }
    this.currentPhase = Phase.UPKEEP;
    this.refreshPlayableCardHints();
    if (!activeSlot) {
      this.saveLatest();
      return;
    }
    this.isSavingGame = true;
    this.gameStateApi.save(this.loadedSlot, {
      slotKey: this.loadedSlot,
      interactionKey: this.interactionKey,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    }).subscribe({
      next: saved => {
        this.applyGameState(this.gameStateApi.hydrate(saved));
        this.isSavingGame = false;
        if (this.loadedSlot !== 'last_saved') {
          this.saveLatest();
        }
      },
      error: error => {
        this.turnNumber = previousTurn;
        this.currentPlayer = previousPlayer;
        this.currentPhase = previousPhase;
        battlefield.forEach((card, index) => card.summoningSick = sickness[index]);
        if (addedCrystal) {
          const owner = this.players.find(player => player.lands.includes(addedCrystal!));
          if (owner) {
            owner.lands = owner.lands.filter(card => card !== addedCrystal);
          }
        }
        this.isSavingGame = false;
        this.gameStateError = this.getRequestError(error, 'Could not end the turn. Reload the game if it changed.');
        this.refreshPlayableCardHints();
      }
    });
  }

  private saveLatest(): void {
    this.gameStateApi.saveLatest({
      slotKey: this.loadedSlot,
      interactionKey: this.interactionKey,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    }).subscribe({
      next: () => this.gameStateStatus = 'Latest game state saved.',
      error: error => this.gameStateError = this.getRequestError(error, 'Could not save the latest game state.')
    });
  }

  setPhase(phase: Phase) {
    if (this.serverStateChanged || this.isSavingGame || this.isLoadingGame || phase === this.currentPhase) {return;}
    const previousPhase = this.currentPhase;
    const previousCards = (this.players.find(player => player.playerId === this.currentPlayer)?.battlefield ?? [])
      .map(card => ({ card, tapped: card.tapped, counters: card.counters.map(counter =>
        new Counter(counter.getType(), counter.getAmount(), counter.getName())) }));
    this.currentPhase = phase;
    if (phase === Phase.UPKEEP) {
      this.players.find(player => player.playerId === this.currentPlayer)?.battlefield.forEach(card => {
        if (card.tapped) {
          if(card.counters.some(counter => counter.getType() === CounterType.STUN)) {
            card.reduceCounterAmount(CounterType.STUN, 1);
          }else {
            card.tapped = false;
          }
        }
        if(card.getTypes().includes('Saga')) {
          card.addCounter(new Counter(CounterType.SAGA, 1, 'Saga Counter'));
        }
      });
    }
    if (!this.saveSlots.some(slot => slot.slotKey === this.loadedSlot && slot.activeGame && !slot.defaultTemplate)) {
      return;
    }
    this.isSavingGame = true;
    this.gameStateError = '';
    this.gameStateApi.save(this.loadedSlot, {
      slotKey: this.loadedSlot, interactionKey: this.interactionKey, turnNumber: this.turnNumber,
      currentPhase: phase, currentPlayer: this.currentPlayer, version: this.gameStateVersion,
      players: this.players, rules: this.gameRules
    }).subscribe({
      next: saved => {
        this.applyGameState(this.gameStateApi.hydrate(saved));
        this.isSavingGame = false;
        this.gameStateStatus = phase === Phase.CLEANUP
          ? 'Cleanup entered. Resolve any required discard, then select Next Turn again.' : 'Phase saved.';
      },
      error: error => {
        this.currentPhase = previousPhase;
        previousCards.forEach(previous => {
          previous.card.tapped = previous.tapped;
          previous.card.counters = previous.counters;
        });
        this.isSavingGame = false;
        this.gameStateError = this.getRequestError(error, 'Could not change phase.');
      }
    });
  }
}
