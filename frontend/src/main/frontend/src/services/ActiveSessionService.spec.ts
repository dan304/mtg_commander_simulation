import { ActiveSessionService, ActiveSessionState } from './ActiveSessionService';

function emit(source: jasmine.SpyObj<EventSource>, data: string): void {
  const listener = source.addEventListener.calls.allArgs().find(args => args[0] === 'session')?.[1];
  if (!listener) {throw new Error('The session listener was not registered.');}
  const event = new MessageEvent('session', { data });
  if (typeof listener === 'function') {listener.call(source, event);}
  else {listener.handleEvent(event);}
}

describe('ActiveSessionService', () => {
  let source: jasmine.SpyObj<EventSource>;
  let service: ActiveSessionService;

  beforeEach(() => {
    source = jasmine.createSpyObj<EventSource>('source', ['addEventListener', 'close']);
    spyOn(window, 'EventSource').and.returnValue(source);
    service = new ActiveSessionService();
  });

  it('shares a credentialed stream, delivers session snapshots and closes after the last subscriber', () => {
    const received: ActiveSessionState[] = [];
    const first = service.changes.subscribe(state => received.push(state));
    const second = service.changes.subscribe(state => received.push(state));
    emit(source, JSON.stringify({ interactionKey: '2:3', slotKey: 'save' }));
    expect(window.EventSource).toHaveBeenCalledTimes(1);
    expect(window.EventSource).toHaveBeenCalledWith(jasmine.stringMatching('/game/session-events'),
      { withCredentials: true });
    expect(received).toEqual([
      { interactionKey: '2:3', slotKey: 'save', connected: true },
      { interactionKey: '2:3', slotKey: 'save', connected: true }
    ]);
    first.unsubscribe();
    expect(source.close).not.toHaveBeenCalled();
    second.unsubscribe();
    expect(source.close).toHaveBeenCalledTimes(1);
  });

  it('invalidates disconnected or malformed streams and accepts a reconnect snapshot', () => {
    spyOn(console, 'warn');
    spyOn(console, 'error');
    const received: ActiveSessionState[] = [];
    const subscription = service.changes.subscribe(state => received.push(state));
    source.onerror?.call(source, new Event('error'));
    emit(source, '{"interactionKey":42,"slotKey":"save"}');
    emit(source, '{"interactionKey":null,"slotKey":null}');
    expect(received).toEqual([
      { interactionKey: null, slotKey: null, connected: false },
      { interactionKey: null, slotKey: null, connected: false },
      { interactionKey: null, slotKey: null, connected: true }
    ]);
    expect(console.warn).toHaveBeenCalled();
    expect(console.error).toHaveBeenCalled();
    subscription.unsubscribe();
  });

  it('delivers game versions and invalidates malformed versions', () => {
    spyOn(console, 'error');
    const received: ActiveSessionState[] = [];
    const subscription = service.changes.subscribe(state => received.push(state));
    emit(source, '{"interactionKey":"2:3","slotKey":"save","gameVersion":5}');
    emit(source, '{"interactionKey":"2:3","slotKey":"save","gameVersion":-1}');
    expect(received).toEqual([
      { interactionKey: '2:3', slotKey: 'save', connected: true, gameVersion: 5 },
      { interactionKey: null, slotKey: null, connected: false }
    ]);
    subscription.unsubscribe();
  });
});
