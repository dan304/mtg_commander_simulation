import { of } from 'rxjs';
import { DiscardDecisionApiService } from '../../services/DiscardDecisionApiService';
import { HandLimitsComponent } from './hand-limits.component';

describe('HandLimitsComponent', () => {
  it('loads limits for the game participants only when opened and saves a blank as unlimited', () => {
    const api = jasmine.createSpyObj<DiscardDecisionApiService>('discards', ['seats', 'handLimit', 'setHandLimit']);
    api.seats.and.returnValue(of([1]));
    api.handLimit.and.returnValue(of({ maximum: 7 }));
    api.setHandLimit.and.returnValue(of({ maximum: null }));
    const component = new HandLimitsComponent(api);
    component.slotKey = 'save';
    component.seats = [{ seat: 1, human: true }, { seat: 2, human: false }];
    expect(api.seats).not.toHaveBeenCalled();

    component.show();
    expect(component.limits).toEqual([{ seat: 1, draft: '7' }]);
    component.limits[0].draft = '';
    component.apply(component.limits[0]);

    expect(api.setHandLimit).toHaveBeenCalledOnceWith('save', 1, null);
  });
});
