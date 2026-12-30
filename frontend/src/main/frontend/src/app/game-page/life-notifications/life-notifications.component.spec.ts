import { of } from 'rxjs';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { LifeAction, LifeActionApiService } from '../../../services/LifeActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { LifeNotificationsComponent } from './life-notifications.component';

describe('LifeNotificationsComponent', () => {
  let api: jasmine.SpyObj<LifeActionApiService>;
  let component: LifeNotificationsComponent;
  const offer: LifeAction = {
    id: 1, seat: 1, amount: 3, direction: 'LOSS', version: 1, state: 'LEASED',
    mayChange: true, lifeTotal: null, result: null, messageId: 9, leaseId: null
  };

  beforeEach(() => {
    api = jasmine.createSpyObj<LifeActionApiService>('life', ['choose', 'acknowledge', 'pending']);
    component = new LifeNotificationsComponent(api, { isAdminAuthenticated: false } as AdminAuthService,
      {} as PlayerControlService);
    component.slotKey = 'game';
    component.active = offer;
    component.actions = [offer];
  });

  it('sends an explicit decline without reporting a state change', () => {
    api.choose.and.returnValue(of({ ...offer, state: 'DISMISSED', result: 'Declined' }));
    spyOn(component.stateChanged, 'emit');
    component.choose(false);
    expect(api.choose).toHaveBeenCalledOnceWith('game', offer, false);
    expect(component.active).toBeNull();
    expect(component.stateChanged.emit).not.toHaveBeenCalled();
  });

  it('shows an accepted result until it is acknowledged', () => {
    const result = { ...offer, state: 'COMPLETED', result: 'Lost 3 life.' };
    api.choose.and.returnValue(of(result));
    api.acknowledge.and.returnValue(of(undefined));
    spyOn(component.stateChanged, 'emit');
    component.choose(true);
    expect(component.active).toEqual(result);
    expect(component.stateChanged.emit).toHaveBeenCalled();
    component.closeResult();
    expect(api.acknowledge).toHaveBeenCalledOnceWith('game', result);
    expect(component.active).toBeNull();
  });
});
