import { Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from '@angular/core';
import { EMPTY, Subscription, catchError, exhaustMap, forkJoin, map, of, timer } from 'rxjs';
import { Player } from '../../../entities/Player';
import { ChoiceOption, GameMessage, OrchestratorDecision } from '../../../services/ActiveGameAdministrationApiService';
import { HumanDecisionApiService, HumanMessage } from '../../../services/HumanDecisionApiService';
import { PlayerControlService } from '../../../services/PlayerControlService';
import { isExpectedEmptyNotificationError } from '../../shared/game-notification.directive';

const sameMessage = (first: HumanMessage, second: HumanMessage) =>
  first.id === second.id && !!first.notice === !!second.notice;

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
  conversations: Record<number, GameMessage[]> = {};
  conversationSeats: number[] = [];
  selectedConversationSeat: number | null = null;
  conversationOpen = false;
  conversationText = '';
  conversationParentId: number | null = null;
  conversationBusy = false;
  conversationError = '';
  private polling = new Subscription();
  private conversationPolling = new Subscription();
  private requests = new Subscription();
  private started = false;
  private draftId: number | null = null;
  private conversationGeneration = 0;

  constructor(private readonly api: HumanDecisionApiService, readonly control: PlayerControlService) {}

  ngOnInit(): void {
    this.started = true;
    this.startPolling();
    this.startConversationPolling();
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
      this.conversations = {};
      this.conversationSeats = [];
      this.selectedConversationSeat = null;
      this.conversationOpen = false;
      this.conversationText = '';
      this.conversationParentId = null;
      this.conversationBusy = false;
      this.conversationError = '';
      if (this.started) {
        this.startPolling();
        this.startConversationPolling();
      }
    }
  }

  ngOnDestroy(): void {
    this.polling.unsubscribe();
    this.conversationPolling.unsubscribe();
    this.requests.unsubscribe();
  }

  selectConversationSeat(seat: number | null): void {
    this.selectedConversationSeat = seat;
    this.conversationText = '';
    this.conversationParentId = null;
  }

  conversationMessages(seat: number): GameMessage[] {
    return this.conversations[seat] ?? [];
  }

  unansweredConversations(): number {
    return Object.values(this.conversations).flat().filter(message =>
      message.sender === 'ADMIN' && message.status === 'SENT' && message.responseRequired !== false).length;
  }

  sendConversation(): void {
    const seat = this.selectedConversationSeat;
    const slot = this.slotKey;
    if (seat === null || !this.conversationText.trim() || this.conversationBusy) {return;}
    this.conversationBusy = true;
    this.conversationGeneration++;
    this.conversationError = '';
    this.requests.add(this.api.sendConversation(seat, slot, this.conversationText, this.conversationParentId)
      .subscribe({
        next: message => {
          this.conversationBusy = false;
          if (slot !== this.slotKey || seat !== this.selectedConversationSeat) {return;}
          const current = this.conversations[seat] ?? [];
          this.conversations[seat] = [...current.map(item =>
            item.id === message.parentId ? { ...item, status: 'ANSWERED' as const } : item), message];
          this.conversationText = '';
          this.conversationParentId = null;
        },
        error: () => {
          this.conversationBusy = false;
          if (slot === this.slotKey) {
            this.conversationError = 'Could not send the message. Check the game and retry.';
          }
        }
      }));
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
        this.messages = this.messages.filter(item => !sameMessage(item, message));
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
        decisions: this.api.pending(seat, slot), messages: this.api.messages(seat), notices: this.api.notices(seat)
      }))).pipe(map(results => ({
        decisions: results.flatMap(result => result.decisions),
        messages: results.flatMap(result => [...result.messages, ...result.notices])
          .filter(message => message.slotKey === slot)
      }))) : of({ decisions: [], messages: [] })).pipe(catchError(error => {
        if (slot === this.slotKey) {
          const expectedEmpty = isExpectedEmptyNotificationError(error,
            this.decisions.length > 0 || this.messages.length > 0 || !!this.active || !!this.activeMessage);
          if ([404, 409].includes(error?.status)) {
            this.decisions = [];
            this.messages = [];
            this.active = null;
            this.activeMessage = null;
            this.conversations = {};
            this.conversationSeats = [];
            this.conversationOpen = false;
            this.selectConversationSeat(null);
            this.conversationGeneration++;
            this.error = 'The active game changed. Reload the game to view player messages and decisions.';
          } else {
            this.error = 'Could not load player messages and decisions.';
          }
          if (expectedEmpty) {this.error = '';}
        }
        return EMPTY;
      }));
    })).subscribe(result => {
      if (slot !== this.slotKey || this.busy) {return;}
      this.error = '';
      this.decisions = result.decisions;
      this.messages = result.messages;
      if (this.active && !this.decisions.some(item => item.id === this.active?.id)) {this.active = null;}
      const active = this.activeMessage;
      if (active && !this.messages.some(item => sameMessage(item, active))) {this.activeMessage = null;}
    });
  }

  private startConversationPolling(): void {
    this.conversationPolling.unsubscribe();
    const slot = this.slotKey;
    if (!slot) {return;}
    this.conversationPolling = timer(0, 5000).pipe(exhaustMap(() => {
      const generation = this.conversationGeneration;
      if (!this.control.ready()) {return of({ generation, results: [] });}
      const seats = this.allowedConversationSeats();
      return (seats.length ? forkJoin(seats.map(seat => this.api.conversation(seat).pipe(
        map(result => ({ seat, result }))))) : of([])).pipe(map(results => ({ generation, results })), catchError(error => {
        if (slot === this.slotKey) {
          this.conversationError = isExpectedEmptyNotificationError(error,
            Object.values(this.conversations).some(messages => messages.length > 0))
            ? '' : 'Could not load text conversations.';
          if ([401, 403, 404, 409].includes(error?.status)) {
            this.conversations = {};
            this.conversationSeats = [];
            this.selectConversationSeat(null);
          }
        }
        return EMPTY;
      }));
    })).subscribe(({ generation, results }) => {
      if (slot !== this.slotKey || this.conversationBusy || generation !== this.conversationGeneration) {return;}
      const allowed = this.control.ready() ? this.allowedConversationSeats() : [];
      if (results.some(entry => !allowed.includes(entry.seat))) {
        this.conversations = {};
        this.conversationSeats = [];
        this.selectConversationSeat(null);
        return;
      }
      if (results.some(entry => entry.result.slotKey !== slot)) {
        const hasOutstanding = Object.values(this.conversations).some(messages => messages.length > 0)
          || results.some(entry => entry.result.messages.length > 0);
        this.conversations = {};
        this.conversationSeats = [];
        this.selectConversationSeat(null);
        this.conversationError = hasOutstanding
          ? 'The active game changed. Reload the game to view conversations.' : '';
        return;
      }
      this.conversationSeats = results.map(entry => entry.seat);
      this.conversations = Object.fromEntries(results.map(entry => [entry.seat, entry.result.messages]));
      if (this.selectedConversationSeat !== null && !this.conversationSeats.includes(this.selectedConversationSeat)) {
        this.selectConversationSeat(null);
      }
      this.conversationError = '';
    });
  }

  private allowedConversationSeats(): number[] {
    const allowed = this.control.admin()
      ? this.control.settings()?.adminControlledSeats ?? []
      : this.control.playerSeat() !== null ? [this.control.playerSeat()!]
        : this.control.hasProtectedSeats() ? [] : this.players.filter(player => player.humanPlayer)
          .map(player => player.playerId);
    return allowed.filter(seat => this.players.some(player => player.playerId === seat && player.humanPlayer));
  }
}
