# TODO Tasks

This is the reconciled implementation backlog from every task-bearing file. When documents disagree, the newer and more specific sections take precedence:

1. The “Design Ideas for messages, decisions, actions, and the queue” section in [administration-player-api-exchange.md](tasks/administration-player-api-exchange.md) is the latest and most specific definition for communication-model work.
2. The detailed implementation and save/load requirements in [tasks_to_implement_player_admin_interaction_including_gui.md](tasks/tasks_to_implement_player_admin_interaction_including_gui.md) take precedence for human/AI dialogs and action parity.
3. The implementation-progress checklist in [AI_usage_and_orchestrator_design.md](tasks/AI_usage_and_orchestrator_design.md) is authoritative for what remains in the orchestrator itself.
4. The Relate/Neo4j decision and acceptance criteria in [neo4j_or_relate_db_for_ai.md](tasks/neo4j_or_relate_db_for_ai.md) define that backlog.
5. Older orchestrator summary documents are historical context only. Their TODO lists are retained below only where not superseded.

## P0: Replace the fragmented interaction model with the unified message/action design

### 1. Design and implement the general persisted message base

**In progress:** The `game_messages` base, text endpoints, server-side AI rate limiting,
administration threads, human conversations, seat-scoped AI conversation context, and
thread-preserving save/snapshot copying are implemented. Existing legacy workflow data was cleared from the confirmed local database as
requested; message templates were retained. The migration was tested against an isolated
PostgreSQL database, but has not yet been applied to the local database.

New admin text messages to AI seats trigger Ollama, using seat-specific context and summaries;
responses are stored in the same thread. Structured responses use the existing orchestrator's
action and access handlers. The existing decision, access, and legacy queue records remain
separate from the new model, and the new text rate limit does not cover legacy workflows.
Unifying those workflows remains work for the following tasks.

The existing human scry workflow now stores its complete editable layout and final card order
in the shared `actions` table, including migrated existing scry rows. Human and AI scry now
share layout validation, preview checks, and final deck ordering through `ScryActionService`.
New human scries also have shared message threads; their legacy queue delivery is retained
for compatibility. Administrator-authorized scries can prompt AI players through Ollama, and
lease-based AI scry persists its preview and proposed ordering in actions while retaining
separate administrator approval. Action
copying now preserves pending human scries and their partial arrangements in named saves,
Latest, and snapshots. Ordinary pending legacy admin requests and choices can also be copied.
Pending HUMAN_INTERACTION proposals no longer prevent saving: their complete request payloads,
card selections, and partitions survive ordinary saves, named saves, Latest, and snapshots.
Copies remap card IDs and their destination slot/version without executing the request.
Stale or unremappable requests remain pending for explicit resubmission; other unsupported
decision payloads are rejected rather than silently dropped. The new discard
backend uses shared messages and actions, but general decision routing remains a legacy workflow.
Surveil now shares scry's layout validation and execution, with persisted graveyard selections
instead of bottom-of-library movement. Human layouts and administrator-authorized AI choices
use shared messages/actions, including named saves, Latest, and snapshots. Protected-human
initial requests retain administrator approval, and older AI lease requests/choice approvals
remain compatibility paths whose execution now also uses the shared action service.

- [ ] Introduce a general-purpose persisted message model instead of relying on only queue items, decisions, replies, access records, and scry records.
  - [x] Persist a shared extensible text-message base with admin, human, and AI conversation endpoints.
  - [x] Include sent text messages in subsequent AI prompt and summary history, scoped to the game and player.
  - [ ] Move existing decision, access, action, and queue workflows onto the shared base (see tasks 2 onward).
  - [x] Deliver admin text to AI seats and persist generated replies in the original thread.
  - [x] Include the seat's summary and conversation history, process existing structured AI action calls, and expose failed delivery with retry.
  - [ ] Move decision routing and its results onto the shared message base rather than the legacy queue.
    - [x] Require the expected slot for human-player decision polling and clear stale notifications
      on an active-game mismatch.
    - [x] Publish active-session change events and handle reconnects, in-flight requests, and
      replacement sessions using the same slot; polling alone is not immediate.
- [x] Define the message fields: `text`, sender, recipient, `recipientPlayerId`, sent timestamp, `sessionId`, `messageStatus`, and `parentId`.
- [x] Use sender and recipient player enums for Player 1 through Player 4 and Administrator.
- [x] Define statuses `PENDING`, `SENT`, and `ANSWERED`.
- [x] Use `parentId` only for direct replies or continuation threads.
- [x] Leave `parentId` null for a new, unrelated gameplay topic, even when sent to the same player.
- [x] Allow basic admin/player text messages at any time.
- [x] Apply an AI-message cooldown of 15 seconds and a maximum of 6 messages per player per two minutes for the new text endpoint.
- [ ] Prevent spam without preventing explicit administrator prompts or required gameplay decisions across the unified workflows.
  - [x] Administrator text messages bypass the new AI text rate limit; human messages do not count toward it.
  - [x] AI replies to explicit administrator text prompts are not blocked by the unsolicited-message cooldown.
  - [ ] Preserve this distinction when decisions and other workflows move to the shared model.
- [x] Preserve parent and child links when saving/loading or copying a game.

**Acceptance criteria**

- [x] Frontend queue distinguishes separate text threads visually.
- [x] Text replies remain attached to the relevant parent chain.
- [x] New text topics begin a visually separate bubble/thread.
- [x] Switching games does not mix or apply old text threads.
- [x] New text-message rate limiting is enforced server-side, not only in UI code.
- [ ] Apply these guarantees to decisions and other workflows as they migrate.

### Game administration: message and decision list redesign

Use the [message queue mockup](tasks/game_admin_page_message_queue_frontend_mockup.png) as a
structural reference. Purple and black annotations explain behavior rather than representing UI
content; box and area colors have no specified meaning.

- [ ] Present a scrollable message and decision list on the left, with separate top-level threads
  for unrelated messages and responses grouped under their originating thread.
  - [x] In the current text queue, render the starting message wider than its replies; all replies
    in that thread have the same width, regardless of reply depth.
  - [ ] Apply the same structure and consistent reply widths to the unified message and decision list.
- [ ] Place a message editor to the right of the list, with a player-recipient dropdown and message
  content area.
- [ ] Add an editor area listing access leases and choice options one per line, with editing buttons
  and a dropdown beneath the list.
- [ ] Add a card area with an add control for attaching cards to the message.
- [ ] Provide an answer control for messages not sent by the administrator and a resend control
  for administrator messages.
- [ ] Provide appropriate cancel/invalidate (without a player retry), confirm/approve, and
  deny/dismiss controls for applicable messages and actions; implement their semantics with the
  unified decision and action workflows rather than treating the mockup annotations as labels.

### 2. Unify decisions under the message model

- Implement `Decision` as a message subtype or a persisted model linked to the shared message base.
- Add sender, recipient, session, timestamp, source card, optional target card, text, status, and response fields.
- Support the following distinctions:
  - Admin decisions inform or question a player.
  - Player decisions respond to regular messages or decisions.
  - `CHOICE` decisions offer multiple action options.
  - `SINGULAR` decisions offer or request one specific action.
- For `CHOICE`, require the player to choose exactly the offered option and submit the matching action response.
- For `SINGULAR`, issue or associate the already-authorized lease before the player acts.
- Do not require a separate access request for an admin-authorized singular action.
- Add explicit approve, deny, try-again, and dismiss outcomes for player decisions.
- Preserve source/target card identities and the action reason.

**Acceptance criteria**

- Both human and AI players receive the same decision semantics.
- UI delivery differs for humans, but server validation and result recording remain shared.
- Admin deny/try-again/dismiss behavior is visible and persistent.
- Stale decisions cannot execute against a newer card or game state.

### 3. Add the unified persisted Action model

- [ ] Create one `Action` entity/table rather than splitting actions across unrelated feature tables.
  - [x] Add the shared action entity/table, type and state fields, and migrate human scry rows without losing their persisted arrangements.
  - [x] Store the final human scry top/bottom arrangement on completion, including all inspected cards.
  - [x] Copy pending human scry layouts and remap their library-card and linked message IDs in
    named saves, Latest overwrites, and snapshots.
  - [x] Store discard requests, chosen card-instance IDs, state, and linked shared messages in actions.
  - [x] Persist AI scry previews, top/bottom selections, lease/use links, and completion in actions.
  - [x] Share scry card-membership validation, stale-preview checks, and deck-order application between humans and AI.
  - [x] Support `SCRY_CHOICE` orchestrator responses for administrator-authorized actions and preserve
    separate approval for lease-based choices; expired/revoked leases no longer keep the library locked.
  - [x] Automatically deliver a new administrator-authorized AI scry prompt through the shared message worker,
    including the player's usual conversation context and inspected card details.
  - [ ] Move other action workflows onto this table.
- [ ] Link every action to its message or decision.
  - [x] Link new human and AI scries to shared prompts and persist responses in their threads.
  - [ ] Remove the human legacy queue compatibility link and migrate historical links.
- Record actions initiated by both human frontend UI and AI/backend calls.
- [x] Persist an `ActionType` enum containing at least:
  - SCRY
  - SURVEIL
  - EXPLORE
  - DRAW
  - CREATE_TOKEN
  - SACRIFICE
  - SEARCH_IN_DECK
  - DISCARD
  - GAIN_LIFE
  - PAY_LIFE
  - RETURN_FROM_GRAVEYARD
  - BOUNCE
  - EXILE
  - DESTROY
  - COUNTERS
  - HAND_VIEW
  - LIBRARY_VIEW
- [x] Persist action state as:
  - `PROPOSED`
  - `LEASED`
  - `RESPONDED`
  - `COMPLETED`
  - `TRY_AGAIN`
  - `DISMISSED`
- Add action fields for amount and player/session scope.
- Add response fields for:
  - top-of-deck card IDs
  - bottom-of-deck card IDs
  - graveyard card IDs
  - chosen target card-instance IDs
  - search prefilter
  - target destination
  - token name/type/power/toughness/text
  - life amount and gain/loss choice
- Reference game-card instances rather than only catalog cards for selected game objects.
- Allow multiple cards and multiple action choices to be linked to the same message.
- Implement a shared `ActionService` with one method or one explicit subflow per action type.
- Add an appropriate human frontend dialog for every action type.

**Acceptance criteria**

- Any player action produces an auditable administration message.
- Action state transitions are persisted and atomic.
- A denied or invalidated action cannot later execute accidentally.
- Retrying creates no duplicate state changes.
- Save/copy/load preserves action references by remapping game-card and message IDs.

### 4. Model batched access requests and one combined response

- Allow an AI or human player to request multiple actions in one access-request message.
- Display each requested action separately in the admin queue.
- Give every action its own allow/deny controls.
- Add an optional quantity/amount field per action, constrained to 1-99 where applicable.
- Add one optional shared reasoning text field for the whole response.
- Bind approved actions to separate server-validated leases or shared singular-authority results.
- Send the combined response only when the administrator explicitly presses Send/Arrow.
- Never send a decision or grant when allow/deny is clicked alone.
- Support approved, denied, revised, and dismissed individual items in one response.

**Acceptance criteria**

- Multiple requests are not reduced into one undifferentiated approval.
- Each approval has scoped parameters and no hidden extra permissions.
- Amount changes are server-validated and reflected in the issued lease.
- The AI receives only the explicit response and cannot infer or execute ungranted actions.

### 5. Define TRY_AGAIN and Dismiss behavior precisely

- Add separate result semantics for:
  - Valid/approved action.
  - Denied action with reason.
  - Invalid submitted result that should be corrected.
  - Permanently dismissed action that must not execute.
- For `TRY_AGAIN`, preserve the original action and prompt and encourage a corrected response.
- For `DISMISSED`, end the workflow and record why it was invalid.
- Provide a grey X or equivalent dismiss control.
- Prevent automatic re-execution after a retry or dismissed response.

**Acceptance criteria**

- The queue clearly distinguishes dismissing a bad proposal from rejecting a valid proposal.
- Retry work can be sent/resend correctly.
- No duplicate lease or action is created.

## P0: Complete human and AI interaction parity

### Action workflow implementation and messaging checklist

**Baseline: 2026-12-27.** This inventory covers the non-scry workflows inspected in the
implementation. It supplements, rather than replaces, the detailed tasks below. Scry remains
tracked in tasks 3 and 6. An action enum entry, backend method, public event, or frontend
form alone does not mean an end-to-end workflow is complete.

**Messaging/queue status legend**

- **Not at all present:** no dedicated action request, response, or result messaging workflow.
- **Basic:** some persisted state, notifications, or public events exist, but no complete
  linked request/decision/action/result lifecycle.
- **Using legacy queue:** approval or delivery still depends on `DecisionQueueItem`,
  `AiAdminQueueItem`, or the separate access-request/lease machinery, rather than a complete
  shared `GameMessage`/`GameAction` lifecycle. Shared text or public events alongside it
  do not make the workflow fully unified.
- **Fully unified:** the workflow uses linked shared messages and persisted actions for
  its decisions, selections, outcomes, and human/AI execution. For information-only
  notifications, shared messages with no required response suffice; do not invent an
  action or approval requirement for such notifications.

Outside scry, surveil, discard and commander return currently have shared action records. Most other
workflows still use legacy decisions/leases, separate state fields, or local board edits.
Checked items below describe existing implementation; unchecked items are remaining work,
not a claim that the whole feature is absent. Mixed paths are identified explicitly.

**Completion requirements for the remaining action workflows**

- [ ] Use the same backend validation and execution for human and AI inputs; only human
  input/delivery and the AI orchestrator connection should differ. Preserve the existing
  administrator approval policy rather than adding redundant approval to authorized actions.
- [ ] Link applicable requests, decisions, selected instance IDs, responses, retry/dismiss
  outcomes, and execution results through the shared message/action model. Prevent stale
  or repeated responses from executing twice.
- [ ] Preserve pending interactions and partial selections through save/copy/load, remapping
  card/message/action IDs. Saving must remain possible while a human response is pending;
  stale choices should remain explicit pending/resubmission work, not be silently dropped.
- [ ] Add focused human/AI parity, count/selection, approval, stale-response, retry, and
  persistence tests as each remaining workflow is implemented. Keep hidden information private.

This is an admin-assisted simulator, not a full rules engine. Unsupported spell effects and
combat interactions remain explicitly administrator-resolved; suggestions and estimates
must not be presented as automatic rules adjudication.

#### AW-01: Commander casting

**Implementation:** Human Command Zone drag/drop and AI `CAST_SPELL` reach backend casting.
Playability hints, instance tax, floating/source mana payment, life payment, and public
announcements exist. Spell effects remain manually resolved.

**Messaging/queue: Using legacy queue.** Casting approval still uses decision payloads;
public casting announcements are separate public events, not a persisted casting action.
The shared commander-return thread does not make casting itself unified.

- [x] Support human/AI commander casting, tax-aware costs, payment, and playability hints.
- [ ] Move casting requests, approval, payment/result details, and retries onto linked shared
  messages/actions without changing the already implemented tax and payment semantics.

#### AW-02: Ordinary spell casting

**Implementation:** AI `CAST_SPELL` and human casting use the same backend executor. For
humans, both the **Play...** dialog and drag/drop go through it when a nonland, nontoken card
moves from the hand or command zone onto its owner's battlefield in the active saved game.
The executor validates the exact card instance and source zone, auto-taps mana sources, uses
floating mana, applies life payments, and charges only the showing side of a double-faced
card. Commander tax applies only to casts from the command zone. Permanents enter the
battlefield; instants and sorceries go to the graveyard. Lands, tokens, cards played from the
deck, and all other zone movements are free. One optional battlefield target is supported in
AI casting only; spell effects remain manually resolved by the administrator.

**Auto Pay on Cast:** A switch in the Game menu, on by default and remembered by the browser.
When off, human moves skip the shared executor: the card moves directly with no mana or life
payment, tax charge, approval request, or public cast announcement. This is intended for quick
testing and does not affect AI casting.

**Approval:** AI casts wait for administrator approval. Human casts execute immediately on a
shared device with no protected seats, or when the administrator controls the seat with
approval skipping enabled; otherwise they wait for administrator approval.

**Messaging/queue: Using legacy queue.** Casts that go through the executor use decision
payloads for approval and a separate public event, which lists the mana spent, life paid,
floating mana remaining, and need for manual effect resolution. No persisted shared casting
message or action exists yet.

- [x] Connect ordinary human casting to the same executor as AI/commander casting, including
  payment, exact source instance/zone, approval policy, and explicit manual-effect reporting.
- [ ] Persist both input paths as shared casting messages/actions and include the exact
  colours/amounts spent, life paid, and floating mana remaining in the public result.

#### AW-03: Commander removal and return

**Implementation:** Human graveyard/exile drag/drop, owner Yes/No dialogs, automatic AI
`COMMANDER_RETURN` delivery, owner/controller handling, return movement, tax, and attachment
handling exist. Removal handles one commander instance; choosing its return is not an AI
command to execute an arbitrary removal spell.

**Messaging/queue: Fully unified for the commander-return decision.** Its pending selection,
prompt/response/result links, and action state use shared messages/actions. General removal
and casting remain separate work.

- [x] Persist and deliver equivalent human/AI return decisions with shared execution,
  commander identity/tax, stale-choice handling, and save/copy preservation.
- [x] Use linked shared messages/actions for the commander-return lifecycle.
- [ ] Integrate future generalized removal/sacrifice/exile selections with this existing
  return hook rather than duplicating commander return logic (AW-17 and task 10).

#### AW-04: Discard and maximum-hand-size cleanup

**Implementation:** Exact/range requests, multi-card human selection, AI `DISCARD_CHOICE`,
admin approve/deny/resend, hand-limit settings, pending-action persistence, and cleanup
blocking exist. The human selector is inline, not a searchable dialog. Arbitrary discard
requests have a backend API but no dedicated start form was found.

**Messaging/queue: Fully unified for the persisted discard lifecycle, with a delivery gap.**
Shared messages/actions store selections and results. Initial automatic AI dispatch is
cleanup-specific; resend also dispatches. General decision routing is still legacy.

- [x] Implement shared discard validation/execution, messages/actions, and automatic
  maximum-hand-size cleanup decisions for human and AI seats.
- [ ] Add an admin arbitrary-discard start form and searchable human selection.
- [ ] Ensure newly started non-cleanup AI discard requests are automatically delivered
  through the same shared worker, with visible failure/retry and no duplicate execution.

#### AW-05: Draw cards

**Implementation:** Draw execution is shared and persisted as a `DRAW` action. Administrators
can draw immediately or send an accept/decline offer; human players get a close-only result
dialog, and AI players receive drawn-card details through the orchestrator. Human lease draws
and AI `USE_DRAW_LEASE` also use the shared executor. Draws reject insufficient libraries
without moving a partial amount, and optional offers verify the library snapshot before resolving.

**Messaging/queue: Partially unified; a human approval segment still uses the legacy queue.**
Administrator offers and AI notifications/choices use shared `GameMessage` and `GameAction`
records, including spoiler-marked card names. Human lease requests and administrator approval
still pass through `AccessRequest`/`AccessLease` and the existing access-request queue; the legacy
`HumanInteractionService` draw adapter also remains for compatibility.

- [x] Share draw validation/execution across human and AI inputs, preserving approved
  quantities and explicit handling of an insufficient library.
- [x] Persist administrator offers, accept/decline choices, draw results, and human result
  acknowledgment in shared actions; deliver AI draw information through the orchestrator.
- [ ] Move human draw lease requests and administrator approval from `AccessRequest`/`AccessLease`
  and the legacy access queue onto the shared message/action flow, retaining authorization,
  denial, replay, and hidden-card safeguards.

#### AW-06: Surveil

**Implementation:** Human persistent notifications/dialogs and AI `SURVEIL_CHOICE` now use
the shared scry/surveil validator and executor. Administrator starts work for either player
type; protected-human requests retain initial administrator approval before opening the
layout. Every inspected card is assigned to ordered top/graveyard zones, including all-top
or all-graveyard choices. Legacy selected human interactions also execute through this service.

**Messaging/queue: Fully unified for the authorized surveil action lifecycle.** Shared
`SURVEIL` actions store inspected/stack/top/graveyard IDs and prompt/reply/result links.
Administrator-authorized AI prompts automatically reach Ollama with seat-scoped context;
failed delivery uses shared-message retry. **Using legacy queue** remains accurate for
initial protected-human requests and older AI access/lease approvals. Lease-backed previews,
responses, denials, and execution now also use shared actions, but those external grants/
approval records have not been retired or made safely copyable.

- [x] Reuse the shared stack workflow for persistent human/AI previews, partial arrangements,
  exact card partitioning, ordering, and final movement (task 6).
- [x] Store authorized surveil layouts, selections/results, shared prompt/response threads,
  and remapped pending human or administrator-authorized AI arrangements in shared actions.
- [x] Persist lease-backed AI previews/selections and denial/retry state in shared actions;
  retain separate approval and reject direct-resolution/replay attempts.
- [x] Cover multi-card/all-top/all-graveyard movement, stale/wrong/duplicate choices,
  human approval, AI delivery, partial layouts, save/copy, and scry regression behavior.
- [ ] Retire the remaining initial-request/lease approval compatibility records when general
  decision/access migration is implemented; safely copy their leases and executable proposals.

#### AW-07: Library search and search-and-move

**Implementation:** Humans and AI request searches through shared actions. Administrators can
also offer a search from the game-page interaction menu. Requested searches require two
approvals: approve the bounded, one-use access lease before candidates are exposed, then
approve the submitted selection before cards move. Administrator offers authorize the first
stage directly but still require selection approval. The shared `SEARCH_IN_DECK` action stores
the library snapshot, candidate groups, fallback limit, options, selection, and message links.
Validation rejects stale libraries, expired/revoked/used leases, duplicate or ineligible choices,
excess fallback choices, and nonpermanents sent to the battlefield. Humans use the persistent
selection dialog; AI use the same selection/review lifecycle through the orchestrator.
Supported destinations remain hand, battlefield, library top, and library bottom.

**Messaging/queue: Fully shared for current search requests and selections.** Lease requests,
authorization prompts, submitted selections, retry/dismissal decisions, and information-only
results use `GameAction` and threaded `GameMessage` records. The shared administration queue
contains separate lease and selection review controls. Human requests no longer create legacy
interaction decisions; AI `SEARCH_REQUEST` and both `SEARCH_CHOICE`/`SEARCH_ACTION_CHOICE`
use shared actions, not legacy decision/access queue entries. `TRY_AGAIN` preserves the lease
and selection for revision; `DISMISS` revokes an active lease without moving cards.

- [x] Add an administrator search form and a persistent human selection dialog, with candidate,
  fallback-limit, stale-library, destination, reveal, shuffle, and tapped validation.
- [x] Persist search candidates, selections, results, and linked messages in the shared action
  lifecycle. Submitted selections remain pending without moving cards; the human game view
  reloads authoritative zones after administrator execution.
- [x] Migrate human request approval and AI lease/selection approval off the legacy queues,
  retaining both approvals and adding shared administration controls for eligibility, maximum
  amount, lease duration, selection approval, revision, and dismissal.
- [ ] Review and implement the additional search destinations specified in task 6; current
  support is hand, battlefield, library top, and library bottom.
- [x] Cover human/controller seat authorization, initial candidate privacy, AI and human shared
  submissions, no movement before review, revision, dismissal, replay, expired/revoked leases,
  cross-seat privacy, and 100-card selection reviews.
- [ ] Add asynchronous AI delivery regression coverage and safe save-as/copy remapping for
  pending search requests, lease-backed searches, and submitted selections. These pending
  stages currently block copying rather than silently losing their authorization or approval.

#### AW-08: Create and copy tokens

**Implementation:** Backend creation supports custom/copy requests, quantities 1-99, and
independent instances. AI `CREATE_TOKENS` supports custom tokens, not copy-source requests.
The existing human play dialog creates tokens locally. The newer token form emits
`tokenCreateRequested`, but the game page does not bind that event.

**Messaging/queue: Using legacy queue for AI; Basic for direct backend creation/public
events; Not at all present for the local human token-creation action.**

- [ ] Connect the human token form/event/API and AI copy-source selection to the same backend
  creation workflow, preserving custom fields, source identity, quantity, and flags (task 14).
- [ ] Record token proposals, source/created instance IDs, approval, retry, and results in
  shared messages/actions instead of legacy AI proposals or unaudited local creation.

#### AW-09: Temporary-token cleanup

**Implementation:** The temporary flag is stored, copied, and used in stack grouping.
Automatic destruction at the end of the owner's turn was not found.

**Messaging/queue: Not at all present for automatic expiration.** Metadata is not an
expiration action or result notification.

- [ ] Execute temporary-token cleanup exactly once at the owner's turn end, with the token/
  attachment movement semantics already specified in task 14.
- [ ] Record automatic cleanup and affected instances through the shared action/result
  system; do not request a player response for mandatory automatic cleanup.

#### AW-10: Add and remove counters

**Implementation:** Human players and AI request counter additions or removals (1-99) on one
or more exact battlefield/land instances; the administrator approves, dismisses, offers or
applies them. For a human player's or AI's request the administrator can also answer
**Try again** with a reason; the same action is then revised (cards, counter, amount) and
resubmitted. Token-stack targets record how many of the stack are affected (for example
"2 of 5 Soldier tokens"). Pending counter requests, offers and leases are kept in named
saves, Latest and auto saves. The older direct stack-counter endpoint is restricted to a
logged-in administrator and does not record a shared action.

**Messaging/queue: Using shared actions and messages.**

- [x] Share human/AI add/remove validation and execution, with admin-defined permitted
  targets/counts and multiple distinct targets where the requested action permits them.
- [x] Persist targets, counter type/amount, approval, outcomes, and retries in shared
  messages/actions, including ordinary cards and token-stack quantity changes.

#### AW-11: Declare attackers

**Implementation:** Human players declare attackers in a dialog, either through "Declare
attackers" on their own turn or when the administrator asks. They tick the attacked players
and assign untapped creatures to each. Ticking nobody declines combat. The administrator
approves (attackers without vigilance are tapped and each defender is asked for blockers) or
dismisses. AI `ATTACK` still uses the legacy decision path.

**Messaging/queue:** Human declarations use shared `DECLARE_ATTACKERS` actions; AI attack
approval still uses decision payloads. Unsubmitted attacker selections are not saved.

- [ ] Add human attacker/defending-player selection and route it through shared backend
  validation with equivalent AI input (task 11).
- [ ] Persist declarations, defenders, partial choices, approval/results, and retries in
  shared messages/actions without treating declarations as resolved combat damage.

#### AW-12: Declare blockers and show combat estimates

**Implementation:** Human defenders open a blocker dialog from the attack message. It has
Attackers, Defenders and Battlefield areas, drag and button assignment, shield badges and
server-side estimates. The administrator acknowledges the result and applies damage by hand.
AI blocking is not implemented.

**Messaging/queue:** Shared `DECLARE_BLOCKERS` actions keep draft and confirmed assignments.

- [ ] Implement the human/AI blocker mapping, multi-card assignment, accessible controls,
  and explicitly qualified combat estimates described in task 11.
- [x] Persist partial assignments and the final reviewed mapping in shared decisions/actions;
  keep unsupported combat effects administrator-resolved and never apply damage on drag alone.

#### AW-13: Phase advancement and End Turn

**Implementation:** Human phase/End Turn controls, cleanup decisions, and floating-mana
expiration exist. AI `PHASE_ADVANCE` supports mapped phases and cleanup checks, but does
not itself advance the active player/turn; not every represented phase is supported.

**Messaging/queue: Using legacy queue for AI phase proposals.** End Turn is mixed:
shared discard actions can block cleanup, while turn/phase state changes and session
notifications are not themselves shared phase/turn actions.

- [ ] Reconcile human/AI phase and End Turn inputs against the same backend transition
  semantics, preserving cleanup blocking, turn ownership, and mana expiration.
- [ ] Record applicable transition requests/approval and completion in shared messages/actions;
  keep automatic state notifications distinct from decisions that require a response.

#### AW-14: Mulligan

**Implementation:** AI `MULLIGAN_REQUEST`/`MULLIGAN_KEEP`, admin review, and multi-card
bottom selection exist. No dedicated human-player mulligan dialog was found.

**Messaging/queue: Basic.** Separate persisted mulligan status/count/choice fields and
admin review endpoints exist; this is not a linked shared message/action lifecycle.

- [ ] Add human mulligan/keep/bottom selection using the same backend as AI, preserving
  the project's existing mulligan policy rather than silently replacing it.
- [ ] Unify requests, approval/denial, redraw/bottom selections, retries, and pending-save
  state with shared messages/actions.

#### AW-15: Numbered and generic choices

**Implementation:** Human radio choices support draw/scry/surveil/tokens/Treasure; SEARCH
and COUNTERS are disabled. AI `CHOOSE_OPTION` plus the matching request is validated
against the offered option. Separate arbitrary `CHOICE` proposals still return
`NOT_IMPLEMENTED` when execution is attempted.

**Messaging/queue: Using legacy queue.** Offered options and structured responses remain
in decision/queue records; any resulting shared discard/commander action is separate.

- [ ] Enable missing human options through the relevant shared search/target workflows.
  Give supported generic choices a defined executor, and explicitly retain manual admin
  resolution for unsupported effects rather than treating every choice as executable.
- [ ] Link offered options, the selected option, matching action, approval, retry/dismiss,
  and final result through shared decisions/messages/actions.

#### AW-16: View hidden information

**Implementation:** AI hand/library-top requests, approval, multi-card lease consumption,
access restrictions, and observation memory exist. No equivalent human request/lease
dialog was found. This reveals information rather than moving cards.

**Messaging/queue: Using legacy queue.** Separate access requests/leases/audits drive
authorization; they are not unified shared view actions.

- [ ] Add human access-request/authorized-view UI using equivalent backend restrictions.
- [ ] Link requests, grants/denial, permitted views, consumption/results, and saved pending
  state through the shared model without exposing private card data to other seats.

#### AW-17: General removal, sacrifice, bounce, exile, and graveyard return

**Implementation:** Human manual zone dragging exists, and commander removal/return is
specialized and implemented. There is no generalized human/AI eligibility/count/target
selection workflow for ordinary removal effects. General sacrifice choices remain open.

**Messaging/queue: Not at all present for the generalized action lifecycle.** Local moves
are not linked removal decisions; the fully unified commander-return subflow is an exception.

- [ ] Implement administrator-defined source/destination/eligibility/count selections with
  shared human/AI validation, ownership/control, token handling, and exact instance movement
  (tasks 10 and 12). Use commander-return hooks for affected commanders.
- [ ] Persist selected sources/targets, cause, destination, approval/results, retries, and
  pending selections in shared messages/actions. Do not require a general card-text rules engine.

#### AW-18: Life, poison, and commander-damage changes

**Implementation:** Human controls and backend `HUMAN_INTERACTION` execution exist.
Casting automatically deducts applicable life payments. There is no standalone AI
`GAIN_LIFE`/`PAY_LIFE` workflow; source-linked optional payments and sacrifices remain open.

**Messaging/queue: Using legacy queue for secured human changes; Basic for local edits
and casting's separate public payment event.** No unified standalone life-change action exists.

- [ ] Complete source-linked human/AI life gain/loss/payment choices and optional-payment
  outcomes as specified in task 13; preserve existing poison/commander-damage controls.
- [ ] Record affected player, source, amount, chosen outcome, approval, and results in shared
  messages/actions; do not conflate mandatory life loss with optional sacrifice.

#### AW-19: Shuffle and edit hand

**Implementation:** Human backend approval/local workflows exist. AI shuffle occurs inside
search/mulligan operations, not as a standalone orchestrator command. Hand editing stores
exact resulting hand/library selections in the secured interaction path.

**Messaging/queue: Using legacy queue for secured human requests; Not at all present
for local edits.** There is no standalone shared shuffle/hand-edit action.

- [ ] Route applicable human/AI standalone requests through shared validation/execution,
  preserving exact card membership and keeping ordinary manual admin editing available.
- [ ] Record authorized requests, selections, results, and pending-save state in shared
  messages/actions; reuse search/mulligan shuffle logic rather than duplicating it.

#### AW-20: Attachments and token-stack operations

**Implementation:** Human attachment editing exists; token-stack APIs support selected
quantities for tap/untap, counters, destroy/exile/remove. Commander removal handles relevant
attachments. No dedicated AI attach/detach command was found.

**Messaging/queue: Basic.** Local attachment state, backend stack operations, and public
events exist, but no complete linked selection/approval/action/result lifecycle.

- [ ] Connect human/AI attachment and permitted stack-quantity inputs to shared backend
  validation, preserving splitting, aura/equipment handling, and one attachment target (task 14).
- [ ] Persist attachment targets, affected stack members/quantities, outcomes, and retries
  in shared messages/actions; reuse the existing commander-removal attachment behavior.

#### AW-21: Floating mana and mana abilities

**Implementation:** Admin additions, per-player expiration settings, shared casting
payment, pool copying, and player notifications work for human/AI seats. There is no
general mana-ability activation workflow; source-generated surplus retention remains open.

**Messaging/queue: Fully unified for addition notifications only.** They are shared
information-only messages with no required response. Expiration is a state change, and
casting payment still belongs to the legacy casting workflow; mana abilities have no
dedicated shared action lifecycle.

- [x] Notify the affected player of added colours/amounts and the available pool through
  shared information messages, without requesting a response.
- [x] Repair shared `CardTypeUtils` basic-land constants/model accessors and `ManaPayment`
  imports/list iteration, preserving the Plains/Island/Swamp/Mountain/Forest mana-colour mapping.
- [ ] Finish retained source-generated surplus and supported mana abilities, including
  Treasure tap/sacrifice/colour selection, through shared backend payment/pool methods (task 14).
- [ ] Link applicable mana-ability choices, source costs, and results to shared actions;
  preserve information-only notifications and migrate casting messaging under AW-01/AW-02.

#### AW-22: Foretell

**Implementation:** Foretell/face-down flags exist and are cleared on leaving exile, but
no dedicated action, payment workflow, or orchestrator command was found.

**Messaging/queue: Not at all present.** Saved flags alone are not a foretell workflow.

- [ ] Define a bounded administrator-assisted foretell request and human/AI input path,
  with explicit instance movement/payment rather than relying on flags alone.
- [ ] Persist request, authorization, private/public information boundaries, payment,
  result, and pending state in shared messages/actions.

#### AW-23: Explore and enum-only action placeholders

**Implementation:** `EXPLORE` has an action enum entry but no executor was found. Other
enum entries such as SACRIFICE, GAIN_LIFE, PAY_LIFE, RETURN_FROM_GRAVEYARD, BOUNCE, EXILE,
and DESTROY must not be considered finished solely because their names exist; their
manual or commander-specific behavior is tracked above.

**Messaging/queue: Not at all present for Explore or those generalized placeholder
actions.** See AW-17/AW-18 for the actual partial implementations and exceptions.

- [ ] Implement a bounded shared Explore workflow with explicit inspected-card/result
  handling and administrator resolution of unsupported effects.
- [ ] Add its human/AI messaging, selections, approval/results, and persistence through
  shared actions. Complete the other enum-only workflows under their corresponding
  entries above instead of creating duplicate feature implementations.

### 6. Replace and extend the scry-surveil-search UI with a shared stack workflow

- Generalize the scry component for configurable two- and three-zone layouts.
- [x] Add configurable labels, card ordering, and search behavior without changing ordinary card areas.
- [x] Preserve scry behavior for up to five staggered cards.
- [x] Implement persistent human surveil notifications and dialogs.
- [x] Show top-of-deck and graveyard zones for surveil.
- [x] Require every inspected card to be assigned before confirmation.
- Implement persistent human search notifications and dialogs.
- Add admin-selected search target areas for:
  - battlefield
  - land zone
  - hand
  - top of deck
  - graveyard
  - exile
- Reconcile legacy AI destinations `LIBRARY_TOP` and `LIBRARY_BOTTOM` with the newer UI naming.
- Execute every selected card in the configured destination.
- Preserve the top-of-deck exception: selected cards remain in the library and are reordered.
- Ensure all destination moves leave the source exactly once.
- Implement all server-side search filters and preview checks independently of UI filtering.
- Preserve search reveal, shuffle, candidate, and fallback behavior.
- Save partial arrangements and reopen them after refresh or Show-field.

**Acceptance criteria**

- Human and AI equivalent searches reach the same game state.
- Duplicate, unapproved, stale, or hidden cards are rejected.
- Scry/surveil/search progress survives refresh and save/load as required.
- UI changes do not leak another player's hand.

### 7. Generalize save/load for outstanding interactions

- [ ] Include pending scry, surveil, search, decisions, leases, access requests, messages, replies, and partial arrangements in relevant save paths.
  - [x] Copy partially arranged human scry actions and their linked queue messages in named saves,
    Latest, and snapshots; copied scry choices can be completed independently.
  - [x] Copy ordinary pending admin-request and choice decisions without executable payloads;
    preserve waiting human deliveries, and make in-flight AI deliveries pending for explicit retry.
  - [x] Remove the pending-human-interaction save guard from ordinary saves, save preparation,
    and snapshots; saving must not implicitly approve or execute an outstanding human request.
  - [x] Copy complete HUMAN_INTERACTION payloads for draw, scry, surveil, shuffle, hand edits,
    and life/poison/commander-damage changes; remap all library, hand, and partition IDs.
  - [x] Bind copied requests to their destination slot/version and preserve independently
    approvable originals; keep valid requests current across unchanged saves and session
    activation/deactivation, including repeated saves of Latest.
  - [x] Retain stale or unremappable human requests as pending instead of refusing the save;
    require explicit resubmission where references cannot be resolved, and keep shared
    version/card-snapshot validation for actual game changes.
  - [x] Copy pending discard actions and remap their hand-card IDs and shared prompt/reply IDs.
  - [x] Preserve per-player maximum-hand-size settings, pending cleanup selections, and explicit
    cleanup-denial waivers in named saves, Latest, and snapshots.
  - [x] Copy administrator-authorized AI scry actions without leases and remap inspected cards and messages.
  - [x] Copy pending human and administrator-authorized AI surveil actions without leases,
    including partial stack/top/graveyard layouts and shared threads, in named saves, Latest,
    and snapshots; preserve independent completion and allow unchanged ordinary saves.
  - [x] Copy lease-backed surveil actions together with grants and executable approval
    decisions.
  - [x] Copy lease-based AI scry actions with their lease and executable approval proposals.
  - [x] Copy pending search, life and counter actions with their requests, leases and prompts,
    including results a human player has not yet acknowledged; a save only refuses when the
    library or hand referenced by a pending action has changed.
  - [x] Keep current life totals when saving a game in progress as a new named save.
  - [x] Keep administrator messages visible to a human player until dismissed, also after
    saving and loading.
  - [ ] Copy pending administrator and player decisions, AI scries, leases, and access requests
    with their payloads and references.
  - [x] Reject copy/overwrite when pending legacy decisions or actions cannot be safely copied.
  - [x] Reject stale save preparation without reactivating the previously loaded game.
- Block overwrite/copy where other pending state cannot be remapped correctly; preserve human
  interaction requests as non-executable pending history when resubmission is necessary.
- Remap game-card instance IDs and dependent message/decision/lease references when copying to another slot or snapshot.
- Fail explicitly instead of silently losing or mislinking pending work.
- Dismiss stale notifications and dialogs when switching away from the originating game.
  - [x] Clear decision and message notifications on an active-slot mismatch during polling.
  - [x] Push committed active-session changes over SSE with persisted interaction identities;
    invalidate old player dialogs and administrator drafts, reads, and mutations immediately.
  - [x] Send current identity snapshots on connection/reconnection and heartbeats; distinguish
    same-slot replacement from ordinary updates, and reject stale identity-bearing saves.
  - [x] Keep unsaved board state visible after a remote change, but block stale interactions
    until the correct game is reloaded; an intentional load can confirm its returned identity.
- Restore only the correct game and seat after refresh or reconnection.
- Preserve lease expiry pause/resume behavior.

**Acceptance criteria**

- Save, overwrite, snapshot, copy, switch, refresh, and load round trips preserve or deliberately cancel every outstanding interaction.
- No old dialog can apply choices to a new game.
- Executable pending state never uses stale card-instance IDs; historical unremappable human
  selections remain pending and are explicitly blocked from approval until resubmitted.

### 8. Add discard and maximum-hand-size decisions

- [ ] Let an admin or effect request an exact or range-based discard count.
  - [x] Provide an administrator backend endpoint for exact or ranged requests against a saved game.
  - [ ] Connect effects and automatic cleanup to this workflow.
    - [x] Route automatic cleanup through the shared persisted discard action.
    - [ ] Connect card/effect-triggered discard requests.
- [ ] Let a human choose eligible cards from a searchable hand dialog.
  - [x] Provide a seat-authorized, CSRF-protected backend endpoint for selecting card-instance IDs.
  - [x] Provide inline eligible-hand selection, preserve unsent choices during ordinary polling,
    and clear stale choices when the action version or active-session identity changes.
  - [ ] Replace or supplement inline selection with the planned searchable hand dialog.
- [x] Let an AI submit exact card-instance IDs.
  - [x] Provide an AI-key-authenticated selection endpoint scoped to the key's seat.
  - [x] Deliver cleanup/request prompts asynchronously after commit, include pending action and
    hand details in existing conversation/summary context, and route DISCARD_CHOICE responses
    through the same selection and administrator-approval service used by humans.
- [x] Automatically check the active player's hand at cleanup on load, save, copied-game
  activation, and approved phase changes.
- [x] Generate a discard decision only when the hand exceeds the configured maximum.
- [x] Request only the excess number, not the entire hand.
- [ ] Support configurable or effect-adjusted limits, including no maximum.
  - [x] Persist per-player limits with a default of seven, allow zero and unlimited, and expose
    administrator controls; preserve overrides when copying games.
  - [ ] Derive temporary/effect-adjusted limits from card effects automatically.
- [x] Add Send/Resend and Deny controls for generated cleanup decisions.
  - [x] Require approval or explicit denial before advancing the phase, player, or turn;
    denial waives only that player's current cleanup turn and discards no cards.
  - [x] Resend with a reason and reset selection; continue the existing thread when a prior
    player reply exists, otherwise send a new root prompt.
- [x] Record backend denial reasons and outcomes.
- [x] Recheck hand size and card eligibility immediately before application.
  - [x] Revalidate the original hand and selected card IDs before administrator approval.
  - [x] Recalculate the current persisted maximum for cleanup-generated decisions; supersede
    changed hand/limit requirements without incorrectly granting a denial waiver.
- [ ] Reapply the choice after stale hands or reloads only after explicit validation.
  - [x] Reject changed hands and prevent repeated execution; copied pending selections retain remapped IDs.

**Acceptance criteria**

- [x] Hands below, at, and above seven behave correctly.
- [x] Persisted modified and disabled limits are respected.
- [x] No cards are discarded on denial.
- [x] Repeated approval cannot discard the same cards twice.

### Command Zone drag-and-drop integration

- [x] Place a titled Command Zone beside each player's Hand in the same row; reserve one
  card's width (166px including strip padding/borders) and reduce Hand width without widening
  the player zone. Shrink the Command Zone on very narrow layouts rather than overflow the row.
- [x] Hide search and manual card-add controls in this compact area.
- [x] Allow the owning commander's drag/drop to the battlefield through shared zone movement;
  update command-zone membership and summoning sickness.
- [x] Reject other cards/players' commanders entering that Command Zone.
- [x] Preserve actual commander location and shared card identity through saves, snapshots,
  and hydration instead of recreating a duplicate Command Zone card.
- [x] Verify wide/narrow row dimensions, one-card fit, drag/drop, and save preservation.

### Command Zone height alignment and commander-tax label

- [x] Align each player's Command Zone header and card strip vertically with the adjacent
  expanded Hand, as illustrated in
  [the layout mockup](tasks/new_alignment%20commandzone%20with%20hand.png). Keep the existing
  single-card width and responsive row layout; preserve drag/drop and card selection.
- [x] Replace the Command Zone's omitted search field with a read-only `Tax: N` line, occupying
  the same height and spacing as the Hand search field. Display the player's commander's
  current instance-specific tax, including zero, even when the commander is in another zone.
  Do not add a search field or manual card-add control to the Command Zone.
- [x] Use existing theme colours for the label and strip in both light and dark modes; the
  mockup's dark colours are illustrative rather than a fixed palette.
- [x] Test vertical alignment, live tax updates, empty Command Zones, and narrow layouts.

### Frontend notification cleanup

- [x] Move Message a player above Saved active game in administration. Lay out all six
  floating-mana inputs in one row when space permits, using half-width number fields and
  responsive wrapping. Show one expiration checkbox for the selected player alongside
  Add mana and inform player and Refresh pools, preserving per-player settings and rollback.
- [x] Hide the Floating mana line when the player has no positive floating-mana amounts.
- [x] Keep empty commander-return polling quiet, show genuine loading failures, and clear
  recovered polling errors independently of commander-action failures.
- [x] Keep the game footer above interaction menus and overlays, constrain it to the viewport
  width, and position game notifications above the footer so they remain usable.
- [x] Theme the document background and scrollbar colour scheme in dark mode, including
  exposed areas when expanded player panels overflow and the game page is scrolled.
- [x] Place game/action/message prompts and administration toasts in a shared bottom-right
  stack. Newly appearing notifications sit above existing notifications without being
  reordered by routine polling.
- [x] Keep fresh/empty sessions quiet for expected missing/inactive/unauthorized notification
  responses when there is no outstanding work. Continue reporting unexpected network/server
  exceptions and failed loads with outstanding actions, messages, or decisions.
- [x] Replace inline discard/hand-size warnings with bottom-right notifications that open
  the selection/review dialog. Remove the Refresh discards button; retain automatic polling,
  post-action refreshes, administrator review, and maximum-hand-size configuration.
  The configuration is no longer a notification: it opens only from "Set Handsize Limitations"
  on the administration page, for a logged-in administrator.
- [x] Publish action prompts through PrimeNG `MessageService` and one application-wide toast
  host, rather than displaying separately styled notification buttons. Use red `error`,
  yellow `warn` for hand-size warnings, `info` for ordinary messages/decisions, and green
  `success` for confirmed action results. Support both light and dark themes.
- [x] Clicking an actionable toast, including its surrounding surface, opens the existing
  action dialog. Keep outstanding choices sticky and non-dismissible; remove their toasts
  when the action/session disappears. Preserve individual error dismissal, administrator
  toasts, polling deduplication, and newest-above-oldest ordering.
- [x] Give every frontend component its own directory, including the app shell, home,
  AI message queue, orchestrator decisions, deck detail viewer, card box, action notification
  components, and searchable card stack. Move companion templates/styles/tests and update
  imports without changing the component selectors or dialog workflows.

### Commander casting, return decisions, and instance-specific tax

Implement commander casting and the optional return to the Command Zone as shared game actions
for human and AI players. Only the input channel differs: a human answers a dialog, while an
AI answers an automatically delivered decision message through the orchestrator.

**Latest requested behavior takes precedence:** increment commander tax by two when a commander actually
returns to the Command Zone after an affirmative choice, not when it is cast. Replace the
existing cast-triggered tax increment rather than charging at both points. This is the requested
simulator behavior; do not silently replace it with a different rules interpretation.

**Commander identity and AI casting**

- [x] Reuse the game-card instance's existing persisted boolean `commander` and `isCommander()`;
  preserve that flag in every zone, DTO, frontend representation, save, and AI context. Do not
  infer commander identity solely from its current zone or create a second conflicting flag.
  - [x] Preserve authoritative existing commander identity, tax and original ownership when
    saving client DTOs or copying a save, including a commander controlled by another player.
- [x] Let AI players propose casting their commander directly from their Command Zone, using
  its exact game-card instance ID and source zone rather than an ambiguous card name or a
  hand-only lookup. Include the commander, its location, tax, and effective casting cost in
  orchestrator context.
  - [x] Accept exact `cardInstanceId` and `sourceZone: COMMAND_ZONE` in structured `CAST_SPELL`
    calls, while retaining legacy hand-cast requests.
- [x] Extend `PlayableCardEstimateService.getPlayableCardsOnHand` to evaluate the player's
  commander in addition to the existing hand-card candidates, but only when the flagged
  commander instance is actually in that player's Command Zone. A commander reference alone
  must not add a card from the battlefield, graveyard, exile, library, or any other zone.
  Preserve existing hand-card evaluation and do not return duplicate candidates.
  - [x] Use the same mana-payment estimate, available sources, commander colour identity,
    life-payment options, and optional land-drop forecast as for hand cards. Include the
    commander's effective cost with its accumulated tax, without mutating its cost or location.
  - [x] Include the eligible commander in AI playable-card results and orchestrator context,
    identified by its instance and Command Zone source, so it is not overlooked.
  - [x] Expose the same estimate to human players, including estimates from their current
    unsaved board, and visibly indicate whether the Command Zone commander is playable.
    Preserve the existing hand-card-index API contract; add an explicit commander-playability
    result or zone-aware companion result rather than inventing a hand index for the commander.
    - [x] Implement backend Command Zone estimates using the current unsaved board without
      changing the hand-index API contract; expose them at `POST /api/game/playable-card-hints`.
    - [x] Consume the companion result in the frontend and visibly mark playable commanders.
  - [x] Treat this as a playability hint, not permission to bypass the shared casting validation,
    source-zone checks, or approval workflow.
- [x] Route human drag/drop casting and AI casting through shared source validation, mana-cost
  calculation, existing approval rules, and execution. Validate the active session, source
  membership, eligible player, and applicable casting restrictions before moving the card.
  - [x] Implement reusable backend commander-cast validation and revalidate exact instance,
    Command Zone membership and effective mana payment when approving an AI cast.
  - [x] Connect human drag/drop commander casting to that shared validation/execution rather
    than treating an unsaved local zone move as an authorized cast.
  - [x] Apply a concrete mana payment during approved hand and commander cast execution:
    tap selected sources and deduct required life payments. Estimates do not mutate sources;
    insufficient payment and replayed approvals cannot spend mana or move the card.
  - [x] Save the current human board before commander casting/removal; honor protected-player
    admin approval and trusted admin skip-approval settings. Shared-device casts execute directly.
  - [x] Preserve and remap pending exact-instance, untargeted Command Zone cast proposals when
    saving/copying. Missing copied instances require resubmission instead of executing another card.
  - [x] Persist an independent `floatingMana` colour/amount map on each `PlayerGameState`,
    including ordinary saves, named/Latest copies and snapshots. Preserve the authoritative
    pool when clients save their boards; submitted pool values cannot grant mana.
  - [x] Let authenticated human admins add W/U/B/R/G/C mana to any active human or AI
    seat through the Game Administration panel. Validate whole nonnegative amounts,
    nonempty additions, overflow, session identity and game version before mutation.
    C means actual colourless mana, not generic, hybrid, X or Phyrexian cost symbols.
  - [x] Atomically send an information-only shared message describing the added mana and
    total pool. No player acknowledgment, decision/action or automatic AI reply is required;
    copies preserve this no-response flag.
  - [x] Display the pool on the game board and admin panel; publish versioned live updates
    and clear obsolete pool/message displays when switching sessions.
  - [x] Spend floating mana first in shared human/AI hand and commander casting, including
    fixed colours, actual colourless requirements, hybrid/Phyrexian choices, generic costs
    and instance-specific tax. Use tap sources only as needed and preserve unspent floating
    mana. Estimates remain non-mutating; failed casts and replayed approvals cannot spend twice.
  - [x] Include exact colours/amounts of mana spent, life paid and the remaining floating
    pool in the public card-play announcement. Keep spell effects under manual admin resolution.
  - [x] Include floating mana in human/AI playability hints and command-zone cast validation.
  - [ ] Retain immediate tap-source overproduction for another spell. This remains deferred;
    current casting preserves unused pre-existing floating mana, not newly generated surplus.
  - [x] Persist `floatingManaExpires` per player/save, enabled by default for existing and
    new players. Give admins a per-player checkbox; authenticate and version/session-scope
    updates, retain the setting in saves/copies, and ignore forged board-save values.
  - [x] On successful End Turn advancement, after cleanup is resolved, empty all players'
    pools whose expiration flag is enabled; retain disabled pools unchanged. Do not expire
    on phase changes, pending/failed cleanup, ordinary saves or same-turn copies.
    Publish the resulting pool/setting changes through the existing live updates.
  - [ ] Add finer step/phase mana expiration if subsequently desired; current expiration
    intentionally occurs only at End Turn.
  - [ ] Consider additional automated spell/timing/stack suggestions for the admin, if desired.
    Do not implement a full rules engine; spell effects remain manually resolved by the admin.

**Removal triggers and persisted owner choice**

- [x] Add one shared commander-return hook for destruction, removal, sacrifice, exile, and
  manual drag/drop into the graveyard; also use it for supported manual moves into exile.
  Trigger it when an authorized operation actually moves a commander to the relevant
  destination, not merely when removal is proposed or when an operation is rejected/prevented.
- [x] Preserve the original destination while the choice is pending. Identify the commander's
  owner separately from its current controller and route the choice to the owner, including
  when another player controlled the removed creature.
- [x] Persist the return choice on the shared action/message model, with the commander instance
  ID, owner seat, originating operation/cause, previous and destination zones, current tax,
  Yes/No response, state/version, and linked prompt/result messages. Do not introduce a separate
  human-only action category.
- [x] For a human owner, show a dialog asking whether this commander should move to the Command
  Zone, with explicit **Yes** and **No** buttons. Identify the commander and explain that Yes
  increases its future mana cost by two; do not interpret closing the dialog as an answer.
  - [x] Provide protected human-owner pending/Yes/No endpoints and administrator controls.
  - [x] Wire these endpoints into the human Yes/No dialog. "Answer later" hides the dialog
    without responding; its notification reopens it. Board interaction is blocked during mutation.
  - [x] Route commander battlefield-to-graveyard/exile drag/drop through the secured removal
    endpoint, validating its controller and routing the return question to its original owner.
    Reject direct local returns to Command Zone without the persisted owner choice.
- [x] For an AI owner, automatically create and deliver a decision message with the same
  question and consequences. Include the pending action ID/version and accept a structured
  Yes/No response through the orchestrator, retaining the existing conversation/summary context.
- [x] Both input channels must use the same backend resolver. On Yes, move the same commander
  instance from its recorded destination to its owner's Command Zone. On No, leave it in that
  destination. Record the outcome without duplicating the card or losing its commander flag.
- [x] Revalidate ownership, instance, destination, active-session identity, and action version
  before applying a response. Prevent duplicate prompts for the same removal and duplicate
  execution on repeated responses, retries, refreshes, or repeated zone-update events.
- [x] Refresh affected player/admin displays after resolution and clear obsolete prompts when
  the originating interaction is replaced or the active session changes.
  - [x] Cancel obsolete backend choices after another zone movement and keep active-slot/key
    checks; copied choices whose commander disappeared cannot execute.
  - [x] Publish after-commit same-session game-version notifications for commander changes and
    public actions. Refresh through a projected, read-only active-state endpoint, never a slot load.
  - [x] Refresh pending owner choices immediately on session events, with five-second polling
    fallback; cancel/guard old requests and clear dialogs when the active session changes.
  - [x] Retain unsaved board/phase/rule changes when another client changes saved state, block
    stale operations and show an explicit reload warning rather than silently overwriting edits.

**ManaCost.commanderTax**

- [x] Add the requested `int commanderTax` to `ManaCost`, initialized to zero and never negative.
  Reconcile it with existing instance-level `commanderManaTax` metadata using one authoritative
  persisted value and an explicit migration/DTO mapping where needed; do not maintain divergent
  counters or modify the immutable catalog card's shared base mana cost.
- [x] Increment tax by exactly two only when an affirmative return is successfully applied.
  Persist movement, tax, and action completion atomically. No, unanswered choices, rejected
  operations, stale responses, and casting itself must not increment it.
  - [x] Remove the frontend's legacy Command Zone-to-battlefield tax increment.
- [x] Treat tax as additional uncoloured/generic mana for commander instances only, preserving
  the original coloured requirements. Update every relevant cost calculation and consumer:
  effective mana-cost totals, affordability and playable-card checks, payment calculation,
  human casting, AI proposals/validation, and UI/orchestrator cost displays.
  - [x] Apply tax in backend cost totals, affordability, cost comparisons, mana-payment plans,
    estimates and commander-cast validation without altering coloured requirements.
  - [x] Finish human commander casting integration and show base versus tax-adjusted effective
    costs in commander tooltips while retaining printed card costs unchanged.
  - [x] Include tax in AI playable-candidate generic costs and shared proposal/execution
    validation. Confirm commander-only tax, unchanged printed/coloured costs, non-accumulating
    calculations and floating-mana/tap-source payment through backend and frontend regressions.
- [x] Apply the instance's accumulated tax wherever its mana cost is calculated; do not silently
  restrict this requested behavior to a Command Zone lookup. Non-commanders must remain
  unaffected, even if malformed or old data contains a nonzero tax field.
- [x] Keep base cost separate from effective cost so repeated calculations cannot add tax twice.
  Explicitly retain existing handling of X, hybrid, and other supported mana symbols.

**Persistence and permitted placeholder scope**

- [x] Preserve commander identity, tax, pending Yes/No choices, and linked messages through
  ordinary saves, named saves, Latest, snapshots, refresh, and load. Remap copied commander
  IDs and interaction references; original and copied choices must resolve independently.
- [x] Saving must remain possible while a commander-return choice is pending, without resolving
  it or incrementing tax. Loading another session must not show or execute the old choice.
- [x] Where removal, destruction, sacrifice, or exile effect resolution is not yet implemented,
  near-empty placeholder methods with explicit TODO comments are acceptable. Document their
  limitations and the shared hook to call after an actual authorized zone move; do not pretend
  an unsupported destructive effect succeeded.
  - [x] Replace commander-removal placeholders with the latest agreed bounded rules:
    destruction respects intrinsic and supported unconditional granted indestructible;
    sacrifice, manual removal and exile bypass that destruction-only protection.
  - [x] Move attached Auras to their owners' graveyards, including when the commander is exiled.
    Detach Equipment/Fortification without removing them; reject invalid attachment categories,
    locations, cycles and duplicates before moving anything.
  - [x] Explicitly reject unsupported regeneration, conditional/restricted indestructible and detected
    removal replacement effects. Do not pretend to resolve arbitrary triggered abilities,
    regeneration shields or the full replacement/state-based-action engine.
- [x] Fully implement the owner-choice workflow, actual movement to the Command Zone, and tax
  update now, independently of unfinished effect resolution. Supported/manual zone moves must
  exercise the complete flow; placeholders must not leave the return movement itself as a stub.

**Acceptance criteria**

- [x] Human and AI commander casts reach equivalent results through shared backend execution.
  - [x] Verify a real persisted AI cast/approval: four sources cannot cover `{2}{U}` plus tax 2,
    five can; the exact commander moves from Command Zone to battlefield without adding tax.
  - [x] Verify human drag/drop uses the shared backend; shared-device execution and protected
    player approval apply the same mana payment without cast-triggered tax.
- [x] Human and AI playability estimates include an affordable commander in the Command Zone
  alongside playable hand cards, and omit the additional commander candidate when it is
  elsewhere. Ordinary hand-card hints keep their existing behavior and index meanings.
- [x] Playability tests cover insufficient mana, exactly sufficient mana, coloured requirements,
  zero and accumulated commander tax, optional land-drop forecasts, and an unflagged card in
  the Command Zone. Repeated estimates neither duplicate candidates nor change tax or zones.
  - [x] Verify exact thresholds at tax 0/2/4, insufficient blue mana despite sufficient total
    mana, optional untapped versus tapped land-drop forecasts, unflagged Command Zone cards,
    repeated estimates and duplicate-instance candidate suppression.
- [x] Every implemented removal/graveyard/exile trigger produces one owner choice for a commander
  and none for ordinary creatures; both Yes and No behave identically for human and AI input.
- [x] A commander can have tax 0, then 2, then 4 after successive affirmative returns. Casting,
  declining a return, and replaying an already resolved response do not add another two.
- [x] For a base cost such as `{2}{U}`, tax 2 yields `{4}{U}` and tax 4 yields `{6}{U}` in every cost consumer, while the original base cost and non-commander costs remain unchanged.
  - [x] Verify cost comparison, payment thresholds, proposal validation/execution, AI candidate
    costs and human tooltips at tax 2/4. Preserve printed costs and ignore stored tax metadata
    for unflagged cards, including displaying zero applied tax in their tooltips.
- [x] Pending choices survive save/copy/load with valid remapped IDs; stale or duplicate answers
  cannot move a different card, affect another session, duplicate the commander, or charge twice.
- [x] Tests cover ownership versus control, both destination zones, multiple return cycles,
  human/AI parity, cost recalculation, pending-save round trips, and documented placeholder limits.
  - [x] Pass the isolated 173-test backend interaction regression suite, then the final
    27-test commander suite including the additional restricted-grant case; pass 38 focused
    frontend tests, Checkstyle, TypeScript lint and the production frontend build.

### 9. Implement spell and ability target selection

- Select source cards from hand/battlefield for spells and battlefield/graveyard for abilities.
- Preserve source zone and instance ID separately from target IDs.
- Let the admin define allowed target zones and selection count.
- Support player, creature, permanent, type, controller, and relevant-card restrictions.
- Present human target selection and equivalent structured AI choices.
- Validate source and target IDs against the active game and approved eligible set.
- Require explicit admin-defined eligible targets for unsupported card text.
- Route source and targets through the existing decision/approval/queue flow.
- Do not claim to implement arbitrary spell effects merely by selecting targets.

**Acceptance criteria**

- Invalid, changed, duplicate, hidden, or inaccessible targets are rejected.
- Queue entries show source and targets.
- Supported action execution occurs only after required approval.

### 10. Implement sacrifice choices

- Let admin configure required/permitted count and permanent eligibility.
- Distinguish ownership from control.
- Support creature, land, artifact, enchantment, and other configured permanent types.
- Provide searchable human selection and structured AI selection.
- Validate every selected instance, control state, ownership state, and count.
- Move sacrificed cards to graveyard and handle tokens consistently.

**Acceptance criteria**

- Insufficient eligible permanents, control changes, duplicate IDs, and stale cards are rejected clearly.
- Human and AI parity uses the same server validation.

### 11. Complete attacker and blocker declaration

Status: the human dialogs, shared actions and administrator review are implemented. Still
open: AI attacker/blocker input through the orchestrator (see AW-11 and AW-12).

#### 11a. Make the attacker and defender declaration workflow smoother (frontend)

The current flow works, but takes several clicks and waits for 4-second polling.

- [ ] Guide the current player into the declaration when the Declare attackers phase starts,
  with an explicit "No attack" choice, instead of relying on the player to find the button.
- [ ] Add "Attack with all eligible creatures" per defender and clear-all/undo controls.
- [ ] Allow selecting attackers and blockers directly from the battlefield areas on the game
  page as an alternative to the dialog.
- [ ] Show the card detail preview (full art and rules text) on hover or focus in both dialogs.
- [ ] Keep unsubmitted attacker selections when the dialog is closed or the page reloads.
- [ ] Show a persistent combat status: waiting for the administrator, which defenders still
  have to block, and the final attacker/blocker overview for all involved players.
- [ ] Refresh an open dialog when the board changes, keeping the choices that are still legal
  and explaining which ones were removed.
- [ ] Deliver combat updates promptly instead of waiting for the next poll.
- [ ] Let the administrator review all blockers of one combat together and apply the confirmed
  damage and life changes with one explicit action.
- [ ] Decide whether the administrator may enable automatic approval of legal attacks.
- [ ] Verify both dialogs in a browser: light and dark mode, many cards, small screens,
  keyboard-only use and drag and drop.

- Add separate attacker and blocker decisions.
- Add separate human attacker and blocker dialogs.
- Deliver equivalent structured choices to AI players.
- Let the attacker dialog select eligible attackers and defending players.
- Show power/toughness and multiplayer combat totals individually.
- Build the blockers dialog using the defender mockup as layout/reference:
  - Attackers area
  - Defenders for selected attacker
  - Remaining battlefield
  - Accessible drag and non-drag assignment controls
- Show shield badges on blocked attackers and keep badges independent of selected attacker highlighting.
- Preserve assignments when switching between attackers.
- Prevent a creature from being assigned to multiple attackers unless rules explicitly permit it.
- Show power blocked, blocker toughness, estimated damage to attacker, and life damage.
- Show lifelink gain attributed to the correct controller.
- Ignore trample overflow for this feature.
- Treat first strike, prevention, conditional, and unsupported damage interactions as incomplete estimates requiring manual admin resolution.
- Display the mockup disclaimer:
  - "Damage numbers are estimates, computed values may differ from final numbers due to instant speed spells and buffs"
- Persist partial assignments across refresh, switching, and save/load.
- Confirm only the complete attacker/blocker mapping for server review.
- Do not apply estimated life or creature damage by merely dragging cards.

**Acceptance criteria**

- Mockup fixture produces 3 attackers, 2 blockers on Thancred, 1 on Aerith, and 2 unassigned creatures.
- Shield badges show 2 and 1 and remain visible across selection changes.
- Unblocked and blocked damage totals are correct under explicit test assumptions.
- Lifelink is attributed to the attacker’s controller.
- Unsupported interactions are not presented as exact results.

### 12. Implement card return and exile choices

- Let admin configure source zones, destination, amount, and eligibility.
- Support graveyard, battlefield, hand, and other future source zones.
- Present human selection and equivalent AI decisions.
- Allow multiple distinct cards where permitted.
- Validate ownership, control, source zone, destination, eligibility, count, and card instance.
- Remove cards exactly once and update all card areas.
- Keep inaccessible opponent hands private.

**Acceptance criteria**

- Return versus exile, multiple cards, changed cards, duplicate IDs, and pending save/load work behave correctly.

### 13. Extend life-change workflows

- Replace or supplement direct Set Life with source-linked gain/loss decisions.
- Let a human select the source from hand/battlefield and submit a gain/loss request.
- Let admin send an AI template specifying affected player, amount, source, gain, or loss.
- Support opponent-owned sources in the admin UI without leaking private information.
- For optional life payments, offer `PAY LIFE` or `DO NOT PAY AND SACRIFICE SOURCE`.
- Do not offer sacrifice for ordinary mandatory life loss.
- Support multiple choices such as draw, gain life, or create tokens.
- Validate option, amount, source, ownership/control, and state.
- Apply exactly the chosen result.

**Acceptance criteria**

- Gains, losses, payments, sacrifices, missing sources, and denial behave correctly.
- Human and AI choices produce the same game state.

### 14. Complete token feature requirements

- Complete a circular green plus-style Play control that appears only for an expanded card area.
- Add copy-existing-card and create-custom-token radio choices.
- Add searchable battlefield autocomplete for copy sources.
- Support copy-source cards across all four battlefields.
- Add independent legendary and temporary flags.
- Expand custom-token fields for:
  - name
  - power
  - toughness
  - up to two colours
  - ability keywords
  - creature/subtype/type selections
  - quantity 1-99
- Provide database-backed or shared token subtype suggestions where practical.
- Ensure temporary tokens are destroyed automatically at the end of the owner’s turn.
- Keep destroyed or removed tokens out of graveyards unless an explicit rules effect says otherwise.
- Add stacked token visualization with:
  - multiple borders
  - stack count
  - separate stacks for counter combinations
  - no stacking with equipment or aura attachments
- Add partial stack quantity selection for tap, untap, counters, destroy, and exile.
- Split stacks whenever quantity or counter state differs.
- Preserve attachment/una attach behavior:
  - one equipment/aura attachment target at a time
  - clear attachment references on destroy/exile
  - send attached aura to graveyard when a creature dies
  - leave equipment on battlefield when an attached creature dies/exiles
- Make Treasure tapping and sacrifice for one mana of any colour actually usable in the mana/action system.
- Keep pending token decisions recoverable through save/load.

**Acceptance criteria**

- Custom, copied, temporary, stacked, countered, equipped, and attached tokens behave consistently.
- Stack split and destroy/exile quantities are exact.
- Temporary cleanup executes once per owner turn.
- Snapshots preserve token identity and attached state.

## P0/P1: Finish orchestrator and AI boundary work

### 15. Complete public and private AI context

- Complete the public game context and recent events.
- Complete reliable playable-card and mana information.
- Support unsupported mana rules explicitly instead of implying legality.
- Ensure every game-relevance estimate distinguishes:
  - mana estimate
  - timing
  - land-drop legality
  - alternate/phyrexian costs
  - summoning sickness
  - active mana pool
  - unsupported abilities
- Keep API keys server-side and away from AI model prompts and participants.
- Enforce self-scoped tools end to end.
- Add reliable multi-seat, multi-game, stale-context, and hidden-card tests.

**Acceptance criteria**

- The AI cannot read another player’s private zones through prompt, direct tool, or API bypass.
- All estimates state their limitations.
- Context remains scoped to the current saved active game.

### 16. Complete action proposal validation and execution

- Extend proposal validation beyond limited cast, attack, phase, and token cases.
- Complete cast target and mana legality checks only where supported.
- Complete approved action execution and rejection feedback.
- Add explicit unsupported-capability responses instead of silent success.
- Prevent stale proposals from executing.
- Test duplicate, rejected, approved, altered, and replayed proposals.

**Acceptance criteria**

- Only server-approved and currently valid actions execute.
- Rejections cannot leave partial state.
- Admin UI reports exact unimplemented or unsupported parts.

### 17. Add batched parameter-bound lease requests

- Implement the remaining batched access-request flow in the administration queue.
- Send decisions only on explicit admin submission.
- Bind every lease to server-side scope and parameters.
- Preserve individual approval states in a combined response.
- Add automatic delivery and orchestrator-only tools only after the security boundary is complete.

**Acceptance criteria**

- Batched requests are atomic in review state.
- One granted item cannot broaden another item’s permissions.

### 18. Preserve orchestrator chains across save/load

- Copy or restore decision queue, history, linked messages, replies, access requests, leases, and pending scry state.
- Verify full multi-player MVP scenario ownership across turns and triggered abilities.
- Test interrupted chains after restart, save/load, game switch, and AI outage.

**Acceptance criteria**

- Any slot can be human or AI.
- Decision ownership can move between players while one turn remains active.
- Interrupted chains resume from a safe and explicit state.

### 19. Add reliable retry/resend controls

- Add resend/retry for eligible pending AI decisions and decision-related messages.
- Reuse and improve existing Route-to-AI behavior.
- Identify current attempt and failure state.
- Ignore late responses from superseded attempts.
- Prevent duplicate decisions, approvals, messages, or game actions.
- Preserve retries after restart and save/load.

**Acceptance criteria**

- Retry after Ollama outage succeeds.
- Concurrent clicks and repeated requests create no duplicate work.
- Completed or stale decisions are never executed again.

### 20. Complete real-time and notification behavior

- Evaluate WebSocket/SSE or equivalent real-time delivery.
- Add human notification delivery for decisions and direct messages.
- Preserve outstanding notifications persistently.
- Show clear waiting, sent, answered, completed, rejected, and failed states.

**Acceptance criteria**

- Human players receive or can discover the latest outstanding work.
- No notification is lost solely because of a temporary frontend/backend issue.

## P1: Complete game rules and UI ideas

### 21. Complete Peace Time enforcement

- Extend peace time beyond life loss and battlefield removals.
- Block attacker declarations during configured peace-time turns.
- Block removal, exile, destroy, and damage effects during configured peace-time turns.
- Block life loss to all players and prevent damage counting as specified.
- Clarify turn numbering and whether starting life or first-round edge cases alter the period.
- Add UI and server-side parity.

**Acceptance criteria**

- Peace Time is not only a saved value or display label.
- Every supported attack/removal/damage path follows the same server rule.
- Unsupported effects fail clearly rather than silently bypassing peace time.

### 22. Complete Hearthstone/Manacrystal behavior

- Treat ManaCrystal as a real persistent or turn-created game instance, not only a frontend convenience.
- Add one crystal during the active player's upkeep before draw.
- Filter all land cards from each deck and opening hand.
- Replace library/land card-effect behavior with or route to ManaCrystal creation as designed.
- Count crystals in available-mana endpoints.
- Ensure “search for land/add land” effects add the correct crystal or human-handled result.
- Preserve the ManaCrystal across save/load and frontend/backend synchronization.

**Acceptance criteria**

- A Hearthstone player receives a predictable, linear mana source and cannot rely on MTG lands.
- AI playable/mana estimates include crystals.

### 23. Complete game setup UI

- Verify and polish new-game setup for Commander, Brawl, and Custom.
- Show exact player count and starting life defaults.
- Allow starting life 1-999.
- Allow player count 2-4 only for Custom.
- Allow mana rule and peace-time configuration.
- Preserve all rules in save slots and snapshot copies.
- Verify Brawl grid for exactly two players, one upper and one lower.

**Acceptance criteria**

- Invalid combinations are rejected in both UI and backend.
- Reopened saved games show the correct mode and layout.

### 24. Complete the planned-play workflow

- Add the AI turn sequence of draw, mana check, public-board check, and plan submission.
- Add human feedback and invalid/confirm/executed states.
- Expand planned-play JSON so all new battlefield cards and new lands are represented.
- Include target card/player metadata for spells and abilities with targets.
- Include spell text, mana cost, color, owner, and target details where available.
- Make planned play update only from an explicit human button/action confirmation.
- Add counterspell opportunities for other AI players based on the posted plan.
- Improve visibility of plan versus executed board changes.

**Acceptance criteria**

- AI and human players can distinguish pending plan, invalid plan, and executed plan.
- Public endpoints expose no private card details.
- Plan text is advisory and cannot mutate game state.

### 25. Complete human/AI communication step-by-step for each turn

- Add a turn-progress view showing prompts, decisions, player responses, approvals, execution, and failures.
- Support separate step states and parent/response threads.
- Show source and target cards for every gameplay step.
- Allow human and AI viewing according to seat permissions.
- Provide retry and resend controls from the actual step.
- Record timestamps and game versions.

**Acceptance criteria**

- An administrator can reconstruct one complete turn or triggered chain.
- Private steps are not visible to other seats.

## P1/P2: AI memory and graph history

### 26. Complete automatic AI summary behavior

- Confirm or implement threshold triggering at 8,000 characters or 10 messages.
- Preserve 20 recent messages after summarization.
- Bound summaries to about 1,000 characters.
- Retry failed summarization automatically later without losing history.
- Exclude stale or non-seat-scoped summaries.
- Add Last Updated and source-message count.
- Add collapsible golden-highlighted summary UI.
- Add per-seat save and generate controls.
- Remove only successfully summarized older messages.
- Test large, failed, concurrent, and restarting summarization runs.

**Acceptance criteria**

- Prompt size remains bounded.
- Memory is never shared across seats unless explicitly included.
- Existing summary remains unchanged on failure.

### 27. Implement the graph-history prototype

Follow [neo4j_or_relate_db_for_ai.md](neo4j_or_relate_db_for_ai.md) as the latest graph specification.

- Capture the existing PostgreSQL event and action flows.
- Limit the initial prototype to one end-to-end confirmed-action/denied-action use case.
- Persist the graph across restarts.
- Keep PostgreSQL/JPA as the source of truth.
- Keep the graph as a derived, rebuildable projection.
- Use Relate only for a single-writing-backend-process deployment.
- Verify Relate 1.7.0+ artifact availability and Java 25, Windows, native runtime, packaging, and startup options.
- Add explicit Spring configuration and lifecycle management.
- Externalize the store path.
- Prevent multiple backend instances from opening the same persistent store.
- Keep JPA/PostgreSQL transactions independent from Relate.
- Define a transactional PostgreSQL outbox for graph projection if none exists.
- Add retry and idempotent event projection keyed by stable event ID.
- Define reconciliation/rebuild from canonical PostgreSQL events.
- Do not let graph failure change confirmed PostgreSQL game state.

**Required event model**

- Stable event ID
- game ID
- actor/player ID
- deck ID if known
- turn number
- sequence within turn
- timestamp
- action type
- source card ID
- target IDs
- allowed/denied result
- normalized denial reason
- typed action detail
- visibility/owner
- retention and deletion policy

**Graph schema and queries**

- Start with `Game`, `Player`, `Deck`, `Turn`, `Move`, and `Card`.
- Use relationships such as `HAS_TURN`, `HAS_MOVE`, `MADE`, `USES_CARD`, and `TARGETS`.
- Preserve move order with stable sequence or `PREVIOUS`.
- Use PostgreSQL IDs as graph IDs.
- Add uniqueness constraints.
- Provide parameterized queries for:
  - actions by player or deck
  - allowed/denied actions
  - denial reasons
  - card/target combinations
  - compact next-turn AI context
- Keep Cypher in application services.
- Never execute model-generated or unvalidated write Cypher.

**Privacy and access**

- Enforce authorization before every graph query.
- Exclude opponent private hands and hidden ongoing actions.
- Limit live game history to the player’s own permitted state.
- Separate public completed-game history from private ongoing-game history.
- Deny guessed IDs and alternate graph/API query bypasses.
- Apply the same filter to direct history APIs and AI prompt context.

**Testing and operations**

- Add event mapping, allowed/denied, ordering, retry, and idempotency unit tests.
- Add isolated Relate integration tests for write/read, close/reopen, and rebuild.
- Add adversarial privacy tests.
- Add graph-unavailable and graph-write-failure tests.
- Verify PostgreSQL remains intact and retry succeeds without duplicates.
- Measure memory, startup, write, load, query, and representative game-volume limits.
- Verify backup/restore and rebuild.
- Record an explicit decision to keep Relate or migrate to Neo4j.
- Migrate to Neo4j if cluster/multi-process writes, memory footprint, or restore/recovery requirements cannot be met.

**Acceptance criteria**

- A known game situation produces deterministic, privacy-filtered context.
- Graph failure is visible and recoverable.
- Private opponent information cannot leak.
- PostgreSQL remains authoritative.

## P2: Cross-feature test and regression backlog

### 28. Run cross-feature human/AI parity tests

- Test every shared interaction for human and AI delivery.
- Compare resulting game state and queue records.
- Assert approval differences:
  - admin-authenticated human actions may execute without redundant approval
  - AI requests retain existing approval requirements
- Test unauthorized seats, stale game versions, duplicate confirmations, and repeated retries.
- Test mixed human/AI games and independent pending decisions by seat.
- Test late responses and superseded attempts.

### 29. Test save/copy/load and snapshot workflow

- Round-trip partial scry, surveil, search, discard, target, sacrifice, combat, life, token, and decision state.
- Test refresh, session switch, save, overwrite, copy, snapshot, and load.
- Verify remapped IDs and queue links.
- Verify old UI state disappears when a game changes.

### 30. Complete the blocker mockup verification fixture

- Render three areas and counts.
- Select Thancred and verify two blockers.
- Select Aerith and verify Sygg.
- Verify Thancred shield badge 2 and Aerith shield badge 1.
- Verify Thancred is not left with a stale selection.
- Verify unblocked Loran has no shield badge.
- Verify 7 attacker power, individual damage assignments, defender damage, and lifelink attribution.
- Exercise search, drag, keyboard fallback, undo, Show-field, and reopen.

## Deferred or unresolved items requiring explicit product decisions

These items should remain TODO until the product chooses a policy:

- Whether the unified message model replaces or wraps the current queue entities.
- Whether all human UI actions must pass through a persisted `Action` row.
- Whether basic text messages from AI players are allowed beyond decisions, and exactly how the 15-second/6-per-two-minute cooldown is reset.
- Whether the graph database should be persistent beyond the first prototype.
- Whether game history is visible to all players or only to the owning player while live.
- What exact card and action fields are retained in graph history.
- Whether temporary tokens survive the end-of-turn cleanup when effects or player settings change.
- Whether equipment/aura attachment cleanup is automatic for every card movement or remains partially manual.
- Whether Peace Time blocks only attacks/removal/life damage or all life-affecting effects.
- Whether Hearthstone mode creates ManaCrystals in the backend, frontend, or both.
- Whether arbitrary spell and combat effects become rules-engine supported or remain administrator-routed manual workflows.

## Optional, later: several games running at the same time

**Status: optional and not scheduled. Complicated; likely requires a medium-sized rework.**

The server currently has one active game for everyone. Loading a save switches the game for all
connected player and administrator browsers, so separate tables (for example, a dozen ongoing
games supervised by administrators) cannot run side by side on one server.

- [ ] Bind each browser session (player or administrator) to its own selected game instead of
  the single global active game.
- [ ] Let loading in game administration select which game that administrator manages, without
  switching any other table.
- [ ] Scope requests, live session events, AI deliveries, messages, decisions, access leases,
  administration queues, and auto-save to the selected game.
- [ ] Keep seat assignments, admin-controlled seats, and private information isolated per game.
- [ ] Test concurrent games, including two tables acting at once and one table loading or
  switching saves while another continues.
