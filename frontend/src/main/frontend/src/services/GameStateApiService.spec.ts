import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { GameStateApiService, GameStateDto } from './GameStateApiService';

describe('GameStateApiService', () => {
  it('hydrates every starting zone and keeps the commander instance shared', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), GameStateApiService] });
    const service = TestBed.inject(GameStateApiService);
    const card = (id: number) => ({
      gameInstanceId: id, id: null, sfyllId: null, scryfallId: null, name: `Card ${id}`, text: '',
      manaAsString: '', manaCost: '', typeLine: 'Creature', type: [], colour: [], power: null, toughness: null,
      tapped: false, summoningSick: false, isToken: false, isCommander: false, commanderManaTax: 0, planeswalkerLoyalty: 0,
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
    }
  });
});
