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
Latest, and snapshots. Ordinary pending legacy admin requests and choices can also be copied;
unsupported decision payloads are rejected rather than silently dropped. The new discard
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
  - [x] Copy pending discard actions and remap their hand-card IDs and shared prompt/reply IDs.
  - [x] Copy administrator-authorized AI scry actions without leases and remap inspected cards and messages.
  - [ ] Copy lease-based AI scry actions with their lease and executable approval proposals; unsafe copies remain blocked.
  - [ ] Copy pending administrator and player decisions, AI scries, leases, and access requests
    with their payloads and references.
  - [x] Reject copy/overwrite when pending legacy decisions or actions cannot be safely copied.
  - [x] Reject stale save preparation without reactivating the previously loaded game.
- Block overwrite/copy where pending state cannot be remapped correctly.
- Remap game-card instance IDs and dependent message/decision/lease references when copying to another slot or snapshot.
- Fail explicitly instead of silently losing or mislinking pending work.
- Dismiss stale notifications and dialogs when switching away from the originating game.
  - [x] Clear decision and message notifications on an active-slot mismatch during polling.
  - [ ] Push active-session changes to open clients and cover missed events and reused slot IDs.
- Restore only the correct game and seat after refresh or reconnection.
- Preserve lease expiry pause/resume behavior.

**Acceptance criteria**

- Save, overwrite, snapshot, copy, switch, refresh, and load round trips preserve or deliberately cancel every outstanding interaction.
- No old dialog can apply choices to a new game.
- Pending state is never copied with stale card-instance IDs.

### 8. Add discard and maximum-hand-size decisions

- [ ] Let an admin or effect request an exact or range-based discard count.
  - [x] Provide an administrator backend endpoint for exact or ranged requests against a saved game.
  - [ ] Connect effects and automatic cleanup to this workflow.
- [ ] Let a human choose eligible cards from a searchable hand dialog.
  - [x] Provide a seat-authorized, CSRF-protected backend endpoint for selecting card-instance IDs.
- [ ] Let an AI submit exact card-instance IDs.
  - [x] Provide an AI-key-authenticated selection endpoint scoped to the key's seat.
  - [ ] Integrate AI orchestrator prompts and automated responses.
- [ ] Automatically check the active player's hand at cleanup.
- [ ] Generate a discard decision only when the hand exceeds the configured maximum.
- [ ] Request only the excess number, not the entire hand.
- [ ] Support configurable or effect-adjusted limits, including no maximum.
- [ ] Add Send/Resend and Deny controls for generated cleanup decisions.
- [x] Record backend denial reasons and outcomes.
- [ ] Recheck hand size and card eligibility immediately before application.
  - [x] Revalidate the original hand and selected card IDs before administrator approval.
  - [ ] Recalculate the applicable maximum hand size for cleanup-generated decisions.
- [ ] Reapply the choice after stale hands or reloads only after explicit validation.
  - [x] Reject changed hands and prevent repeated execution; copied pending selections retain remapped IDs.

**Acceptance criteria**

- Hands below, at, and above seven behave correctly.
- Modified and disabled limits are respected.
- [x] No cards are discarded on denial.
- [x] Repeated approval cannot discard the same cards twice.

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
