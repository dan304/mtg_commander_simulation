# Messaging with AI, prototype task for very basic message exchanges.

## Goal

Send the text from **Message** to a local Ollama model for the selected AI seat. Show its response as a **Move** in the existing administration queue. No game mechanics or game-state context will be sent to the model.
We expect to be able to send messages to different locally installed models, qwen 3.6, qwen4, gemma4, whichever is currently assigned as the model for the target player.

## Implementation tasks

1. **Add Ollama configuration and client**
   - Configure the local Ollama URL, model name and connection/request timeouts.
   - if possible, we want the admin to choose for each player (in the deck assignement view), which model of AI from ollamas local installed list should be contacted for each player
   - Send the message unchanged to Ollama’s non-streaming [`/api/generate`](https://docs.ollama.com/api/generate) endpoint.
   - Validate the response; report unavailable models, timeouts, malformed responses and empty or oversized text. Do not silently truncate responses.

2. **Add a basic Java orchestrator service**
   - Validate that a saved active game exists, the selected seat is AI-controlled, and the message is nonblank and within the supported length.
   - Capture the active game and seat, call Ollama **without holding a database transaction**, then verify that the active game and seat are still valid.
   - On success, create one queue item with `kind: MOVE`, the selected sender seat, an empty cards list and the model response as the comment.
   - Reuse the validation and persistence patterns in `AiAdminQueueService.java`. Do not execute the generated text as a game action.

3. **Implement the admin endpoint**
   - Implement the existing frontend’s `POST /api/admin/ai/messages` contract: `{ targetSeat, message }`.
   - Keep existing human-admin session and CSRF protection.
   - Return HTTP 202 after a pending queue item is stored; expose completion or actionable failure through the queue. Avoid automatic retries that could create duplicate moves.

4. **Complete the administration UI**
   - Update `active-game-administration.component.ts` to show sending, success and failure states while preserving the draft on failure.
   - Refresh the moves queue after success rather than requiring the user to wait for its 10-second poll.
   - Remove the outdated “delivery not implemented” message for this input. Existing queue-thread replies will remain **saved but not delivered** in this initial scope.

5. **Test and document**
   - Test validation, selected-seat routing, Ollama request/response handling, failures, active-game changes during a request, and queue persistence using a local mock HTTP server.
   - Test the authenticated endpoint, CSRF enforcement and frontend success/error states. Extend the existing queue integration tests.
   - Document local Ollama setup, model configuration, limitations and a manual end-to-end check.

**Initial conversation behavior:** each textarea submission is a separate prompt; prior exchanges are not automatically included as context. Requests can run concurrently and complete out of order. See [AI messaging setup](./AI_Messaging_Setup.md) for configuration, timeouts and recovery.

-------------------------------------------------

Expansion on the orchestrator, full on capabilities for an AI agent to play full turns with all information necessary available

# Commander AI Orchestrator Design Document (Revised Version)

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

A Path to Exile follow-up decision is generated.

Decision ownership temporarily moves to Player 3.

Player 3 chooses a basic land.

Administrator validates.

Backend updates battlefield.

Another trigger is discovered.

Player 1 receives a new decision.

Player 1 chooses:

Draw a card.

Administrator approves.

Private hand information updates.

Recent event log updates.

Decision ownership returns to Player 2.

Player 2 re-evaluates the board and chooses either another action or combat.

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
"green": 0
}
Threat Assessment Cache

Potentially AI-maintained.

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