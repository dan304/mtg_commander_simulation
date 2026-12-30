import { of } from 'rxjs';
import { AdminAuthService } from '../../../services/AdminAuthService';
import { CounterAction, CounterActionApiService } from '../../../services/CounterActionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { CounterNotificationsComponent } from './counter-notifications.component';

describe('CounterNotificationsComponent retries', () => {
  const action: CounterAction = {
    id: 4, seat: 2, cardIds: [11], counterType: '+1/+1', counterName: '+1/+1', amount: 3, removal: false,
        mayAdd: false, version: 2, state: 'TRY_AGAIN', result: 'Too many counters', messageId: 7, leaseId: 9
  };
  let api: jasmine.SpyObj<CounterActionApiService>;
  let component: CounterNotificationsComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj<CounterActionApiService>('api', ['revise']);
    api.revise.and.returnValue(of({ ...action, state: 'PROPOSED', version: 3 }));
    component = new CounterNotificationsComponent(api, {} as AdminAuthService, {} as PlayerControlService);
    component.slotKey = 'save-a';
    component.gameVersion = 5;
    component.players = [{ playerId: 1, lands: [],
      battlefield: [{ gameInstanceId: 11, getName: () => 'Elf' }, { gameInstanceId: 12, getName: () => 'Bear' }]
    } as any];
    component.actions = [action];
    component.active = action;
  });

  it('resubmits the same action with the revised cards and amount', () => {
    const draft = component.draft(action);
    draft.amount = 1;
    component.toggleTarget(action, 11);
    component.toggleTarget(action, 12);

    component.resubmit();

    expect(api.revise).toHaveBeenCalledOnceWith('save-a', 5, action, {
      cardIds: [12], counterType: '+1/+1', counterName: '+1/+1', amount: 1, reason: 'Revised as requested.'
    });
    expect(component.active).toBeNull();
    expect(component.actions).toEqual([]);
  });

  it('does not resubmit without any selected card', () => {
    component.toggleTarget(action, 11);

    component.resubmit();

    expect(api.revise).not.toHaveBeenCalled();
    expect(component.error).toContain('at least one card');
  });
});
