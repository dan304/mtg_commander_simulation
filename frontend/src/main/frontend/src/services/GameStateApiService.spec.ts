import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { DEFAULT_GAME_RULES, GameStateApiService, GameStateDto } from './GameStateApiService';
import { Card } from '../entities/Card';
import { Counter } from '../entities/Counter';
import { CounterType } from '../entities/CounterType';
import { Player } from '../entities/Player';
import { Phase } from '../entities/Phase';

describe('GameStateApiService', () => {
  it('includes command-zone hints and scopes commander mutations with identity, version and CSRF', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), GameStateApiService]
    });
    const service = TestBed.inject(GameStateApiService);
    const http = TestBed.inject(HttpTestingController);
    const player = new Player('Human', 1);
    const commander = new Card('Commander', '', '{2}{U}', ['Creature']);
    commander.isCommander = true;
    commander.gameInstanceId = 10;
    commander.commanderManaTax = 2;
    player.commander = commander;
    player.commandZone = [commander];
    const state = { slotKey: 'game', interactionKey: '1:2', version: 3, turnNumber: 2,
      currentPhase: Phase.MAIN, currentPlayer: 1, players: [player], rules: DEFAULT_GAME_RULES };
    document.cookie = 'XSRF-TOKEN=commander-test-token; path=/';
    service.getPlayableCardHints(state).subscribe();
    const hints = http.expectOne('http://localhost:8082/api/game/playable-card-hints');
    expect(hints.request.body.players[0].commandZone[0]).toEqual(jasmine.objectContaining({
      gameInstanceId: 10, isCommander: true, commanderManaTax: 2
    }));
    hints.flush({ handIndexes: [], commanderPlayable: true, commanderInstanceId: 10, commanderSourceZone: 'COMMAND_ZONE' });
    service.castCard(state, 1, 10, 'COMMAND_ZONE').subscribe();
    const cast = http.expectOne('http://localhost:8082/api/player/commander-casts');
    expect(cast.request.body).toEqual({ slotKey: 'game', gameVersion: 3, interactionKey: '1:2', seat: 1, cardInstanceId: 10,
      sourceZone: 'COMMAND_ZONE', tapped: false });
    expect(cast.request.headers.get('X-XSRF-TOKEN')).toBe('commander-test-token');
    expect(cast.request.withCredentials).toBeTrue();
    cast.flush({ status: 'COMPLETED' });
    service.activeState('1:2').subscribe();
    const snapshot = http.expectOne(request => request.url.endsWith('/game/active-state'));
    expect(snapshot.request.method).toBe('GET');
    expect(snapshot.request.params.get('interactionKey')).toBe('1:2');
    snapshot.flush({});
    document.cookie = 'XSRF-TOKEN=; Max-Age=0; path=/';
    http.verify();
  });

  it('identifies the source slot when saving a copy or Latest', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), GameStateApiService]
    });
    const service = TestBed.inject(GameStateApiService);
    const http = TestBed.inject(HttpTestingController);
    const state = {
      slotKey: 'game', turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1,
      version: 4, players: [new Player('Player', 1)], rules: DEFAULT_GAME_RULES
    };
    service.saveLatest(state).subscribe();
    const latest = http.expectOne('http://localhost:8082/api/game/latest');
    expect(latest.request.body.slotKey).toBe('game');
    latest.flush({});
    service.createSave('copy', state).subscribe();
    const copy = http.expectOne('http://localhost:8082/api/game/saves');
    expect(copy.request.body.state.slotKey).toBe('game');
    copy.flush({});
    http.verify();
  });

  it('requests playable hand indexes from the current client snapshot', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), GameStateApiService]
    });
    const service = TestBed.inject(GameStateApiService);
    const http = TestBed.inject(HttpTestingController);
    const player = new Player('Human', 1);
    player.hand = [new Card('Hand card', '', '{W/P}', ['Instant'])];
    player.deck = [new Card('Private deck card', '', '{2}', ['Sorcery'])];
    const opponent = new Player('Opponent', 2);
    opponent.hand = [new Card('Private hand card', '', '{0}', ['Artifact'])];
    const state = {
      slotKey: 'game', turnNumber: 3, currentPhase: Phase.MAIN, currentPlayer: 1,
      version: 4, players: [player, opponent], rules: DEFAULT_GAME_RULES
    };

    let indexes: number[] | undefined;
    service.getPlayableCardIndices(state).subscribe(result => indexes = result);

    const request = http.expectOne('http://localhost:8082/api/game/playable-card-indices');
    expect(request.request.method).toBe('POST');
    expect(request.request.body.currentPlayerId).toBe(1);
    expect(request.request.body.players).toHaveSize(1);
    expect(request.request.body.players[0].hand).toHaveSize(1);
    expect(request.request.body.players[0].deck).toEqual([]);
    expect(request.request.body.players[0].hand[0].name).toBe('Hand card');
    request.flush([0]);
    expect(indexes).toEqual([0]);
    http.verify();
  });

  it('saves individual token instances and hydrates their state separately', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), GameStateApiService]
    });
    const service = TestBed.inject(GameStateApiService);
    const http = TestBed.inject(HttpTestingController);
    const player = new Player('Player', 1);
    player.floatingMana = { U: 2, C: 1 };
    player.floatingManaExpires = false;
    player.battlefield = Array.from({ length: 5 }, (_, index) => {
      const card = new Card('Spirit', 'Flying', '', ['Creature', 'Spirit'], 1, 1);
      card.isToken = true;
      card.temporaryToken = true;
      card.colour = ['Blue'];
      if (index === 0) {card.imagePath = 'Spirit-example.jpg';}
      card.tapped = index < 3;
      if (index < 3) {card.addCounter(new Counter(CounterType.PLUS_ONE_PLUS_ONE, 2, '+1/+1'));}
      return card;
    });
    service.save('game', {
      slotKey: 'game', turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1,
      version: 1, players: [player], rules: DEFAULT_GAME_RULES
    }).subscribe();
    const request = http.expectOne('http://localhost:8082/api/game/game');
    const saved: GameStateDto = request.request.body;
    expect(saved.players[0].floatingMana).toEqual({ U: 2, C: 1 });
    expect(saved.players[0].floatingManaExpires).toBeFalse();
    const instances = saved.players[0].battlefield;
    expect(instances.length).toBe(5);
    expect(instances.filter(card => card.tapped && card.counters[0]?.amount === 2).length).toBe(3);
    expect(instances.every(card => card.temporaryToken && card.text === 'Flying' && card.colour[0] === 'Blue')).toBeTrue();
    expect(instances[0].imagePath).toBe('Spirit-example.jpg');
    instances.forEach((card, index) => card.gameInstanceId = index + 1);
    request.flush(saved);
    const hydrated = service.hydrate(saved).players[0];
    expect(hydrated.floatingMana).toEqual({ U: 2, C: 1 });
    expect(hydrated.floatingManaExpires).toBeFalse();
    hydrated.floatingMana['U'] = 5;
    expect(saved.players[0].floatingMana?.['U']).toBe(2);
    const loaded = hydrated.battlefield;
    expect(loaded[0].imagePath).toBe('Spirit-example.jpg');
    expect(loaded[1].imagePath).toBeNull();
    expect(new Set(loaded).size).toBe(5);
    expect(loaded.filter(card => card.tapped && card.counters[0]?.getAmount() === 2).length).toBe(3);
    http.verify();
  });

  it('hydrates every starting zone and keeps the commander instance shared', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), GameStateApiService] });
    const service = TestBed.inject(GameStateApiService);
    const card = (id: number) => ({
      gameInstanceId: id, id: null, sfyllId: null, scryfallId: null, name: `Card ${id}`, text: '',
      manaAsString: '', manaCost: '', typeLine: 'Creature', type: [], colour: [], power: null, toughness: null,
      tapped: false, summoningSick: false, isToken: false, legendary: false, temporaryToken: false,
      isCommander: false, commanderManaTax: 0, planeswalkerLoyalty: 0,
      powerIncreaseFromText: 0, toughnessIncreaseFromText: 0, inExile: false, inGraveyard: false,
      faceDown: false, foretold: false,
      canBePlayedFromExile: false, canBePlayedFromGraveyard: false, inExilePlayable: false,
      counters: [], attached: []
    });
    const dto: GameStateDto = {
      slotKey: 'template-x', turnNumber: 1, currentPhase: 'UPKEEP', currentPlayerId: 1, version: 0,
      players: [1, 2, 3, 4].map(seat => {
        const commander = card(seat * 1000);
        commander.isCommander = true;
        return {
          playerId: seat, name: `Player ${seat}`, lifePoints: 40, poisonCounters: 0, humanPlayer: true,
          commanderDamageByPlayerId: {}, commander, commandZone: [commander],
          hand: Array.from({ length: 7 }, (_, i) => card(seat * 1000 + i + 1)),
          deck: Array.from({ length: 92 }, (_, i) => card(seat * 1000 + i + 8)),
          battlefield: [], graveyard: [], exiled: [], lands: []
        };
      })
    };
    const loaded = service.hydrate(dto);
    expect(loaded.players.length).toBe(4);
    for (const player of loaded.players) {
      expect(player.lifePoints).toBe(40);
      expect(player.hand.length).toBe(7);
      expect(player.deck.length).toBe(92);
      expect(player.battlefield.length).toBe(0);
      expect(player.graveyard.length).toBe(0);
      expect(player.commander).toBe(player.commandZone[0]);
      expect(player.commander?.inCommanderZone).toBeTrue();
    }
    dto.players[0].battlefield = [dto.players[0].commander!];
    dto.players[0].commandZone = [];
    const battlefieldCommander = service.hydrate(dto).players[0];
    expect(battlefieldCommander.commander).toBe(battlefieldCommander.battlefield[0]);
    expect(battlefieldCommander.commander?.inCommanderZone).toBeFalse();
  });
});
