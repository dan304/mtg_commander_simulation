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
import { ScryNotificationsComponent } from './scry-notifications/scry-notifications.component';
import { DrawActionApiService, DrawActionView } from '../../services/DrawActionApiService';
import { SearchActionApiService, SearchActionView } from '../../services/SearchActionApiService';
import { LifeAction, LifeActionApiService } from '../../services/LifeActionApiService';
import { CounterActionApiService } from '../../services/CounterActionApiService';
import { MessageService } from 'primeng/api';

describe('GamePageComponent game loading', () => {
  const slots = [
    { id: 1, slotKey: 'old', sessionTitle: null, defaultTemplate: false, activeGame: false },
    { id: 2, slotKey: 'template-x', sessionTitle: null, defaultTemplate: true, activeGame: false }
  ];
  let api: jasmine.SpyObj<GameStateApiService>;
  let shared: jasmine.SpyObj<SharedService>;
  let adminApi: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let drawActions: jasmine.SpyObj<DrawActionApiService>;
  let searchActions: jasmine.SpyObj<SearchActionApiService>;
  let lifeActions: jasmine.SpyObj<LifeActionApiService>;
  let counterActions: jasmine.SpyObj<CounterActionApiService>;
  let component: GamePageComponent;
  let control: jasmine.SpyObj<PlayerControlService>;
  let sessionChanges: Subject<ActiveSessionState>;

  beforeEach(() => {
    api = jasmine.createSpyObj('GameStateApiService', [
      'load', 'hydrate', 'save', 'saveLatest', 'getPlannedPlay', 'getPlayableCardIndices',
      'getPlayableCardHints', 'pendingCommanderReturns', 'activeState', 'castCard', 'removeCommander', 'chooseCommanderReturn',
      'toStateDto'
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
    drawActions = jasmine.createSpyObj('DrawActionApiService', [
      'startAdmin', 'requestLease', 'drawDirectly', 'pending', 'decide', 'acknowledge'
    ]);
    drawActions.startAdmin.and.returnValue(of({ state: 'LEASED' } as DrawActionView));
    drawActions.requestLease.and.returnValue(of(undefined));
    drawActions.drawDirectly.and.returnValue(of({ state: 'COMPLETED' } as DrawActionView));
    drawActions.pending.and.returnValue(of([]));
    drawActions.decide.and.returnValue(of({ state: 'COMPLETED' } as DrawActionView));
    drawActions.acknowledge.and.returnValue(of(undefined));
    lifeActions = jasmine.createSpyObj<LifeActionApiService>('LifeActionApiService',
      ['start', 'request', 'direct', 'pending', 'choose', 'acknowledge']);
    lifeActions.pending.and.returnValue(of([]));
    lifeActions.request.and.returnValue(of(undefined));
    counterActions = jasmine.createSpyObj<CounterActionApiService>('CounterActionApiService',
      ['start', 'request', 'pending', 'choose', 'acknowledge']);
    counterActions.pending.and.returnValue(of([]));
    searchActions = jasmine.createSpyObj<SearchActionApiService>('SearchActionApiService', ['startAdmin', 'request']);
    searchActions.startAdmin.and.returnValue(of({
      id: 8, slotKey: 'old', seat: 1, amount: 2, version: 0,
      options: {
        mode: 'FILTERED', textFilter: 'draw', types: ['Creature', 'Wizard'], searchFirstHalf: true,
        destination: 'BATTLEFIELD', reveal: true, shuffle: true, tapped: true
      },
      primary: [], fallback: [], selectedCards: [], fallbackCandidateIds: [], fallbackLimit: 0,
      selected: [], stale: false, state: 'LEASED'
    } satisfies SearchActionView));
    control = jasmine.createSpyObj('PlayerControlService', [
      'canUseSeat', 'needsPlayerWorkflow', 'submitInteraction', 'isControlled'
    ]);
    control.canUseSeat.and.returnValue(true);
    control.needsPlayerWorkflow.and.returnValue(false);
    control.isControlled.and.returnValue(false);
    Object.assign(control, { admin: () => false, playerSeat: () => 1 });
    api.load.and.callFake(slot => of({ slotKey: slot } as GameStateDto));
    api.hydrate.and.callFake(dto => ({
      slotKey: dto.slotKey, turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1,
      players: [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id))
    } as LoadedGameState));
    const preferences = jasmine.createSpyObj<DisplayPreferencesService>('DisplayPreferencesService',
      { read: { darkMode: false, cardArtSide: null, adminControlledSeats: null, autoPayOnCast: true, autoSave: false },
        setCardArtSide: undefined, setAutoPayOnCast: undefined });
    sessionChanges = new Subject<ActiveSessionState>();
    component = new GamePageComponent(api, shared, new GameMenuService(preferences), adminApi, control,
      { changes: sessionChanges } as ActiveSessionService, drawActions, searchActions, lifeActions, counterActions);
  });

  afterEach(() => component.ngOnDestroy());

  it('offers auto save only the moves that are not saved on the server yet', () => {
    spyOn(component, 'init');
    const menu = (component as unknown as { gameMenu: GameMenuService }).gameMenu;
    component.ngOnInit();
    expect(menu.unsavedBoard!()).toBeNull();
    (component as unknown as { savedBoard: string }).savedBoard = 'the server board';
    const dto = { slotKey: 'save-1' } as GameStateDto;
    api.toStateDto.and.returnValue(dto);
    expect(menu.unsavedBoard!()).toBe(dto);
    component.ngOnDestroy();
    expect(menu.unsavedBoard).toBeNull();
  });

  it('keeps empty commander-choice polling quiet and clears recovered errors without hiding action errors', fakeAsync(() => {
    spyOn(component, 'init');
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    const player = new Player('Human', 1);
    player.humanPlayer = true;
    component.players = [player];
    api.pendingCommanderReturns.and.returnValues(
      of([]), throwError(() => ({ status: 404 })), throwError(() => ({ status: 500 })), of([])
    );
    component.ngOnInit();
    tick(0);
    expect(component.commanderPollError).toBe('');
    tick(5000);
    expect(component.commanderPollError).toBe('');
    tick(5000);
    expect(component.commanderPollError).toContain('Could not load commander return choices.');
    component.commanderError = 'Could not answer the commander choice.';
    tick(5000);
    expect(component.commanderPollError).toBe('');
    expect(component.commanderError).toBe('Could not answer the commander choice.');
  }));

  it('reports commander-choice polling failures with outstanding choices and retains them on network failure', fakeAsync(() => {
    spyOn(component, 'init');
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    const player = new Player('Human', 1);
    player.humanPlayer = true;
    component.players = [player];
    const choice = {
      id: 1, slotKey: 'old', seat: 1, commanderId: 10, name: 'Commander',
      destinationZone: 'GRAVEYARD', commanderTax: 0, version: 0, state: 'PROPOSED'
    };
    api.pendingCommanderReturns.and.returnValues(
      of([choice]), throwError(() => ({ status: 0 })), throwError(() => ({ status: 404 }))
    );
    component.ngOnInit();
    tick(0);
    expect(component.commanderChoice).toEqual(choice);
    tick(5000);
    expect(component.commanderPollError).toContain('Could not load commander return choices.');
    expect(component.commanderReturns).toEqual([choice]);
    tick(5000);
    expect(component.commanderPollError).toContain('Could not load commander return choices.');
    expect(component.commanderReturns).toEqual([]);
    expect(component.commanderChoice).toBeNull();
  }));

  it('starts a persisted surveil instead of using the legacy human interaction or local moves', () => {
    const player = new Player('Human', 1);
    const card = new Card('Inspect', '', '', []);
    card.gameInstanceId = 7;
    player.deck = [card];
    component.players = [player];
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    control.needsPlayerWorkflow.and.returnValue(true);
    const notifications = jasmine.createSpyObj<ScryNotificationsComponent>('surveil', ['start']);
    notifications.start.and.returnValue(of({
      id: 3, slotKey: 'old', seat: 1, amount: 1, version: 0, cards: [], stack: [7],
      top: [], bottom: [], graveyard: [], stale: false
    }));
    component.surveilNotifications = notifications;
    component.openInteraction(player, 'surveil');
    component.applyInteraction();
    expect(notifications.start).toHaveBeenCalledWith(player, 1, 2);
    expect(control.submitInteraction).not.toHaveBeenCalled();
    expect(player.deck).toEqual([card]);
    expect(player.graveyard).toEqual([]);
  });

  it('applies surveil results to both zones without replacing card instances and rejects stale results', () => {
    const player = new Player('Human', 1);
    const keep = new Card('Keep', '', '', []), discard = new Card('Graveyard', '', '', []);
    keep.gameInstanceId = 1;
    discard.gameInstanceId = 2;
    player.deck = [discard, keep];
    component.players = [player];
    component.loadedSlot = 'old';
    component.gameStateVersion = 4;
    component.onSurveilCompleted({
      slotKey: 'old', seat: 1, previousGameVersion: 4, gameVersion: 5, libraryIds: [1], graveyardIds: [2]
    });
    expect(player.deck[0]).toBe(keep);
    expect(player.graveyard[0]).toBe(discard);
    expect(component.gameStateVersion).toBe(5);
    component.onSurveilCompleted({
      slotKey: 'old', seat: 1, previousGameVersion: 4, gameVersion: 6, libraryIds: [2], graveyardIds: [1]
    });
    expect(component.serverStateChanged).toBeTrue();
    expect(player.deck[0]).toBe(keep);
    expect(component.gameStateVersion).toBe(5);
  });

  it('keeps the selected card side when the game page initializes', () => {
    component.gameMenu.toggleCardArtSide();
    component.ngOnInit();
    expect(component.gameMenu.cardArtSide()).toBeTrue();
  });

  it('requests a draw lease for the authenticated human without mutating local card zones', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Top', '', '', []);
    card.gameInstanceId = 11;
    player.deck = [card];
    component.players = [player];
    component.openInteraction(player, 'draw');
    component.interactionAmount = 1;
    component.applyInteraction();

    expect(drawActions.requestLease).toHaveBeenCalledWith({ seat: 1, amount: 1, slotKey: 'old' });
    expect(control.submitInteraction).not.toHaveBeenCalled();
    expect(player.deck).toEqual([card]);
    expect(player.hand).toEqual([]);
    expect(component.gameStateStatus).toContain('lease request');
  });

  it('requests a life decrease without changing the local total', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    component.players = [player];
    component.openInteraction(player, 'life');
    component.lifeDirection = 'LOSS';
    component.interactionAmount = 3;
    component.applyInteraction();
    expect(lifeActions.request).toHaveBeenCalledOnceWith({
      slotKey: 'old', gameVersion: 2, seat: 1, amount: 3, direction: 'LOSS', mayChange: false
    });
    expect(player.lifePoints).toBe(40);
    expect(control.submitInteraction).not.toHaveBeenCalled();
  });

  it('sends an optional administrator life offer', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    component.players = [player];
    Object.assign(control, { admin: () => true, playerSeat: () => null });
    lifeActions.start.and.returnValue(of({ state: 'LEASED' } as LifeAction));
    component.openInteraction(player, 'life');
    component.lifeDirection = 'GAIN';
    component.lifeMayBeDeclined = true;
    component.interactionAmount = 4;
    component.applyInteraction();
    expect(lifeActions.start).toHaveBeenCalledOnceWith({
      slotKey: 'old', gameVersion: 2, seat: 1, amount: 4, direction: 'GAIN', mayChange: true
    });
    expect(player.lifePoints).toBe(40);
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

  it('sends an administrator draw offer with the optional player choice enabled', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Top', '', '', []);
    card.gameInstanceId = 11;
    player.deck = [card];
    component.players = [player];
    Object.assign(control, { admin: () => true, playerSeat: () => null });
    component.openInteraction(player, 'draw');
    component.drawMayBeDeclined = true;
    component.interactionAmount = 1;
    component.applyInteraction();
    expect(drawActions.startAdmin).toHaveBeenCalledWith({
      slotKey: 'old', gameVersion: 2, seat: 1, amount: 1, mayDraw: true
    });
    expect(player.deck).toEqual([card]);
    expect(player.hand).toEqual([]);
    expect(component.gameStateStatus).toContain('offer sent');
  });

  it('submits search settings through the interaction endpoint and starts the shared action', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component.gameStateVersion = 2;
    const player = new Player('Human', 1);
    const card = new Card('Library card', '', '', []);
    card.gameInstanceId = 21;
    player.deck = [card];
    component.players = [player];
    Object.assign(control, { admin: () => true, playerSeat: () => null });

    component.openInteraction(player, 'search');
    component.interactionAmount = 2;
    component.searchMode = 'FILTERED';
    component.searchTextFilter = 'draw';
    component.searchTypesText = 'Creature, Wizard';
    component.searchDestination = 'BATTLEFIELD';
    component.searchReveal = true;
    component.searchTapped = true;
    component.applyInteraction();

    const request = searchActions.startAdmin.calls.mostRecent().args[0];
    expect(request.seat).toBe(1);
    expect(request.libraryIds).toEqual([21]);
    expect(request.amount).toBe(2);
    expect(request.options).toEqual({
      mode: 'FILTERED', textFilter: 'draw', types: ['Creature', 'Wizard'], searchFirstHalf: true,
      destination: 'BATTLEFIELD', reveal: true, shuffle: true, tapped: true
    });
    expect(component.gameStateStatus).toContain('Search action sent');
  });

  it('reconciles all search destination zones while retaining existing card objects', () => {
    const player = new Player('Human', 1);
    const selected = new Card('Selected', '', '', []);
    const kept = new Card('Kept', '', '', []);
    const existing = new Card('Existing hand', '', '', []);
    selected.gameInstanceId = 31;
    kept.gameInstanceId = 32;
    existing.gameInstanceId = 33;
    player.deck = [selected, kept];
    player.hand = [existing];
    component.players = [player];
    component.loadedSlot = 'old';
    component.gameStateVersion = 4;

    component.onSearchCompleted({
      slotKey: 'old', previousGameVersion: 4, gameVersion: 5, seat: 1,
      libraryIds: [32], handIds: [31, 33], battlefieldIds: [], landIds: []
    });

    expect(player.deck).toEqual([kept]);
    expect(player.hand).toEqual([selected, existing]);
    expect(component.gameStateVersion).toBe(5);
    expect(component.serverStateChanged).toBeFalse();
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

  it('aligns Command Zone headers, tax labels and strips with the hand in both themes', fakeAsync(() => {
    TestBed.configureTestingModule({
      imports: [GamePageModule],
      providers: [
        MessageService,
        provideHttpClient(), provideHttpClientTesting(),
        { provide: GameStateApiService, useValue: api }, { provide: SharedService, useValue: shared },
        { provide: GameMenuService, useValue: component.gameMenu },
        { provide: ActiveGameAdministrationApiService, useValue: adminApi },
        { provide: DrawActionApiService, useValue: drawActions },
        { provide: LifeActionApiService, useValue: lifeActions },
        { provide: CounterActionApiService, useValue: counterActions },
        { provide: PlayerControlService, useValue: control },
        { provide: ActiveSessionService, useValue: { changes: sessionChanges } },
        { provide: AdminAuthService, useValue: { isAdminAuthenticated: false, isAdminAuthenticated$: of(false) } },
        { provide: DiscardDecisionApiService, useValue: { pending: () => of([]) } }
      ]
    });
    const fixture = TestBed.createComponent(GamePageComponent);
    const themeHost = document.createElement('app-root');
    document.body.append(themeHost);
    themeHost.append(fixture.nativeElement);
    fixture.nativeElement.style.width = '1200px';
    fixture.detectChanges();
    tick(0);
    expect(fixture.nativeElement.textContent).not.toContain('Floating mana:');
    fixture.componentInstance.players[0].floatingMana = { U: 2 };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Floating mana: U: 2');
    fixture.componentInstance.players[0].floatingMana = { U: 0 };
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Floating mana:');
    fixture.componentInstance.players.forEach(player => {
      const commander = new Card(`Commander ${player.playerId}`, '', '', ['Creature']);
      commander.isCommander = true;
      commander.commanderManaTax = player.playerId * 2;
      player.humanPlayer = true;
      player.commander = commander;
      player.commandZone = [commander];
      const handCard = new Card(`Hand card ${player.playerId}`, '', '', ['Creature']);
      handCard.tapped = player.playerId === 1;
      player.hand = [handCard];
    });
    fixture.detectChanges();
    const rows = fixture.nativeElement.querySelectorAll('.hand-command-row') as NodeListOf<HTMLElement>;
    expect(rows.length).toBe(4);
    for (const row of rows) {
      row.querySelector<HTMLButtonElement>('.hand-area .area-toggle')!.click();
    }
    fixture.detectChanges();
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
    let lightTaxColour = '';
    for (const dark of [false, true]) {
      themeHost.classList.toggle('dark-mode', dark);
      fixture.detectChanges();
      expect(getComputedStyle(document.body).backgroundColor)
        .toBe(dark ? 'rgb(25, 30, 34)' : 'rgb(240, 247, 252)');
      expect(getComputedStyle(document.documentElement).colorScheme).toBe(dark ? 'dark' : 'normal');
      rows.forEach((row, index) => {
        const hand = row.querySelector<HTMLElement>('.hand-area')!;
        const command = row.querySelector<HTMLElement>('.command-zone-area')!;
        const tax = command.querySelector<HTMLElement>('.commander-tax')!;
        const search = hand.querySelector<HTMLElement>('.card-search')!;
        expect(tax.textContent).toContain(`Tax: ${(index + 1) * 2}`);
        expect(command.querySelector('.area-toggle')!.getBoundingClientRect().top)
          .toBeCloseTo(hand.querySelector('.area-toggle')!.getBoundingClientRect().top, 1);
        expect(tax.getBoundingClientRect().top).toBeCloseTo(search.getBoundingClientRect().top, 1);
        expect(tax.getBoundingClientRect().height).toBeCloseTo(search.getBoundingClientRect().height, 1);
        const handStrip = hand.querySelector<HTMLElement>('.card-strip')!;
        const commandStrip = command.querySelector<HTMLElement>('.card-strip')!;
        expect(commandStrip.getBoundingClientRect().top).toBeCloseTo(handStrip.getBoundingClientRect().top, 1);
        expect(commandStrip.getBoundingClientRect().bottom).toBeCloseTo(handStrip.getBoundingClientRect().bottom, 1);
        expect(getComputedStyle(tax).color).toBe(getComputedStyle(search).color);
        if (index === 0) {
          if (dark) {
            expect(getComputedStyle(tax).color).not.toBe(lightTaxColour);
          } else {
            lightTaxColour = getComputedStyle(tax).color;
          }
        }
      });
    }
    const firstPlayer = fixture.componentInstance.players[0];
    firstPlayer.commander!.commanderManaTax = 8;
    firstPlayer.commandZone = [];
    fixture.detectChanges();
    expect(rows[0].querySelector('.commander-tax')!.textContent).toContain('Tax: 8');
    expect(rows[0].querySelector('.command-zone-area app-card-box')).toBeNull();
    firstPlayer.commander!.commanderManaTax = 0;
    fixture.detectChanges();
    expect(rows[0].querySelector('.commander-tax')!.textContent).toContain('Tax: 0');
    fixture.nativeElement.style.width = '360px';
    fixture.detectChanges();
    for (const row of rows) {
      const hand = row.querySelector<HTMLElement>('.hand-area')!;
      const command = row.querySelector<HTMLElement>('.command-zone-area')!;
      expect(hand.getBoundingClientRect().width + command.getBoundingClientRect().width + 8)
        .toBeLessThanOrEqual(row.getBoundingClientRect().width + 1);
    }
    const footer = fixture.nativeElement.querySelector('.game-footer') as HTMLElement;
    expect(footer.getBoundingClientRect().height).toBe(60);
    expect(footer.getBoundingClientRect().left).toBe(0);
    expect(footer.getBoundingClientRect().right).toBeLessThanOrEqual(window.innerWidth);
    const overlay = document.createElement('div');
    overlay.className = 'game-dialog-backdrop';
    themeHost.append(overlay);
    const notifications = document.createElement('div');
    notifications.className = 'game-notifications';
    themeHost.append(notifications);
    expect(getComputedStyle(notifications).bottom).toBe('76px');
    const menuButton = fixture.nativeElement.querySelector('.interaction-menu-button') as HTMLButtonElement;
    menuButton.style.position = 'fixed';
    menuButton.style.bottom = '0';
    menuButton.style.left = '0';
    window.scrollTo(document.documentElement.scrollWidth, document.documentElement.scrollHeight);
    expect(footer.contains(document.elementFromPoint(10, window.innerHeight - 10))).toBeTrue();
    expect(getComputedStyle(document.body).backgroundColor).toBe('rgb(25, 30, 34)');
    window.scrollTo(0, 0);
    fixture.destroy();
    themeHost.remove();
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
    api.castCard.and.returnValue(of({ status: 'COMPLETED' }));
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
    expect(api.castCard).toHaveBeenCalledWith(jasmine.objectContaining({ version: 1 }), 1, 10, 'COMMAND_ZONE', false);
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

  it('charges only hand cards entering the battlefield, whether dragged or played', () => {
    component.loadedSlot = 'old';
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    component['interactionKey'] = '1:0';
    const player = new Player('Player', 1);
    const spell = new Card('Spell', '', '{1}{G}', ['Creature']);
    spell.gameInstanceId = 11;
    const land = new Card('Forest', '', '', ['Land']);
    const discarded = new Card('Discarded', '', '{5}', ['Creature']);
    player.hand = [spell, land, discarded];
    component.players = [player];
    api.save.and.returnValue(of({ slotKey: 'old', interactionKey: '1:0' } as GameStateDto));
    api.activeState.and.returnValue(of({ slotKey: 'old', interactionKey: '1:0' } as GameStateDto));
    api.castCard.and.returnValue(of({ status: 'PENDING' }));
    api.hydrate.and.returnValue({ slotKey: 'old', interactionKey: '1:0', turnNumber: 1,
      currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 2, players: [player], rules: component.gameRules });

    component.startCardDrag({ playerId: 1, area: 'hand', card: land });
    component.dropCardOnArea({ playerId: 1, area: 'battlefield' });
    component.startCardDrag({ playerId: 1, area: 'hand', card: discarded });
    component.dropCardOnArea({ playerId: 1, area: 'graveyard' });
    expect(api.castCard).not.toHaveBeenCalled();
    expect(player.battlefield).toEqual([land]);
    expect(player.graveyard).toEqual([discarded]);

    component.startCardDrag({ playerId: 1, area: 'hand', card: spell });
    component.dropCardOnArea({ playerId: 1, area: 'battlefield' });
    component.onPlayRequested({ playerId: 1, area: 'hand', card: spell, tapped: true });

    expect(api.castCard.calls.allArgs().map(args => args.slice(1))).toEqual([
      [1, 11, 'HAND', false], [1, 11, 'HAND', true]
    ]);
    expect(player.hand).toEqual([spell]);

    component.gameMenu.toggleAutoPayOnCast();
    component.startCardDrag({ playerId: 1, area: 'hand', card: spell });
    component.dropCardOnArea({ playerId: 1, area: 'battlefield' });
    expect(api.castCard).toHaveBeenCalledTimes(2);
    expect(player.battlefield).toEqual([land, spell]);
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

  it('rejects unsaved counter additions while retaining local tap and remove controls', () => {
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
    expect(tokens.map(card => card.counters[0]?.getAmount() ?? 0)).toEqual([0, 0, 0, 0, 0]);
    expect(component.gameStateError).toContain('Save and activate');
    expect(detail.stackCount).toBe(5);
    detail.stackQuantity = 2;
    detail.actOnTokenStack('TAP');
    expect(tokens.map(card => card.tapped)).toEqual([true, true, false, false, false]);
    expect(detail.stackCount).toBe(2);
    detail.stackQuantity = 1;
    detail.actOnTokenStack('REMOVE');
    expect(player.battlefield.length).toBe(4);
    expect(player.battlefield.includes(tokens[0])).toBeFalse();
    expect(api.load).not.toHaveBeenCalled();
    expect(counterActions.request).not.toHaveBeenCalled();
  });

  it('sends exact token instances to the shared counter request without mutating locally', () => {
    const player = new Player('Player', 1);
    const tokens = [11, 12, 13].map(id => {
      const card = new Card('Knight', '', '', ['Creature', 'Knight'], 2, 2);
      card.isToken = true;
      card.gameInstanceId = id;
      return card;
    });
    player.battlefield = tokens;
    component.players = [player];
    component.loadedSlot = 'old';
    component.gameStateVersion = 4;
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    counterActions.request.and.returnValue(of({
      id: 8, seat: 1, cardIds: [11, 12], counterType: '+1/+1', counterName: '+1/+1', amount: 2,
      version: 0, state: 'PROPOSED', mayAdd: false, result: null, messageId: 1, leaseId: null
    }));
    component.onTokenStackAction({ source: tokens[0], quantity: 2, action: 'ADD_COUNTER',
      counterType: CounterType.PLUS_ONE_PLUS_ONE, counterName: '+1/+1', counterAmount: 2 });
    expect(counterActions.request).toHaveBeenCalledOnceWith(jasmine.objectContaining({
      cardIds: [11, 12], amount: 2, counterType: '+1/+1'
    }), 1);
    expect(tokens.every(card => card.counters.length === 0)).toBeTrue();
  });

  it('requests counter removal from selected cards across players without mutating locally', () => {
    const first = new Player('First', 1);
    const second = new Player('Second', 2);
    const card = new Card('One', '', '', ['Creature']);
    const other = new Card('Two', '', '', ['Land']);
    card.gameInstanceId = 11;
    other.gameInstanceId = 22;
    first.battlefield = [card];
    second.lands = [other];
    component.players = [first, second];
    component.loadedSlot = 'old';
    component.gameStateVersion = 4;
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    counterActions.request.and.returnValue(of({
      id: 8, seat: 1, cardIds: [11, 22], counterType: 'Charge', counterName: 'Charge', amount: 2,
      version: 0, state: 'PROPOSED', mayAdd: false, result: null, messageId: 1, leaseId: null, removal: true
    }));
    component.onTokenStackAction({ source: card, quantity: 1, action: 'REMOVE_COUNTER',
      counterType: CounterType.CHARGE, counterName: 'Charge', counterAmount: 2, additionalTargets: [other] });
    expect(counterActions.request).toHaveBeenCalledOnceWith(jasmine.objectContaining({
      cardIds: [11, 22], removal: true, amount: 2
    }), 1);
    expect(card.counters).toEqual([]);
    expect(other.counters).toEqual([]);
  });

  it('requests addition to selected cards across battlefields and lands', () => {
    const first = new Player('First', 1);
    const second = new Player('Second', 2);
    const card = new Card('One', '', '', ['Creature']);
    const land = new Card('Two', '', '', ['Land']);
    card.gameInstanceId = 11;
    land.gameInstanceId = 22;
    first.battlefield = [card];
    second.lands = [land];
    component.players = [first, second];
    component.loadedSlot = 'old';
    component.gameStateVersion = 4;
    component.saveSlots = [{ ...slots[0], activeGame: true }];
    counterActions.request.and.returnValue(of({
      id: 8, seat: 1, cardIds: [11, 22], counterType: '+1/+1', counterName: '+1/+1', amount: 3,
      version: 0, state: 'PROPOSED', mayAdd: false, result: null, messageId: 1, leaseId: null
    }));
    component.onTokenStackAction({ source: card, quantity: 1, action: 'ADD_COUNTER',
      counterType: CounterType.PLUS_ONE_PLUS_ONE, counterName: '+1/+1', counterAmount: 3,
      additionalTargets: [land] });
    expect(counterActions.request).toHaveBeenCalledOnceWith(jasmine.objectContaining({
      cardIds: [11, 22], removal: false, amount: 3
    }), 1);
    expect(card.counters).toEqual([]);
    expect(land.counters).toEqual([]);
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

  it('shows the front again only when a double-faced card leaves the battlefield', () => {
    const player = new Player('Player', 1);
    const card = new Card('Dion', '', '', ['Creature']);
    const face = (name: string) => ({ name, text: '', manaCost: '', typeLine: 'Creature',
      power: '3', toughness: '3', imagePath: null });
    card.faces = [face('Dion'), face('Bahamut')];
    card.showFace(false);
    player.battlefield = [card];
    component.players = [player];
    component.startCardDrag({ card, playerId: 1, area: 'battlefield' });
    component.dropCardOnArea({ playerId: 1, area: 'lands' });
    expect(card.getName()).toBe('Bahamut');
    component.startCardDrag({ card, playerId: 1, area: 'lands' });
    component.dropCardOnArea({ playerId: 1, area: 'graveyard' });
    expect(card.getName()).toBe('Dion');
    expect(card.frontFace).toBeTrue();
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
