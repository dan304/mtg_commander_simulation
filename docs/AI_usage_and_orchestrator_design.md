Expansion on the orchestrator, full on capabilities for an AI agent to play full turns with all information necessary available

# Commander AI Orchestrator Design Document (Revised Version)

## Implementation progress

Only verified, narrowly scoped items are checked. The orchestrator is **not yet ready for use**.

- [x] Define game-scoped decision queue and history entities and a schema migration.
- [x] Permit multiple pending decisions per seat; preserve decision creation time when recording a rejection.
- [x] Keep pending decisions isolated when switching between saved games.
- [x] Require a human admin session and CSRF protection for the new orchestrator and action HTTP routes.
- [x] Validate the action-request player key and resolve its seat rather than assuming seat 1.
- [x] Assemble the requested seat's hand without including another seat's hand; identify the decision owner separately from the active turn player.
- [x] Include the saved public board, life totals and public zones in decision and direct admin-message prompts using face-down-safe projections.
- [x] Include bounded, game- and seat-scoped decision reviews and previously revealed information in prompts, identified as historical rather than current game events.
- [x] Deliver an explicitly selected AI decision asynchronously, with retry after a model failure and recovery of interrupted deliveries.
- [x] Use seat-scoped conversation entries and summaries in AI prompts; do not include another seat's private message when sharing an admin reply.
- [x] Provide admin controls for creating and routing AI decisions and recording supported responses without claiming to execute game actions.
- [x] Show individual access requests in the administration queue, including unexpired pending requests from before the migration.
- [x] Draft an allow/deny decision and optional reason locally; submit it separately with a server-validated 1-99 quantity and a scoped, single-use lease.
- [x] Route decisions to human players and AI models, persist their responses, and resume interrupted chains.
- [x] Add optional per-human-seat four-digit PIN login in Deck Assignment; show each generated PIN once to the authenticated admin and store only its hash. Deck Assignement can be renamed to Player Config, this is also where checkboxes , one per Player , allow the admin to set if that human player needs to use a pin (displayed next to it in a read only field after clicking the checkbox). if that new checkbox is not checked, no PIN required for use of the game UI and its given information in the frontend
- [x] Enforce protected-seat access for game data and actions on the server while preserving the default shared-device mode.
- [ ] Complete public game context, recent events, conversation history, and reliable playable-card and mana information.
- [ ] Implement action proposal validation, admin review, rejection feedback, and execution of approved actions.
- [ ] Integrate batched, parameter-bound lease requests into the administration queue and send decisions only on explicit submission.
- [ ] Enforce the orchestrator-only, self-scoped tool boundary end to end; keep player API keys away from AI models and participants.
- [ ] Preserve decision chains across save/load and verify the full multi-player MVP scenario.

The existing implementation and completion summary documents describe intended functionality and contain
claims that have not yet been verified. Unsupported decision delivery and action execution currently
return an explicit error rather than claiming success.

Older conversation summaries are retained in the database but excluded from prompts and the summary
editor because their source messages may not have been seat-scoped. A new summary can be generated once
enough seat-scoped history exists, or the administrator can enter a replacement. Applying the new schema migration
is required. An isolated PostgreSQL 15 upgrade test covers the orchestrator migrations and pending-request
backfill with representative existing records; an upgrade of a real backup has not been tested.
To repeat the isolated test in PowerShell, set `$env:RUN_POSTGRES_MIGRATION_TEST='true'` and run
`mvn -pl webapp -am "-Dtest=PostgresOrchestratorMigrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test`.
It requires Docker and a local PostgreSQL 15 image; it does not modify the active database.

Decision and direct admin-message prompts describe the saved game, not unsaved browser changes. They include public zone cards and
counts, the decision owner's hand and face-down foretold cards, and up to ten of that seat's reviews and
twenty of its recorded reveals. Reveals may be stale. Public event history, playable-card legality, mana
availability and stack size remain unavailable rather than being inferred.

Human players use their own player area and interaction menu on `/cmdgame`; ordinary moves remain
drag-and-drop and do not require a separate announcement. Future orchestrator-backed interactions
use the seat associated with that menu and the clicked on option (scry, draw cards, etc...) and resolve its player identity internally, without asking the
human player to enter an API key. The interaction menu will be expanded in a later step.
Shared-device play requires no login by default. When an administrator enables login for a human seat,
the generated four-digit PIN should be shown once and stored as a hash; a forgotten PIN must be
regenerated. The game-state API now projects private deck and hand zones for seats that are not the authenticated
protected seat. Protected-seat saves merge only the authenticated player's submitted state into the
saved game. Unauthenticated mutations are blocked while PIN-protected seats exist, and token/stack
actions are restricted to the authenticated seat or the administrator. Default shared-device mode is
preserved while no human seat has PIN protection enabled.

Single-request approvals from the queue grant one use for ten minutes. The request's scope, target,
zone and filter are bound server-side; a hand-view lease reveals the whole hand rather than limiting
the number of cards. An approval or denial is saved for the requesting seat's next prompt, but does
not automatically wake the AI. Clearing the queue removes notifications, not the underlying access
requests; outstanding requests remain available in Endpoints Overview. Batched requests, automatic
delivery, and the orchestrator-only tool boundary remain unimplemented.
Action proposals are now validated against the saved game for hand membership, battlefield targets,
owned attackers, supported phases and trigger choices. Rejections require a reason and persist the
proposal in decision history while sending rejection feedback to the queue. Approved proposal execution
still returns an explicit not-implemented response and does not claim that game state changed.

## Purpose

The purpose of this orchestrator is not to create a fully autonomous Magic: The Gathering rules engine.

Instead, the orchestrator exists to coordinate communication between:

- Four Commander player slots
- A human administrator (judge/game master)
- An existing Java Spring Boot Commander Simulation Backend

Each of the four player slots may be controlled either by:

- A human player
- An AI agent

The default configuration for most games is expected to be:

- Player 1: Human
- Player 2: AI
- Player 3: AI
- Player 4: AI

However, the architecture must be designed so that any player slot can be controlled by either a human or an AI without requiring changes to the orchestration layer.

Examples:

Configuration A:

Player 1 = Human  
Player 2 = AI  
Player 3 = AI  
Player 4 = AI

Configuration B:

Player 1 = AI  
Player 2 = Human  
Player 3 = Human  
Player 4 = AI

Configuration C:

Player 1 = Human  
Player 2 = Human  
Player 3 = Human  
Player 4 = Human

The orchestrator should support all combinations.

The orchestrator's primary responsibility is to enforce information boundaries, provide relevant game context, maintain player memories, and securely execute backend API requests.

The orchestrator must assume that language models are not trusted entities. Even when acting honestly, they may hallucinate, forget information, misunderstand game states, or accidentally attempt illegal actions.

Therefore:

- The backend remains the source of truth.
- The human administrator remains the final authority on game rules and card effects.
- Human and AI controlled player slots participate through the same decision system.
- AI players merely propose actions and strategic decisions.

---

# Additoíonal Idea for frontend / Admin UI:
 I want the lease/access system implemented into the existing message/decision queue. When a player sends an access request for one endpoint, the access request  should appear as a message with light green background in the message queue. 
 The Admin should be able to have a panel of actions attached under such a request message , to click on an allow (green) or a deny button (red) , optionally have a one line textfield under these there to add reasonnig, mostly to deny an access request ... And of course an Arrow Icon -only Button to send the response back to the AI, clicking allow or disallow by itself will never send the admin response back. Also a number field (2 digits max, 1-99 ) next to the buttons, in case the AI requested the correct access to the action, (e.g. draw cards) , but did not request the correct amount (e.g. should be allowed to draw 3 cards, tried to request using the action for 6, a.k.a blatant cheating) . To counteract such detailed cheating, access leases to protected api endpoints need to also optionally be bound to specific parameters that specify the amount of times an action is taken (e.g. draw 3 , sry 5, surveil 2, explore 6, discard cards from opponent hand 4. you get the idea) .

Also, these access request messages could combine access request to multiple different actions in one and the same message from the AI player. If that is the case, the request for each action must be able to be decided with a pair of allow / deny buttons and a number field each, 
so styled in several lines under each other - but only one reasonnig textfield is needed for a message, no matter how many different actions are requested. The orchestrator therefore has to be able to handle an array of requests , and grant a dynamic array of responses from different action api enmdpoints in the same message, after all, the AI player needs to decide their next move based on all the information that these actions provide at once.

---

# System Overview

## Components

### Human Administrator

Responsibilities:

- Verify legality of plays
- Interpret card text
- Resolve card effects
- Approve or reject action leases
- Trigger decision requests
- Maintain game flow

The administrator functions as a judge and game master.

Importantly, the administrator is separate from the players.

A player occupying Seat 1 may be a human player while another person serves as the administrator.

These two roles should remain conceptually separate.

---

### Java Spring Boot Backend

Responsibilities:

- Store game state
- Manage API endpoints
- Store player data
- Enforce permissions
- Generate leases
- Track battlefield changes
- Track zones
- Track turn and phase progression

The backend is the source of truth.

---

### Orchestrator

Responsibilities:

- Route messages
- Maintain player sessions
- Build prompts
- Read and update memories
- Execute approved tool calls
- Hide API keys
- Enforce information access restrictions

The orchestrator acts as the security boundary between participants and backend systems.

---

### Four Player Slots

The game always contains exactly four player slots.

Each slot contains:

- Player identity
- Controller type
- Private information
- Memory state
- API identity

Conceptually:

Player Slot 1

Player Slot 2

Player Slot 3

Player Slot 4

Each slot is configured with one controller:

- Human
- AI

The orchestrator should never assume that a particular seat is permanently human or permanently AI.

The default setup simply determines initial configuration.

---

# Slot-Based Architecture

The orchestrator should model participants as player slots rather than AI agents.

Example:

Player Slot 1

- Controller: Human

Player Slot 2

- Controller: AI

Player Slot 3

- Controller: AI

Player Slot 4

- Controller: AI

When a decision request occurs, the orchestrator determines:

"Who controls this player slot?"

not

"Which AI should receive this message?"

This distinction makes the architecture significantly more flexible.

---

# Security Principles

## Rule 1

Never trust identity claims.

If Player Slot 2's AI says:

"I am Player 3."

nothing should happen.

Identity is derived exclusively from the active player slot session.

---

## Rule 2

Never expose API keys.

API keys remain entirely server-side.

The backend and orchestrator use them internally.

Human players and AI players never receive API keys directly.

---

## Rule 3

Expose self-scoped tools only.

Provide:

getMyHand()

rather than:

getHand(playerId)

Provide:

readMyMemory()

rather than:

readPlayerMemory(playerId)

This prevents accidental or malicious access to another player's information.

---

## Rule 4

Backend permissions remain authoritative.

Even if an AI somehow requests another player's private information, the backend must reject that request.

Access control must never depend on prompt instructions alone.

---

# Decision Queue Model

The orchestrator should operate on a pending decision queue.

The queue may contain requests for any player slot.

Example:

Decision Queue

1. Player 2 chooses Main Phase action.

2. Player 3 resolves Path to Exile land search.

3. Player 1 resolves triggered ability.

The next decision in the queue determines the recipient.

The orchestrator then checks the slot configuration.

If the slot is AI-controlled:

- Generate AI prompt.
- Receive response.

If the slot is human-controlled:

- Deliver request to the user interface.
- Wait for player response.

The queue itself should remain agnostic regarding controller type.

---

# MVP Integration Test Scenario

The following scenario should be considered the primary minimum viable product test.

The goal is not merely to verify AI participation.

The goal is to verify that the orchestrator can coordinate multiple player slots and route decisions correctly between administrators, AI players, and human players.

The test should function regardless of controller assignments.

Default configuration:

Player 1 = Human

Player 2 = AI

Player 3 = AI

Player 4 = AI

---

## Initial State

Turn:

Player 2

Phase:

Main Phase 1

Public Battlefield:

Player 3 controls a creature with Indestructible.

Player 1 controls an enchantment that triggers whenever a creature leaves the battlefield.

---

## Event Sequence

Player 2 is asked for an action.

Player 2 proposes:

Cast Murder targeting the indestructible creature.

Administrator rejects.

Reason:

The target has Indestructible.

Player 2 receives updated information.

Player 2 proposes:

Cast Path to Exile.

Administrator approves.

Creature becomes exiled.

Backend updates public state.

By the administrator disccovered: a Path to Exile follow-up decision is needed , admin writes  message about this including a new decision and sends this to Player 3.

Decision ownership temporarily moves to Player 3.

Player 3 chooses a basic land.

Administrator validates.

Backend updates battlefield.

Another trigger is discovered by the Admin, Admin writes a decision type message to Player 1 about being able to generate a token, or draw 1 card.

Player 1 receives that new decision message.

Player 1 chooses:

Draw a card.

Administrator approves that decision response from Player 1.

Private hand information updates for Player 1 after card draw.

Recent event log updates.

Decision ownership returns to Player 2.

Player 2 re-evaluates the board and chooses either another action or go ahead to next phase, combat phase.

Turn continues.

---

# Success Criteria

The MVP succeeds when:

- Four player slots can coexist.
- Any player slot can be human-controlled.
- Any player slot can be AI-controlled.
- Private information remains isolated.
- API keys never reach participants.
- Action approval and rejection function correctly.
- Decision ownership can move between players during another player's turn.
- Triggered abilities can create new decision requests.
- Public state updates propagate correctly.
- AI memory remains persistent.
- Human players and AI players use the same decision routing system.
- Interrupted action chains can be resumed correctly.
- The active turn may belong to one player while another player temporarily owns the next decision.

---

# Final Architectural Conclusion

The orchestrator should not be viewed as an AI management system.

Instead, it should be viewed as a Commander Table Coordinator.

The table always contains four player slots.

Each slot may be controlled by either a human or an AI.

The backend stores reality.

The administrator interprets card effects and enforces rules.

The orchestrator controls permissions, identity, context assembly, memory updates, and decision routing.

Human players and AI players participate through the same workflow.

The AI's responsibility remains:

Observe.

Evaluate.

Propose.

Adapt.

This architecture minimizes information leakage, prevents cheating, supports mixed human/AI Commander games, and remains fully compatible with a human-led interpretation of card effects while avoiding the impossible task of implementing every Magic card interaction in software.



#Thoughts about API Endpoints, not necessarily replacing what is already implemented: 

1. Public Game State APIs

Visible to all players.

These are likely called constantly.

Game Overview
GET /api/game/{gameId}/state/summary


Response:

{
"turnNumber": 7,
"activePlayer": 2,
"phase": "MAIN_PHASE_1",
"stackSize": 0
}
Life Totals
GET /api/game/{gameId}/players/life

Response:

{
"player1": 35,
"player2": 28,
"player3": 14,
"player4": 40
}
Battlefield
GET /api/game/{gameId}/battlefield

Response:

{
"players": [
{
"playerId": 1,
"permanents": [...]
}
]
}

Battlefield Compact

Likely the main endpoint for AI agents.

GET /api/game/{gameId}/battlefield/compact

Response:

{
"player1": {
"creatures": 4,
"artifacts": 2,
"enchantments": 1
},
"player2": {
"creatures": 3,
"artifacts": 1
}
}

Much cheaper for token usage.

Recent Events
GET /api/game/{gameId}/events/recent

Response:

[
"Player 2 cast Path to Exile.",
"Player 3 searched a Plains.",
"Player 1 drew a card."
]

This may become one of the most important AI APIs.

2. Private Player Information APIs

These require player identity.

The backend derives identity from API credentials.

Get My Hand
GET /api/player/me/hand

Response:

{
"cards": [
"Swords to Plowshares",
"Island",
"Sol Ring"
]
}


Notice:

/me/


not

/player/3/
Get My Playable Cards
GET /api/player/me/playable-cards

Response:

{
"cards": [
"Arcane Signet",
"Lightning Bolt"
]
}

This endpoint could save thousands of tokens.

My Mana Base
GET /api/player/me/mana

Response:

{
"white": 2,
"blue": 3,
"black": 1,
"red": 0,
"green": 0,
"colourless": 1
}
Threat Assessment Cache

Potentially AI-maintained, updated when prompted at start of turn by admin message template.

GET /api/player/me/threat-assessment

Response:

{
"highestThreat": 1,
"notes": [...]
}
3. Action Proposal APIs

These are extremely important.

The AI never directly changes game state.

It proposes actions.

Request Cast Spell
POST /api/actions/request-cast-spell

Request:

{
"cardName": "Path to Exile",
"targetPermanentId": 173
}

Response:

{
"leaseId": "abc123",
"status": "PENDING_ADMIN_REVIEW"
}
Request Attack
POST /api/actions/request-attack

Request:

{
"attackers": [
11,
12
],
"targetPlayer": 4
}
Request End Phase
POST /api/actions/request-phase-advance


Request:

{
"targetPhase": "COMBAT"
}
Request Trigger Choice

Useful for:

Choose draw card
or create treasure
POST /api/actions/request-choice

Request:

{
"choiceId": 91,
"selectedOption": "DRAW_CARD"
}
4. Memory APIs

I would move away from txt files eventually.

The AI can still think in "documents", but backend storage is better.

Read My Memory
GET /api/player/me/memory

Response:

{
"strategy":
"...",

"threatAssessment":
"...",

"notes":
"..."
}
Append Memory
POST /api/player/me/memory

Request:

{
"entry":
"Player 1 is becoming dangerous due to card advantage."
}
Summarize Old Memory

Potential future API.

POST /api/player/me/memory/compress

This lets your orchestrator keep memory token-efficient.

5. Administrative APIs

Only judge/admin.

Approve Action
POST /api/admin/leases/{leaseId}/approve
Reject Action
POST /api/admin/leases/{leaseId}/reject

Request:

{
"reason":
"Target is Indestructible."
}

New Orchestrator-Specific APIs

These don't belong to MtG directly.

They're communication APIs.

Create Decision Request

Admin:

POST /api/orchestrator/decisions

Request:

{
"playerId": 3,
"reason": "Path to Exile resolution",
"message":
"Choose a basic land."
}
Get Pending Decisions
GET /api/orchestrator/decisions/pending

Response:

[
{
"decisionId": 101,
"playerId": 3
}
]
Resolve Decision
POST /api/orchestrator/decisions/{id}/resolve

One Database Addition I'd Strongly Recommend

A table like:

CREATE TABLE pending_decisions
(
id BIGSERIAL PRIMARY KEY,

    game_id BIGINT,
 
    player_id BIGINT,
 
    decision_type VARCHAR(100),
 
    decision_reason TEXT,
 
    status VARCHAR(50),
 
    created_at TIMESTAMP
);


Because your example with Path to Exile shows that the orchestrator is fundamentally managing decision ownership, not merely turns.

The moment Player 2 exiles a creature and Player 3 must choose a land, decision ownership temporarily leaves the active player. A pending_decisions table becomes the backbone that allows the human administrator, AI agents, and human players to participate in the same workflow regardless of whose turn it currently is. For the architecture you've described, this table may end up being more important than the actual turn-tracking table.

#Maybe separate Queue and History (?)

Instead of one table:

pending_decisions

I would eventually evolve toward:

decision_queue


and

decision_history
decision_queue

Only active items.

Example:

id
game_id
player_id
status
reason
created_at

Status:

PENDING
WAITING


Once resolved:

DELETE

or move to history.

decision_history

Permanent audit trail.

Example:

id
game_id
turn_number
phase
player_id
decision_type
reason
decision_text
result
created_at
resolved_at


Example record:

Turn 7

Player 3

Decision:
Choose basic land from Path to Exile

Chosen:
Plains

Result:
Approved

Now you have a complete record.

Game Save Support

Since your application already has save slots, every table should probably include:

game_session_id

or

save_slot_id

If Game A is saved:

Commander Campaign Save 1

and later loaded:

You probably want:

decision_queue

to be restored as well.

Imagine:

Player 3
still owes
a basic land choice.


after a reload.

Deleting pending decisions would break that.****

What the AI Actually Needs

The AI does not need the full decision history.

Important distinction.

For AI context I would send:

Recent Event Log

perhaps:

last 10 events

or

last 2 turns

maximum.

Example:

Player 2 exiled Atraxa.

Player 3 searched Plains.

Player 1 drew a card.

Player 4 cast Cultivate.

That's enough.

Because you have a human judge, I'd introduce:

decision_origin

Possible values:

PLAYER_ACTION
CARD_TRIGGER
ADMIN_REQUEST
STACK_RESOLUTION
PHASE_CHANGE

Your example becomes:

Player 3
Decision Origin:
CARD_TRIGGER

Reason:
Path to Exile Resolution

Later this will make debugging and replaying games dramatically easier because you can immediately see why a decision request existed.