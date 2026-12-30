import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { Blocking, CombatActionApiService, CombatCard } from '../../../services/CombatActionApiService';
import { AttackDialogComponent } from './attack-dialog.component';
import { BlockDialogComponent } from './block-dialog.component';

describe('Combat dialogs', () => {
  let api: jasmine.SpyObj<CombatActionApiService>;

  const creature = (id: number, name: string, power: number, toughness: number,
                    restriction: string | null = null): CombatCard =>
    ({ id, name, power, toughness, restriction, imagePath: null, keywords: [], manualReview: false });

  const blocking: Blocking = {
    action: { id: 5, type: 'DECLARE_BLOCKERS', seat: 2, attackerSeat: 1, state: 'LEASED', version: 0,
      attackerCount: 3 },
    attackers: [creature(1, 'Loran', 2, 1), creature(2, 'Aerith', 2, 2), creature(3, 'Thancred', 3, 5)],
    battlefield: [creature(4, 'Alisaie', 3, 2), creature(5, 'Sygg', 1, 3), creature(6, 'Birds', 0, 1),
      creature(7, 'Carnage Tyrant', 7, 6, 'tapped')],
    assignments: [{ attackerId: 3, blockerIds: [4] }, { attackerId: 2, blockerIds: [5] }],
    estimate: { totalAttackPower: 7, damageToDefender: 2, attackerLifeGain: 2, defenderLifeGain: 0,
      attackers: [], damage: [], incomplete: false }
  };

  beforeEach(() => {
    api = jasmine.createSpyObj('api', ['options', 'declare', 'blocking', 'saveBlocks']);
    api.blocking.and.returnValue(of(blocking));
    api.saveBlocks.and.returnValue(of(blocking));
    TestBed.configureTestingModule({ providers: [{ provide: CombatActionApiService, useValue: api }] });
  });

  function blockDialog(): ComponentFixture<BlockDialogComponent> {
    const fixture = TestBed.createComponent(BlockDialogComponent);
    Object.assign(fixture.componentInstance, { slotKey: 'slot', seat: 2, actionId: 5 });
    fixture.detectChanges();
    return fixture;
  }

  function headings(fixture: ComponentFixture<unknown>): string[] {
    return Array.from<HTMLElement>(fixture.nativeElement.querySelectorAll('h3'))
      .map(heading => heading.textContent!.trim());
  }

  it('shows the three card areas and keeps shield badges while switching attackers', () => {
    const fixture = blockDialog();
    const dialog = fixture.componentInstance;

    expect(headings(fixture)).toEqual(['Attackers (3)', 'Defenders against Loran (0)', 'Battlefield (2)']);
    dialog.selectedAttacker = 3;
    fixture.detectChanges();

    expect(headings(fixture)[1]).toBe('Defenders against Thancred (1)');
    expect(fixture.nativeElement.querySelectorAll('.shield-badge').length).toBe(2);
  });

  it('moves a blocker to the selected attacker and ignores restricted creatures', () => {
    const dialog = blockDialog().componentInstance;

    dialog.block(7);
    expect(api.saveBlocks).not.toHaveBeenCalled();
    dialog.block(4);

    expect(api.saveBlocks).toHaveBeenCalledWith('slot', 2, 5,
      [{ attackerId: 2, blockerIds: [5] }, { attackerId: 1, blockerIds: [4] }], false);
  });

  it('closes on Show field without confirming', () => {
    const fixture = blockDialog();
    const closed = jasmine.createSpy('closed');
    fixture.componentInstance.closed.subscribe(closed);

    fixture.nativeElement.querySelector('.dialog-secondary').click();

    expect(closed).toHaveBeenCalled();
    expect(api.saveBlocks).not.toHaveBeenCalled();
  });

  it('assigns attackers only to ticked players and declines combat when none is ticked', () => {
    api.options.and.returnValue(of({ opponents: [2, 3],
      creatures: [creature(1, 'Loran', 2, 1), creature(2, 'Tapped', 4, 4, 'tapped')] }));
    api.declare.and.returnValue(of(blocking.action));
    const fixture = TestBed.createComponent(AttackDialogComponent);
    const dialog = fixture.componentInstance;
    Object.assign(dialog, { slotKey: 'slot', seat: 1 });
    fixture.detectChanges();

    dialog.assign(1, 2);
    expect(dialog.totalPower).toBe(0);
    dialog.toggleOpponent(2);
    dialog.assign(1, 2);
    dialog.assign(2, 2);
    expect(dialog.totalPower).toBe(2);
    dialog.toggleOpponent(2);
    dialog.submit();

    expect(api.declare).toHaveBeenCalledWith('slot', 1, null, []);
  });
});
