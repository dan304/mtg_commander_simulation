import { EMPTY, map, of, Subject, throwError } from 'rxjs';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Player } from '../../entities/Player';
import { Card } from '../../entities/Card';
import { CounterType } from '../../entities/CounterType';
import { CardDetailViewerComponent } from '../shared/card-detail-viewer/card-detail-viewer.component';
import { Phase } from '../../entities/Phase';
import { GameStateApiService, GameStateDto, LoadedGameState } from '../../services/GameStateApiService';
import { SharedService } from '../shared.service';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { GamePageComponent } from './game-page.component';
import { GameMenuService } from '../game-menu.service';
import { DisplayPreferencesService } from '../display-preferences.service';
import { PlayerControlService } from '../../services/PlayerControlService';
import { ActiveSessionService, ActiveSessionState } from '../../services/ActiveSessionService';
import { GamePageModule } from './game-page.module';
import { DiscardDecisionApiService } from '../../services/DiscardDecisionApiService';
import { AdminAuthService } from '../../services/AdminAuthService';

describe('GamePageComponent game loading', () => {
  const slots = [
    { id: 1, slotKey: 'old', sessionTitle: null, defaultTemplate: false, activeGame: false },
    { id: 2, slotKey: 'template-x', sessionTitle: null, defaultTemplate: true, activeGame: false }
  ];
  let api: jasmine.SpyObj<GameStateApiService>;
  let shared: jasmine.SpyObj<SharedService>;
  let adminApi: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let component: GamePageComponent;
  let control: jasmine.SpyObj<PlayerControlService>;
  let sessionChanges: Subject<ActiveSessionState>;

  beforeEach(() => {
    api = jasmine.createSpyObj('GameStateApiService', [
      'load', 'hydrate', 'save', 'saveLatest', 'getPlannedPlay', 'getPlayableCardIndices',
      'getPlayableCardHints', 'pendingCommanderReturns', 'activeState', 'castCommander', 'removeCommander', 'chooseCommanderReturn'
    ]);
    api.getPlannedPlay.and.returnValue(of(null));
    api.getPlayableCardIndices.and.returnValue(of([]));
    api.getPlayableCardHints.and.callFake(state => api.getPlayableCardIndices(state).pipe(map(handIndexes => ({
      handIndexes, commanderPlayable: false, commanderInstanceId: null, commanderSourceZone: null
    }))));
    api.pendingCommanderReturns.and.returnValue(of([]));
    shared = jasmine.createSpyObj('SharedService', ['getSaveSlots']);
    shared.getSaveSlots.and.returnValue(of(slots));
    adminApi = jasmine.createSpyObj('ActiveGameAdministrationApiService', ['deleteAllQueueItems']);
    adminApi.deleteAllQueueItems.and.returnValue(of(undefined));
    control = jasmine.createSpyObj('PlayerControlService', [
      'canUseSeat', 'needsPlayerWorkflow', 'submitInteraction', 'isControlled'
    ]);
    control.canUseSeat.and.returnValue(true);
    control.needsPlayerWorkflow.and.returnValue(false);
    control.isControlled.and.returnValue(false);
    api.load.and.callFake(slot => of({ slotKey: slot } as GameStateDto));
    api.hydrate.and.callFake(dto => ({
      slotKey: dto.slotKey, turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1,
      players: [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id))
    } as LoadedGameState));
    const preferences = jasmine.createSpyObj<DisplayPreferencesService>('DisplayPreferencesService',
      { read: { darkMode: false, cardArtSide: null, adminControlledSeats: null }, setCardArtSide: undefined });
    sessionChanges = new Subject<ActiveSessionState>();
    component = new GamePageComponent(api, shared, new GameMenuService(preferences), adminApi, control,
      { changes: sessionChanges } as ActiveSessionService);
  });

  afterEach(() => component.ngOnDestroy());

  it('keeps the selected card side when the game page initializes', () => {
    component.gameMenu.toggleCardArtSide();
    component.ngOnInit();
    expect(component.gameMenu.cardArtSide()).toBeTrue();
  });

  it('submits a controlled player draw without mutating the hand before approval', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Top', '', '', []);
    card.gameInstanceId = 11;
    player.deck = [card];
    component.players = [player];
    control.needsPlayerWorkflow.and.returnValue(true);
    control.submitInteraction.and.returnValue(of({ status: 'PENDING', decisionId: 7, gameVersion: null, playerState: null }));

    component.openInteraction(player, 'draw');
    component.interactionAmount = 1;
    component.applyInteraction();

    expect(control.submitInteraction).toHaveBeenCalledWith(jasmine.objectContaining({
      seat: 1, action: 'DRAW', amount: 1, slotKey: 'old', libraryIds: [11], handIds: []
    }));
    expect(player.deck).toEqual([card]);
    expect(player.hand).toEqual([]);
    expect(component.gameStateStatus).toContain('approval');
  });

  it('does not open another seat interaction for an authenticated player', () => {
    control.canUseSeat.and.returnValue(false);
    component.openInteraction(new Player('Opponent', 2), 'life');
    expect(component.activeInteraction).toBeNull();
  });

  it('keeps hand-editor changes in a draft until the player action is approved', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    const player = new Player('Human', 1);
    const card = new Card('Hand card', '', '', []);
    card.gameInstanceId = 12;
    player.hand = [card];
    component.players = [player];
    control.needsPlayerWorkflow.and.returnValue(true);
    control.submitInteraction.and.returnValue(of({ status: 'PENDING', decisionId: 8, gameVersion: null, playerState: null }));
    component.openInteraction(player, 'hand');
    component.moveHandCardToDeck(player, card);
    expect(player.hand).toEqual([card]);
    expect(player.deck).toEqual([]);
    component.applyInteraction();
    expect(control.submitInteraction).toHaveBeenCalledWith(jasmine.objectContaining({
      action: 'EDIT_HAND', handIds: [12], newHandIds: [], newLibraryIds: [12]
    }));
  });

  it('applies an immediately completed draw without overwriting other board edits', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Top', '', '', []);
    card.gameInstanceId = 11;
    player.deck = [card];
    player.lifePoints = 35;
    component.players = [player];
    control.needsPlayerWorkflow.and.returnValue(true);
    control.submitInteraction.and.returnValue(of({
      status: 'COMPLETED', decisionId: 7, gameVersion: 3,
      playerState: { seat: 1, life: 40, poison: 0, commanderDamage: {}, libraryIds: [], handIds: [11], graveyardIds: [] }
    }));
    component.openInteraction(player, 'draw');
    component.interactionAmount = 1;
    component.applyInteraction();
    expect(player.deck).toEqual([]);
    expect(player.hand).toEqual([card]);
    expect(player.lifePoints).toBe(35);
    expect(component.gameStateVersion).toBe(3);
    expect(component.serverStateChanged).toBeFalse();
  });

  it('requires reload rather than overwrite an in-flight local card edit', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Top', '', '', []);
    card.gameInstanceId = 11;
    player.deck = [card];
    component.players = [player];
    const response = new Subject<import('../../services/PlayerControlService').PlayerInteractionResult>();
    control.needsPlayerWorkflow.and.returnValue(true);
    control.submitInteraction.and.returnValue(response);
    component.openInteraction(player, 'draw');
    component.applyInteraction();
    player.deck = [];
    response.next({ status: 'COMPLETED', decisionId: 7, gameVersion: 3,
      playerState: { seat: 1, life: 40, poison: 0, commanderDamage: {}, libraryIds: [], handIds: [11], graveyardIds: [] } });
    expect(component.serverStateChanged).toBeTrue();
    expect(component.gameStateVersion).toBe(2);
  });

  it('updates the scry library without accepting an unrelated newer game version', () => {
    component.loadedSlot = 'old';
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const first = new Card('First', '', '', []);
    const second = new Card('Second', '', '', []);
    first.gameInstanceId = 11;
    second.gameInstanceId = 12;
    player.deck = [first, second];
    component.players = [player];

    component.onScryCompleted({
      slotKey: 'old', seat: 1, previousGameVersion: 3, gameVersion: 4, libraryIds: [12, 11]
    });

    expect(player.deck).toEqual([first, second]);
    expect(component.gameStateVersion).toBe(2);
    expect(component.serverStateChanged).toBeTrue();
    expect(component.gameStateError).toContain('changed elsewhere');
  });

  it('marks only backend-selected cards for the current human player', fakeAsync(() => {
    component.loadedSlot = 'old';
    const human = new Player('Human', 1);
    const eligible = new Card('Phyrexian spell', '', '{W/P}', ['Instant']);
    const ineligible = new Card('Other spell', '', '{3}', ['Sorcery']);
    human.hand = [eligible, ineligible];
    component.players = [human];
    component.currentPlayer = 1;
    api.getPlayableCardIndices.and.returnValue(of([0]));

    component.onPlayerStateChanged();
    tick(100);

    expect(api.getPlayableCardIndices).toHaveBeenCalled();
    expect(component.payLifePlayableCards).toEqual([eligible]);
  }));

  it("does not request card hints during an AI player's turn", fakeAsync(() => {
    component.loadedSlot = 'old';
    const ai = new Player('AI', 2);
    ai.humanPlayer = false;
    component.players = [ai];
    component.currentPlayer = 2;

    component.onPlayerStateChanged();
    tick(100);

    expect(api.getPlayableCardIndices).not.toHaveBeenCalled();
    expect(component.payLifePlayableCards).toEqual([]);
  }));

  it('loads the template first, then loads the selected session before allowing saves', () => {
    component.ngOnInit();
    expect(api.load).toHaveBeenCalledOnceWith('template-x');
    expect(component.canSaveGame).toBeFalse();
    component.saveSlot = 'old';
    expect(component.canSaveGame).toBeFalse();
    component.loadGame();
    expect(api.load).toHaveBeenCalledWith('old');
    expect(component.loadedSlot).toBe('old');
    expect(component.canSaveGame).toBeTrue();
  });

  it('resumes the active saved game on initialization', () => {
    shared.getSaveSlots.and.returnValue(of(slots.map(slot => ({
      ...slot,
      activeGame: slot.slotKey === 'old'
    }))));

    component.ngOnInit();

    expect(api.load).toHaveBeenCalledOnceWith('old');
    expect(component.saveSlot).toBe('old');
    expect(component.loadedSlot).toBe('old');
  });

  it('starts an unsaved fresh game from the template after an in-progress load', () => {
    const loading = new Subject<GameStateDto>();
    api.load.and.returnValues(loading, of({ slotKey: 'template-x' } as GameStateDto));
    api.hydrate.and.callFake(dto => ({
      slotKey: dto.slotKey, turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1,
      players: [1, 2, 3, 4].map(id => {
        const player = new Player(`Player ${id}`, id);
        player.deck = Array.from({ length: 3 }, (_, index) => new Card(`Deck card ${index}`, '', '', []));
        player.hand = Array.from({ length: 7 }, (_, index) => new Card(`Hand card ${index}`, '', '', []));
        return player;
      })
    } as LoadedGameState));
    component.ngOnInit();
    component.gameMenu.freshGameRequested.next();
    expect(api.load).toHaveBeenCalledTimes(1);
    loading.next({ slotKey: 'old' } as GameStateDto);
    expect(api.load.calls.mostRecent().args[0]).toBe('template-x');
    expect(component.saveSlot).toBe('__new_save__');
    expect(component.canSaveGame).toBeTrue();
    expect(component.players.every(player => player.lifePoints === 40 && player.hand.length === 7 && player.deck.length === 3)).toBeTrue();
    expect(component.gameRules.gameMode).toBe('COMMANDER');
    expect(api.save).not.toHaveBeenCalled();
    component.ngOnDestroy();
  });

  it('keeps the existing game and reports incomplete decks when starting fresh', () => {
    component.ngOnInit();
    const originalPlayers = component.players;
    api.hydrate.and.callFake(dto => ({
      slotKey: dto.slotKey, turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1,
      players: [1, 2, 3, 4].map(id => {
        const player = new Player(`Player ${id}`, id);
        player.deck = [new Card('Card', '', '', [])];
        return player;
      })
    } as LoadedGameState));
    component.gameMenu.freshGameRequested.next();
    expect(component.players).toBe(originalPlayers);
    expect(component.gameStateError).toContain('seven-card hand');
    expect(component.saveSlot).toBe('template-x');
    component.ngOnDestroy();
  });

  it('allows unassigned seats in a fresh game', () => {
    component.ngOnInit();
    component.gameMenu.freshGameRequested.next();
    expect(component.saveSlot).toBe('__new_save__');
    expect(component.gameStateError).toBe('');
    component.ngOnDestroy();
  });

  it('reports load failures without making the selected slot saveable', () => {
    component.ngOnInit();
    component.saveSlot = 'old';
    api.load.and.returnValue(throwError(() => new Error('Load failed')));
    component.loadGame();
    expect(component.gameStateError).toBe('Load failed');
    expect(component.loadedSlot).toBe('template-x');
    expect(component.canSaveGame).toBeFalse();
  });

  it('does not advance an active game if saving the turn conflicts with an AI change', () => {
    component.ngOnInit();
    component.players = [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id));
    const creature = new Card('Creature', '', '', ['Creature']);
    creature.summoningSick = true;
    component.players[0].battlefield = [creature];
    component.loadedSlot = 'old';
    component.saveSlots = slots.map(slot => ({ ...slot, activeGame: slot.slotKey === 'old' }));
    component.currentPhase = Phase.CLEANUP;
    api.save.and.returnValue(throwError(() => new Error('Reload the changed game')));

    component.nextTurn();

    expect(api.save.calls.mostRecent().args[1].turnNumber).toBe(2);
    expect(component.turnNumber).toBe(1);
    expect(component.currentPlayer).toBe(1);
    expect(creature.summoningSick).toBeTrue();
    expect(component.gameStateError).toContain('Reload');
  });

  it('saves the active game at the first turn transition before saving Latest', () => {
    component.ngOnInit();
    component.players = [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id));
    component.loadedSlot = 'old';
    component.saveSlots = slots.map(slot => ({ ...slot, activeGame: slot.slotKey === 'old' }));
    component.currentPhase = Phase.CLEANUP;
    const saved = { slotKey: 'old' } as GameStateDto;
    api.save.and.returnValue(of(saved));
    api.hydrate.and.returnValue({
      slotKey: 'old', turnNumber: 2, currentPhase: Phase.UPKEEP, currentPlayer: 2,
      version: 2, players: component.players
    } as LoadedGameState);
    api.saveLatest.and.returnValue(of(saved));

    component.nextTurn();

    expect(api.save.calls.mostRecent().args[1].turnNumber).toBe(2);
    expect(component.turnNumber).toBe(2);
    expect(api.saveLatest.calls.mostRecent().args[0].version).toBe(2);
  });

  it('enters and persists cleanup before an active game advances its turn', () => {
    component.ngOnInit();
    component.loadedSlot = 'old';
    component.saveSlots = slots.map(slot => ({ ...slot, activeGame: slot.slotKey === 'old' }));
    api.save.and.returnValue(of({ slotKey: 'old' } as GameStateDto));
    api.hydrate.and.returnValue({
      slotKey: 'old', turnNumber: 1, currentPhase: Phase.CLEANUP, currentPlayer: 1,
      version: 2, players: component.players
    } as LoadedGameState);
    component.nextTurn();
    expect(api.save.calls.mostRecent().args[1].currentPhase).toBe(Phase.CLEANUP);
    expect(api.save.calls.mostRecent().args[1].turnNumber).toBe(1);
    expect(component.currentPhase).toBe(Phase.CLEANUP);
    expect(api.saveLatest).not.toHaveBeenCalled();
  });

  it('immediately removes interactions and blocks stale same-slot saves after a session event', () => {
    api.hydrate.and.returnValue({
      slotKey: 'old', interactionKey: '1:1', turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1,
      version: 1, players: [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id))
    } as LoadedGameState);
    component.ngOnInit();
    component.saveSlot = 'old';
    const card = new Card('Commander', '', '', ['Creature']);
    component.startCardDrag({ playerId: 1, area: 'hand', card });
    sessionChanges.next({ slotKey: 'old', interactionKey: '1:2', connected: true });
    expect(component.interactionsAvailable).toBeFalse();
    expect(component.serverStateChanged).toBeTrue();
    expect(component.canSaveGame).toBeFalse();
    expect(component.gameStateError).toContain('active game changed');
    component.saveGame();
    expect(api.save).not.toHaveBeenCalled();
    api.hydrate.and.returnValue({
      slotKey: 'old', interactionKey: '1:2', turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1,
      version: 1, players: component.players
    } as LoadedGameState);
    component.loadGame();
    expect(component.interactionsAvailable).toBeTrue();
    expect(component.serverStateChanged).toBeFalse();
  });

  it('keeps each player row width while placing a one-card Command Zone alongside the hand', fakeAsync(() => {
    TestBed.configureTestingModule({
      imports: [GamePageModule],
      providers: [
        provideHttpClient(), provideHttpClientTesting(),
        { provide: GameStateApiService, useValue: api }, { provide: SharedService, useValue: shared },
        { provide: GameMenuService, useValue: component.gameMenu },
        { provide: ActiveGameAdministrationApiService, useValue: adminApi },
        { provide: PlayerControlService, useValue: control },
        { provide: ActiveSessionService, useValue: { changes: sessionChanges } },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: false, isAdminAuthenticated$: of(false) } },
        { provide: DiscardDecisionApiService, useValue: { pending: () => of([]) } }
      ]
    });
    const fixture = TestBed.createComponent(GamePageComponent);
    fixture.nativeElement.style.width = '1200px';
    fixture.detectChanges();
    tick(0);
    fixture.componentInstance.players.forEach(player => {
      const commander = new Card(`Commander ${player.playerId}`, '', '', ['Creature']);
      commander.isCommander = true;
      player.commander = commander;
      player.commandZone = [commander];
    });
    fixture.detectChanges();
    const rows = fixture.nativeElement.querySelectorAll('.hand-command-row') as NodeListOf<HTMLElement>;
    expect(rows.length).toBe(4);
    for (const row of rows) {
      const hand = row.querySelector<HTMLElement>('.hand-area')!;
      const command = row.querySelector<HTMLElement>('.command-zone-area')!;
      expect(command.getBoundingClientRect().width).toBeCloseTo(166, 1);
      expect(hand.getBoundingClientRect().width).toBeGreaterThan(command.getBoundingClientRect().width);
      expect(hand.getBoundingClientRect().width + command.getBoundingClientRect().width + 8)
        .toBeCloseTo(row.getBoundingClientRect().width, 1);
      expect(command.querySelector('.card-search')).toBeNull();
      expect(command.querySelector('.play-card-button')).toBeNull();
      expect(command.textContent).toContain('Command Zone');
      const strip = command.querySelector<HTMLElement>('.card-strip')!;
      expect(command.querySelector('app-card-box')).not.toBeNull();
      expect(strip.scrollWidth).toBeLessThanOrEqual(strip.clientWidth + 1);
    }
    fixture.nativeElement.style.width = '360px';
    fixture.detectChanges();
    for (const row of rows) {
      const hand = row.querySelector<HTMLElement>('.hand-area')!;
      const command = row.querySelector<HTMLElement>('.command-zone-area')!;
      expect(hand.getBoundingClientRect().width + command.getBoundingClientRect().width + 8)
        .toBeLessThanOrEqual(row.getBoundingClientRect().width + 1);
    }
    fixture.destroy();
  }));

  it('casts the commander through saved backend state and rejects direct commander returns and other cards in that zone', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component['interactionKey'] = '1:0';
    const player = new Player('Player', 1);
    const commander = new Card('Commander', '', '', ['Creature']);
    commander.isCommander = true;
    commander.inCommanderZone = true;
    commander.gameInstanceId = 10;
    player.commander = commander;
    player.commandZone = [commander];
    component.players = [player];
    const persisted = { slotKey: 'old', interactionKey: '1:0' } as GameStateDto;
    api.save.and.returnValue(of(persisted));
    api.castCommander.and.returnValue(of({ status: 'COMPLETED' }));
    api.activeState.and.returnValue(of(persisted));
    let hydrations = 0;
    api.hydrate.and.callFake(() => {
      hydrations++;
      if (hydrations === 2) {
        player.commandZone = [];
        player.battlefield = [commander];
        commander.inCommanderZone = false;
        commander.summoningSick = true;
      }
      return { slotKey: 'old', interactionKey: '1:0', turnNumber: 1, currentPhase: Phase.UPKEEP,
        currentPlayer: 1, version: hydrations, players: [player], rules: component.gameRules };
    });
    component.startCardDrag({ playerId: 1, area: 'commandZone', card: commander });
    component.dropCardOnArea({ playerId: 1, area: 'battlefield' });
    expect(player.commandZone).toEqual([]);
    expect(player.battlefield).toEqual([commander]);
    expect(commander.inCommanderZone).toBeFalse();
    expect(commander.summoningSick).toBeTrue();
    expect(commander.commanderManaTax).toBe(0);
    expect(api.castCommander).toHaveBeenCalledWith(jasmine.objectContaining({ version: 1 }), 1, 10);
    expect(api.load).not.toHaveBeenCalled();
    const other = new Card('Other', '', '', ['Creature']);
    player.hand = [other];
    component.startCardDrag({ playerId: 1, area: 'hand', card: other });
    component.dropCardOnArea({ playerId: 1, area: 'commandZone' });
    expect(player.hand).toEqual([other]);
    expect(player.commandZone).toEqual([]);
    component.startCardDrag({ playerId: 1, area: 'battlefield', card: commander });
    component.dropCardOnArea({ playerId: 1, area: 'commandZone' });
    expect(player.commandZone).toEqual([]);
    expect(commander.inCommanderZone).toBeFalse();
    expect(commander.commanderManaTax).toBe(0);
    expect(component.cardMoveError).toContain('pending Yes/No');
  });

  it('hides commander choices without answering and sends an explicit No only when clicked', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component['interactionKey'] = '1:0';
    const choice = { id: 7, slotKey: 'old', seat: 1, commanderId: 10, name: 'Leader',
      destinationZone: 'GRAVEYARD', commanderTax: 2, version: 1, state: 'PENDING' };
    component.commanderReturns = [choice];
    component.openCommanderChoice(choice);
    component.closeCommanderChoice();
    expect(api.chooseCommanderReturn).not.toHaveBeenCalled();
    expect(component.commanderReturns).toEqual([choice]);
    component.openCommanderChoice(choice);
    const dto = { slotKey: 'old', interactionKey: '1:0' } as GameStateDto;
    api.save.and.returnValue(of(dto));
    api.hydrate.and.returnValue({ slotKey: 'old', interactionKey: '1:0', turnNumber: 1,
      currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 2, players: [], rules: component.gameRules });
    api.chooseCommanderReturn.and.returnValue(of({}));
    api.activeState.and.returnValue(of(dto));
    component.answerCommanderChoice(false);
    expect(api.chooseCommanderReturn).toHaveBeenCalledWith(choice, false, '1:0');
    expect(component.commanderChoice).toBeNull();
  });

  it('refreshes same-session changes without activating a slot and preserves unsaved boards', () => {
    component.ngOnInit();
    component.saveSlot = 'old';
    api.load.and.returnValue(of({ slotKey: 'old', interactionKey: '1:0' } as GameStateDto));
    api.hydrate.and.returnValue({ slotKey: 'old', interactionKey: '1:0', turnNumber: 1,
      currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1, players: [new Player('Player', 1)], rules: component.gameRules });
    component.loadGame();
    api.activeState.and.returnValue(of({ slotKey: 'old', interactionKey: '1:0' } as GameStateDto));
    sessionChanges.next({ slotKey: 'old', interactionKey: '1:0', connected: true, gameVersion: 2 });
    expect(api.activeState).toHaveBeenCalledWith('1:0');
    component.players[0].lifePoints = 39;
    api.activeState.calls.reset();
    sessionChanges.next({ slotKey: 'old', interactionKey: '1:0', connected: true, gameVersion: 3 });
    expect(api.activeState).not.toHaveBeenCalled();
    expect(component.players[0].lifePoints).toBe(39);
    expect(component.serverStateChanged).toBeTrue();
  });

  it('consumes zone-aware hints and displays base and tax-adjusted commander costs separately', fakeAsync(() => {
    component.loadedSlot = 'old';
    const player = new Player('Human', 1);
    player.humanPlayer = true;
    const commander = new Card('Leader', '', '{2}{U}', ['Creature']);
    commander.isCommander = true;
    commander.commanderManaTax = 2;
    player.commander = commander;
    player.commandZone = [commander];
    component.players = [player];
    component.currentPlayer = 1;
    api.getPlayableCardHints.and.returnValue(of({
      handIndexes: [], commanderPlayable: true, commanderInstanceId: 10, commanderSourceZone: 'COMMAND_ZONE'
    }));
    component.onPlayerStateChanged();
    tick(150);
    expect(component.commanderPlayable).toBeTrue();
    expect(component.getCommanderTooltip(commander)).toContain('Effective mana cost: {4}{U}');
    expect(commander.getManaCost()).toBe('{2}{U}');
    commander.commanderManaTax = 4;
    expect(component.getCommanderTooltip(commander)).toContain('Effective mana cost: {6}{U}');
    expect(component.getCommanderTooltip(commander)).toContain('Effective mana cost: {6}{U}');
    expect(commander.getManaCost()).toBe('{2}{U}');
    commander.isCommander = false;
    expect(component.getCommanderTooltip(commander)).toContain('Effective mana cost: {2}{U}');
    expect(component.getCommanderTooltip(commander)).toContain('Commander mana tax: 0');
    expect(commander.getManaCost()).toBe('{2}{U}');
  }));

  it('clears commander dialogs immediately when the active session changes', () => {
    component.ngOnInit();
    component['interactionKey'] = '1:0';
    component.commanderChoice = { id: 7, slotKey: 'old', seat: 1, commanderId: 10, name: 'Leader',
      destinationZone: 'GRAVEYARD', commanderTax: 2, version: 1, state: 'PENDING' };
    component.commanderReturns = [component.commanderChoice];
    sessionChanges.next({ slotKey: 'new', interactionKey: '2:0', connected: true });
    expect(component.commanderChoice).toBeNull();
    expect(component.commanderReturns).toEqual([]);
    expect(api.chooseCommanderReturn).not.toHaveBeenCalled();
  });

  it('splits, taps and removes unsaved token instances without reloading the game', () => {
    const player = new Player('Player', 1);
    const tokens = Array.from({ length: 5 }, () => {
      const card = new Card('Knight', '', '', ['Creature', 'Knight'], 2, 2);
      card.isToken = true;
      return card;
    });
    player.battlefield = tokens.slice();
    component.players = [player];
    component.selectCard(tokens[0], player.name);
    const detail = new CardDetailViewerComponent();
    detail.card = tokens[0];
    detail.selectedBattlefield = player.battlefield;
    detail.tokenStackAction.subscribe(event => component.onTokenStackAction(event));
    detail.counterStackQuantity = 3;
    detail.counterAmount = 2;
    detail.addCounter();
    expect(tokens.map(card => card.counters[0]?.getAmount() ?? 0)).toEqual([2, 2, 2, 0, 0]);
    expect(detail.stackCount).toBe(3);
    detail.stackQuantity = 2;
    detail.actOnTokenStack('TAP');
    expect(tokens.map(card => card.tapped)).toEqual([true, true, false, false, false]);
    expect(detail.stackCount).toBe(2);
    detail.stackQuantity = 1;
    detail.actOnTokenStack('REMOVE');
    expect(player.battlefield.length).toBe(4);
    expect(player.battlefield.includes(tokens[0])).toBeFalse();
    expect(api.load).not.toHaveBeenCalled();
    expect(tokens[1].counters[0].getType()).toBe(CounterType.PLUS_ONE_PLUS_ONE);
  });

  it('removes the entire dragged stack into each non-battlefield zone and keeps other cards', () => {
    for (const target of ['hand', 'graveyard', 'exiled'] as const) {
      const player = new Player('Player', 1);
      const other = new Player('Other', 2);
      const token = () => {
        const card = new Card('Spirit', 'Flying', '', ['Creature', 'Spirit'], 1, 1);
        card.isToken = true;
        return card;
      };
      const stack = [token(), token(), token()];
      const different = token();
      different.temporaryToken = true;
      const opponentToken = token();
      player.battlefield = [...stack, different];
      other.battlefield = [opponentToken];
      component.players = [player, other];
      component.onCardPlayed('battlefield');
      component.selectCard(stack[0], player.name);
      component.startCardDrag({ card: stack[0], playerId: 1, area: 'battlefield' });
      component.dropCardOnArea({ playerId: 1, area: target });
      expect(player.battlefield).toEqual([different]);
      expect(player[target].length).toBe(0);
      expect(other.battlefield).toEqual([opponentToken]);
      expect(component.selectedCard).toBeNull();
      expect(component.battlefieldCards).toEqual([different, opponentToken]);
    }
  });

  it('removes an attached single token without clearing an unrelated selection, and saves the removal', () => {
    const players = [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id));
    const token = new Card('Token', '', '', ['Creature']);
    token.isToken = true;
    const host = new Card('Host', '', '', ['Creature']);
    host.attached.push(token);
    players[0].battlefield = [token, host];
    component.players = players;
    component.onCardPlayed('battlefield');
    component.selectCard(host, players[0].name);
    component.startCardDrag({ card: token, playerId: 1, area: 'battlefield' });
    component.dropCardOnArea({ playerId: 1, area: 'graveyard' });
    expect(players[0].battlefield).toEqual([host]);
    expect(host.attached).toEqual([]);
    expect(component.selectedCard).toBe(host);
    component.saveSlots = slots;
    component.saveSlot = 'old';
    component.loadedSlot = 'old';
    api.save.and.returnValue(EMPTY);
    component.saveGame();
    const savedState = api.save.calls.mostRecent().args[1];
    expect(savedState.players[0].battlefield.includes(token)).toBeFalse();
    expect(savedState.players[0].graveyard.includes(token)).toBeFalse();
  });

  it('confirms cross-player drops before removing tokens, but moves ordinary cards normally', () => {
    const player = new Player('Player', 1), other = new Player('Other', 2);
    const token = new Card('Token', '', '', ['Creature']);
    token.isToken = true;
    const ordinary = new Card('Ordinary', '', '', ['Creature']);
    player.battlefield = [token, ordinary];
    component.players = [player, other];
    component.onCardPlayed('battlefield');
    component.startCardDrag({ card: token, playerId: 1, area: 'battlefield' });
    component.dropCardOnArea({ playerId: 2, area: 'hand' });
    expect(player.battlefield.includes(token)).toBeTrue();
    expect(component.cardMoveConfirmationText).toContain('Remove');
    component.confirmCardMove();
    expect(player.battlefield.includes(token)).toBeFalse();
    expect(other.hand.length).toBe(0);
    component.startCardDrag({ card: ordinary, playerId: 1, area: 'battlefield' });
    component.dropCardOnArea({ playerId: 1, area: 'graveyard' });
    expect(player.graveyard).toEqual([ordinary]);
  });

  it('destroys or exiles only the selected quantity of a token stack', () => {
    for (const action of ['DESTROY', 'EXILE'] as const) {
      const player = new Player('Player', 1);
      const tokens = Array.from({ length: 3 }, () => {
        const card = new Card('Token', '', '', ['Creature']);
        card.isToken = true;
        return card;
      });
      player.battlefield = tokens.slice();
      component.players = [player];
      component.onCardPlayed('battlefield');
      component.selectCard(tokens[0], player.name);
      component.onTokenStackAction({ source: tokens[0], quantity: 2, action });
      expect(player.battlefield).toEqual([tokens[2]]);
      expect(player.graveyard.length).toBe(0);
      expect(player.exiled.length).toBe(0);
    }
  });
});
