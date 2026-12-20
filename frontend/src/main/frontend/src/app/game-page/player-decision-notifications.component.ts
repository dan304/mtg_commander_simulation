import { Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from '@angular/core';
import { EMPTY, Subscription, catchError, exhaustMap, forkJoin, map, of, timer } from 'rxjs';
import { Player } from '../../entities/Player';
import { ChoiceOption, OrchestratorDecision } from '../../services/ActiveGameAdministrationApiService';
import { HumanDecisionApiService, HumanMessage } from '../../services/HumanDecisionApiService';
import { PlayerControlService } from '../../services/PlayerControlService';

@Component({
  selector: 'app-player-decision-notifications',
  standalone: false,
  templateUrl: './player-decision-notifications.component.html',
  styleUrls: ['./player-decision-notifications.component.scss']
})
export class PlayerDecisionNotificationsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() slotKey = '';
  @Input() players: Player[] = [];
  decisions: OrchestratorDecision[] = [];
  messages: HumanMessage[] = [];
  active: OrchestratorDecision | null = null;
  activeMessage: HumanMessage | null = null;
  message = '';
  optionNumber: number | null = null;
  busy = false;
  error = '';
  private polling = new Subscription();
  private requests = new Subscription();
  private started = false;
  private draftId: number | null = null;

  constructor(private readonly api: HumanDecisionApiService, readonly control: PlayerControlService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slotKey']) {
      this.requests.unsubscribe();
      this.requests = new Subscription();
      this.decisions = [];
      this.messages = [];
      this.active = null;
      this.activeMessage = null;
      this.busy = false;
      this.error = '';
      this.message = '';
      this.optionNumber = null;
      this.draftId = null;
      if (this.started) {this.startPolling();}
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.requests.unsubscribe();
  }

  open(decision: OrchestratorDecision): void {
    if (this.busy) {return;}
    this.activeMessage = null;
    this.active = decision;
    if (this.draftId !== decision.id) {
      this.message = '';
      this.optionNumber = null;
      this.draftId = decision.id;
    }
    this.error = '';
  }

  openMessage(message: HumanMessage): void {
    if (this.busy) {return;}
    this.active = null;
    this.activeMessage = message;
    this.error = '';
  }

  acknowledge(): void {
    const message = this.activeMessage;
    if (!message || this.busy) {return;}
    this.busy = true;
    this.requests.add(this.api.acknowledge(message).subscribe({
      next: () => {
        this.busy = false;
        this.messages = this.messages.filter(item => item.id !== message.id);
        this.activeMessage = null;
      },
      error: () => {
        this.busy = false;
        this.error = 'Could not acknowledge the message. Please retry.';
      }
    }));
  }

  showField(): void {
    if (!this.busy) {this.active = null;}
  }

  submit(): void {
    const decision = this.active;
    if (!decision || this.busy || (decision.choiceOptions?.length && this.optionNumber === null)) {return;}
    const slot = this.slotKey;
    this.busy = true;
    this.error = '';
    this.requests.add(this.api.reply(decision.id, decision.playerSeat, slot, this.message,
      this.optionNumber).subscribe({
      next: () => {
        this.busy = false;
        if (slot === this.slotKey) {
          this.decisions = this.decisions.filter(item => item.id !== decision.id);
          this.active = null;
          this.draftId = null;
        }
      },
      error: () => {
        this.busy = false;
        this.error = 'Could not send the decision response. Check the game and retry.';
      }
    }));
  }

  playerName(seat: number): string {
    return this.players.find(player => player.playerId === seat)?.name ?? `Player ${seat}`;
  }

  describe(option: ChoiceOption): string {
    switch (option.kind) {
    case 'DRAW': return `Draw ${option.amount} cards`;
    case 'SCRY': return `Scry ${option.amount}`;
    case 'SURVEIL': return `Surveil ${option.amount}`;
    case 'TREASURE': return `Create ${option.amount} Treasure tokens`;
    case 'TOKENS': return `Create ${option.amount} ${option.power}/${option.toughness} ${option.name} tokens`;
    case 'COUNTERS': return `Add ${option.amount} ${option.counterType} counters`;
    case 'SEARCH': return `Search for ${option.amount} cards${option.types?.length ? ' (' + option.types.join(', ') + ')' : ''}`;
    }
  }

  private startPolling(): void {
    this.polling.unsubscribe();
    const slot = this.slotKey;
    if (!slot) {return;}
    this.polling = timer(0, 5000).pipe(exhaustMap(() => {
      if (!this.control.ready()) {return of({ decisions: [], messages: [] });}
      const seats = this.control.admin()
        ? this.control.settings()?.adminControlledSeats ?? []
        : this.control.playerSeat() === null ? [] : [this.control.playerSeat()!];
      return (seats.length ? forkJoin(seats.map(seat => forkJoin({
        decisions: this.api.pending(seat), messages: this.api.messages(seat)
      }))).pipe(map(results => ({
        decisions: results.flatMap(result => result.decisions),
        messages: results.flatMap(result => result.messages).filter(message => message.slotKey === slot)
      }))) : of({ decisions: [], messages: [] })).pipe(catchError(() => {
        if (slot === this.slotKey) {this.error = 'Could not load player messages and decisions.';}
        return EMPTY;
      }));
    })).subscribe(result => {
      if (slot !== this.slotKey || this.busy) {return;}
      this.error = '';
      this.decisions = result.decisions;
      this.messages = result.messages;
      if (this.active && !this.decisions.some(item => item.id === this.active?.id)) {this.active = null;}
      if (this.activeMessage && !this.messages.some(item => item.id === this.activeMessage?.id)) {this.activeMessage = null;}
    });
  }
}
