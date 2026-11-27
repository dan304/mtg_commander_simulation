import { of, throwError } from 'rxjs';
import { Player } from '../../entities/Player';
import { Phase } from '../../entities/Phase';
import { GameStateApiService, GameStateDto, LoadedGameState } from '../../services/GameStateApiService';
import { SharedService } from '../shared.service';
import { GamePageComponent } from './game-page.component';

describe('GamePageComponent game loading', () => {
  const slots = [
    { id: 1, slotKey: 'old', sessionTitle: null, defaultTemplate: false, activeGame: false },
    { id: 2, slotKey: 'template-x', sessionTitle: null, defaultTemplate: true, activeGame: false }
  ];
  let api: jasmine.SpyObj<GameStateApiService>;
  let shared: jasmine.SpyObj<SharedService>;
  let component: GamePageComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj('GameStateApiService', ['load', 'hydrate', 'save']);
    shared = jasmine.createSpyObj('SharedService', ['getSaveSlots']);
    shared.getSaveSlots.and.returnValue(of(slots));
    api.load.and.callFake(slot => of({ slotKey: slot } as GameStateDto));
    api.hydrate.and.callFake(dto => ({
      slotKey: dto.slotKey, turnNumber: 1, currentPhase: Phase.UPKEEP, currentPlayer: 1, version: 1,
      players: [1, 2, 3, 4].map(id => new Player(`Player ${id}`, id))
    } as LoadedGameState));
    component = new GamePageComponent(api, shared);
  });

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

  it('reports load failures without making the selected slot saveable', () => {
    component.ngOnInit();
    component.saveSlot = 'old';
    api.load.and.returnValue(throwError(() => new Error('Load failed')));
    component.loadGame();
    expect(component.gameStateError).toBe('Load failed');
    expect(component.loadedSlot).toBe('template-x');
    expect(component.canSaveGame).toBeFalse();
  });
});
