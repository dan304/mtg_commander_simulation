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

- [ ] Introduce a general-purpose persisted message model instead of relying on only queue items, decisions, replies, access records, and scry records.
  - [x] Persist a shared extensible text-message base with admin, human, and AI conversation endpoints.
  - [x] Include sent text messages in subsequent AI prompt and summary history, scoped to the game and player.
  - [ ] Move existing decision, access, action, and queue workflows onto the shared base (see tasks 2 onward).
  - [x] Deliver admin text to AI seats and persist generated replies in the original thread.
  - [x] Include the seat's summary and conversation history, process existing structured AI action calls, and expose failed delivery with retry.
  - [ ] Move decision routing and its results onto the shared message base rather than the legacy queue.
    - [x] Require the expected slot for human-player decision polling and clear stale notifications
      on an active-game mismatch.
    - [ ] Publish active-session change events and handle reconnects, in-flight requests, and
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

### 6. Replace and extend the scry-surveil-search UI with a shared stack workflow

- Generalize the scry component for configurable two- and three-zone layouts.
- Add configurable labels, card ordering, and search behavior without changing ordinary card areas.
- Preserve scry behavior for up to five staggered cards.
- Implement persistent human surveil notifications and dialogs.
- Show top-of-deck and graveyard zones for surveil.
- Require every inspected card to be assigned before confirmation.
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
  - [ ] Copy lease-based AI scry actions with their lease and executable approval proposals; unsafe copies remain blocked.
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
- [ ] Let an AI submit exact card-instance IDs.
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
  - [ ] Spend floating mana in shared human/AI casting and retain immediate tap-source
    overproduction for another spell.
    These follow-ups are explicitly deferred: the current pool is informational only.
  - [x] Persist `floatingManaExpires` per player/save, enabled by default for existing and
    new players. Give admins a per-player checkbox; authenticate and version/session-scope
    updates, retain the setting in saves/copies, and ignore forged board-save values.
  - [x] On successful End Turn advancement, after cleanup is resolved, empty all players'
    pools whose expiration flag is enabled; retain disabled pools unchanged. Do not expire
    on phase changes, pending/failed cleanup, ordinary saves or same-turn copies.
    Publish the resulting pool/setting changes through the existing live updates.
  - [ ] Add finer step/phase mana expiration if subsequently desired; current expiration
    intentionally occurs only at End Turn.
  - [ ] Implement arbitrary spell/timing/stack resolution.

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
- [ ] Treat tax as additional uncoloured/generic mana for commander instances only, preserving
  the original coloured requirements. Update every relevant cost calculation and consumer:
  effective mana-cost totals, affordability and playable-card checks, payment calculation,
  human casting, AI proposals/validation, and UI/orchestrator cost displays.
  - [x] Apply tax in backend cost totals, affordability, cost comparisons, mana-payment plans,
    estimates and commander-cast validation without altering coloured requirements.
  - [x] Finish human commander casting integration and show base versus tax-adjusted effective
    costs in commander tooltips while retaining printed card costs unchanged.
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
- [ ] Playability tests cover insufficient mana, exactly sufficient mana, coloured requirements,
  zero and accumulated commander tax, optional land-drop forecasts, and an unflagged card in
  the Command Zone. Repeated estimates neither duplicate candidates nor change tax or zones.
- [x] Every implemented removal/graveyard/exile trigger produces one owner choice for a commander
  and none for ordinary creatures; both Yes and No behave identically for human and AI input.
- [x] A commander can have tax 0, then 2, then 4 after successive affirmative returns. Casting,
  declining a return, and replaying an already resolved response do not add another two.
- [ ] For a base cost such as `{2}{U}`, tax 2 yields `{4}{U}` and tax 4 yields `{6}{U}` in every
  cost consumer, while the original base cost and non-commander costs remain unchanged.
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
