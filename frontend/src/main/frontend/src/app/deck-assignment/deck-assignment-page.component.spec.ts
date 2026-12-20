import { of, throwError } from 'rxjs';
import { PlayerSeatApiService } from '../../services/PlayerSeatApiService';
import { PreparedDeckApiService } from '../../services/PreparedDeckApiService';
import { DeckAssignmentPageComponent } from './deck-assignment-page.component';
import { PlayerControlService } from '../../services/PlayerControlService';

describe('DeckAssignmentPageComponent model selection', () => {
  let component: DeckAssignmentPageComponent;
  let seats: jasmine.SpyObj<PlayerSeatApiService>;
  let control: jasmine.SpyObj<PlayerControlService>;

  beforeEach(() => {
    seats = jasmine.createSpyObj<PlayerSeatApiService>('PlayerSeatApiService', ['listOllamaModels', 'setOllamaModel']);
    control = jasmine.createSpyObj('PlayerControlService', ['setControlled', 'isControlled', 'forgetControlledSeat']);
    component = new DeckAssignmentPageComponent({} as PreparedDeckApiService, seats, control);
    component.seats = [{ seat: 1, human: false, ollamaModel: 'old' }, { seat: 2, human: true }];
  });

  it('loads models and saves a selection or the configured default', () => {
    seats.listOllamaModels.and.returnValue(of(['qwen:8b']));
    component.loadModels();
    expect(component.ollamaModels).toEqual(['qwen:8b']);
    seats.setOllamaModel.and.returnValue(of({ seat: 1, human: false, ollamaModel: 'qwen:8b' }));
    const select = document.createElement('select');
    select.add(new Option('qwen:8b', 'qwen:8b'));
    select.value = 'qwen:8b';
    component.onModelChange(1, { target: select } as unknown as Event);
    expect(seats.setOllamaModel).toHaveBeenCalledWith(1, 'qwen:8b');
    expect(component.modelForSeat(1)).toBe('qwen:8b');
    expect(component.modelForSeat(2)).toBe('');
    seats.setOllamaModel.and.returnValue(of({ seat: 1, human: false, ollamaModel: null }));
    select.add(new Option('Default', ''));
    select.value = '';
    component.onModelChange(1, { target: select } as unknown as Event);
    expect(seats.setOllamaModel).toHaveBeenCalledWith(1, null);
    expect(component.modelForSeat(1)).toBe('');
  });

  it('retains the saved model when saving fails and reports model-list errors', () => {
    seats.listOllamaModels.and.returnValue(throwError(() => new Error('offline')));
    component.loadModels();
    expect(component.modelListError).toContain('offline');
    seats.setOllamaModel.and.returnValue(throwError(() => new Error('save failed')));
    const select = document.createElement('select');
    select.add(new Option('old', 'old'));
    select.add(new Option('new', 'new'));
    select.value = 'new';
    component.onModelChange(1, { target: select } as unknown as Event);
    expect(select.value).toBe('old');
    expect(component.modelForSeat(1)).toBe('old');
    expect(component.errorMessage).toContain('save failed');
    expect(component.savingModels.has(1)).toBeFalse();
  });

  it('saves admin control and restores the checkbox if the request fails', () => {
    const checkbox = document.createElement('input');
    checkbox.type = 'checkbox';
    checkbox.checked = true;
    control.setControlled.and.returnValue(throwError(() => new Error('offline')));
    control.isControlled.and.returnValue(false);
    component.onAdminControlChange(2, { target: checkbox } as unknown as Event);
    expect(control.setControlled).toHaveBeenCalledWith(2, true);
    expect(checkbox.checked).toBeFalse();
    expect(component.errorMessage).toContain('offline');
  });
});
