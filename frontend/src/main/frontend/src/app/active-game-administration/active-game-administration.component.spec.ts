import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { ActiveGameAdministrationApiService } from '../../services/ActiveGameAdministrationApiService';
import { PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { ActiveGameAdministrationComponent } from './active-game-administration.component';

describe('ActiveGameAdministrationComponent', () => {
  let api: jasmine.SpyObj<ActiveGameAdministrationApiService>;
  let seats: jasmine.SpyObj<PlayerSeatApiService>;
  let component: ActiveGameAdministrationComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['listTemplates', 'getActiveGame', 'sendMessage']);
    seats = jasmine.createSpyObj('seats', ['listSeats']);
    seats.listSeats.and.returnValue(of([{ seat: 1, human: true }, { seat: 2, human: false }]));
    api.listTemplates.and.returnValue(of([{ id: 1, title: 'Draw', content: 'Player {player}, draw.' }]));
    api.getActiveGame.and.returnValue(of({
      slotKey: 'save', turnNumber: 1, currentPhase: 'UPKEEP', currentPlayerId: 2, version: 3
    }));
    component = new ActiveGameAdministrationComponent(api, seats);
    component.ngOnInit();
  });

  it('loads templates and limits targets to AI seats, then copies the selected template into the draft', () => {
    expect(component.aiSeats).toEqual([{ seat: 2, human: false }]);
    component.selectedTemplateId = 1;
    component.selectTemplate();
    expect(component.message).toBe('Player {player}, draw.');
    component.message = 'Edited draft';
    expect(component.templates[0].content).toBe('Player {player}, draw.');
  });

  it('posts the edited message to the selected seat and reports an unavailable endpoint', () => {
    component.targetSeat = 2;
    component.message = 'Edited draft';
    api.sendMessage.and.returnValue(throwError(() => new HttpErrorResponse({ status: 404 })));
    component.send();
    expect(api.sendMessage).toHaveBeenCalledOnceWith(2, 'Edited draft');
    expect(component.sendError).toContain('not implemented');
    expect(component.message).toBe('Edited draft');
    expect(component.sending).toBeFalse();
  });

  it('does not send to a human or an empty message', () => {
    component.targetSeat = 1;
    component.message = 'Hello';
    component.send();
    component.targetSeat = 2;
    component.message = '  ';
    component.send();
    expect(api.sendMessage).not.toHaveBeenCalled();
  });
});
