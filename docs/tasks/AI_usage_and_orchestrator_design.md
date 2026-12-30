Expansion on the orchestrator, full on capabilities for an AI agent to play full turns with all information necessary available

# Commander AI Orchestrator Design Document (Revised Version)

## Implementation progress

### Commander-return actions

AI `CAST_SPELL` proposals now accept `cardInstanceId` and `sourceZone: "COMMAND_ZONE"`.
The commander must be flagged, owned by the player and actually in that Command Zone;
approval revalidates the exact instance and its tax-adjusted affordability before movement.
Existing hand-cast request constructors and hand-index hints remain compatible. AI context
uses zone-aware playable candidates with instance/source identity, including eligible commanders.
Human unsaved-board companion estimates are exposed at `POST /api/game/playable-card-hints`.
Casting now executes a concrete payment shared by approved hand and commander casts: selected
immediate mana sources tap and required life payments are deducted. Hybrid/Phyrexian choices,
generic tax, multi-mana sources and pain-source life costs use the same estimate/payment engine;
it prefers ordinary mana to Phyrexian life and free colour production to pain where available.
Failed payment and repeated approvals cannot spend mana or move the card. Floating mana is now
persisted independently per `PlayerGameState` and retained in ordinary saves, named/Latest
copies and snapshots. Authenticated human admins can add W/U/B/R/G/C mana for any active
human or AI seat at `POST /api/admin/floating-mana`, with `slotKey`, `gameVersion`,
`interactionKey`, `seat` and `mana` (a colour/amount map). `GET /api/admin/floating-mana`
returns the current pools. Client board-save pool values never grant mana.
Each addition sends a shared information-only message (`responseRequired=false`) describing
the added amounts and total available mana. It does not create an action/decision, require
acknowledgment, invoke Ollama or count as an unanswered player message. The admin panel and
game board display the pool and consume live session updates.
Each player's persisted `floatingManaExpires` defaults to true, including existing saves.
The admin checkbox uses `POST /api/admin/floating-mana/expiration` with the same session,
version and seat fields plus the boolean `floatingManaExpires`. Disabling expiration does
not itself clear or add mana. Board-save DTO values cannot change this admin setting.
Successful End Turn advancement clears every player's enabled pool after cleanup has
resolved, while disabled pools retain their mana. Pending discard decisions, phase changes,
ordinary saves and same-turn copies do not clear pools; save copies retain independent settings.
Shared human/AI hand and commander casting now spends floating mana first, then uses supported
tap sources for any shortfall. Fixed colours, actual colourless mana, generic cost/tax,
hybrid choices and Phyrexian mana/life alternatives use the same non-mutating payment search.
Playability hints include the pool. Execution deducts the exact pooled amounts, taps selected
sources and pays required life only after validation; failed or replayed casts cannot spend twice.
The public card-play announcement lists the exact colours/amounts spent, life paid and remaining
floating pool (including an explicit `none` for empty pools).
Retaining newly generated tap-source surplus and finer step/phase expiration remain deferred.
The admin manually resolves spell effects, supported by automated suggestions; a full rules
engine is outside the intended project scope.
Human commander drag/drop saves current board edits and invokes the same backend casting path.
The frontend consumes Command Zone hints and displays base and effective commander costs separately.

Commander identity uses the existing persisted `GameCardInstance.commander` flag. A supported
administrator removal or a saved manual movement into graveyard/exile creates a
`COMMANDER_RETURN` action and shared administrator prompt addressed to the **owner**, not
necessarily the current controller. The card stays in that destination until an explicit answer.

AI owners receive the prompt asynchronously after commit, using the usual conversation,
summary and private/public context assembly. Respond with exactly one structured action:

```json
{"message":"Return my commander","actions":[{"type":"COMMANDER_RETURN","data":{"actionId":123,"version":0,"returnToCommandZone":true}}]}
```

`false` is No; omitted or text-valued answers are rejected. Humans and AI use the same resolver:
Yes moves the same instance into its owner's Command Zone and adds two to its persisted tax;
No leaves it in place without changing tax. Replays, wrong owners, stale versions, changed
destinations, old active-slot identities and tax overflow cannot execute the choice.
This simulator's requested tax rule charges on affirmative return, **not on casting**.

HTTP endpoints:

- Administrator removal: `POST /api/admin/commander-removals` with `slotKey`, `gameVersion`,
  optional `interactionKey`, `commanderId`, and `cause` (`REMOVE`, `DESTROY`, `SACRIFICE`, `EXILE`).
- Human owner: `GET /api/player/commander-returns?slotKey=...&seat=...` and
  `POST /api/player/commander-returns/{id}/choose?slotKey=...&seat=...`.
- AI owner: equivalent `/api/ai/v1/me/commander-returns` endpoints authenticated by `X-Api-Key`.
- Administrator inspection/choice: equivalent `/api/admin/commander-returns` endpoints.
- Choice bodies contain `version`, boolean `returnToCommandZone`, and optional `interactionKey`.
- Human casting: `POST /api/player/commander-casts` with `slotKey`, `gameVersion`,
  `interactionKey`, `seat` and `cardInstanceId`.
- Human removal: `POST /api/player/commander-removals`, with the administrator removal
  fields plus `actingSeat`; this must match the current controller, not necessarily the owner.
- Read-only live board: `GET /api/game/active-state?interactionKey=...`, using the normal
  protected-seat projection without activating any save slot.

Administrator mutations require an authenticated human administrator and CSRF protection;
player mutations require the appropriate protected human seat or administrator, while preserving
unprotected shared-device play. Protected player casts await admin approval; controlled human
admin casts can execute immediately only with the trusted session skip-approval setting.
Pending actions and their threads are copied into ordinary, named, Latest and snapshot saves
without answering them. Copies remap instance/message IDs and resolve independently. A choice
whose commander disappeared from a replacement save is cancelled with an explicit historical
reason, not applied to another card. Existing commander identity, ownership and tax are
authoritative backend state, not values that an old client can overwrite while saving.
Untargeted exact-instance pending Command Zone cast proposals also survive ordinary/named save
copying with remapped IDs; missing instances are marked for resubmission, never silently replaced.

The agreed commander-focused removal scope is implemented: destroy respects intrinsic and
supported unconditional granted indestructible; sacrifice, manual removal and exile use their
distinct movement rules. Attached Auras go to their owners' graveyards, while Equipment and
Fortification stay on the battlefield and detach. Invalid attachments are rejected before
mutation. Detected removal replacements, applicable regeneration and conditional/restricted indestructible
are explicitly unsupported rather than silently resolved; arbitrary triggered abilities,
regeneration shields and the full replacement/state-based-action engine remain outside this scope.
Peace-time removal restrictions remain enforced.

Human owners receive an explicit Yes/No dialog. "Answer later" does not answer and leaves a
reopenable notification. Same-session SSE snapshots now include `gameVersion`; after-commit
commander/public action events trigger safe read-only board and pending-choice refreshes, with
five-second choice polling as a fallback. Session changes cancel old requests and clear obsolete
dialogs. Another client's updates never silently discard unsaved local board/phase/rule edits;
the UI instead preserves them and requests an explicit reload before further stale operations.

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
twenty of its recorded reveals. Reveals may be stale. They also include the existing playable-hand-card
estimate and the same estimator's available tap sources, including alternative outputs, damage and creature-spell
restrictions, for the MTG mana rule only. Other mana rules are explicitly reported as unsupported. These are not
legality checks: timing, land drops, additional and alternative costs, mana already
in a pool and unsupported abilities are not verified; X is estimated as zero and Phyrexian mana is not paid with life.
The last 20 public events are included: token creation and token-stack actions are recorded automatically,
and administrators can add public reports in Active Game Administration. Coverage is incomplete; browser moves
are not inferred from saves, and admin reports are not independently verified. Event history is scoped to the
saved game and is not copied to new snapshots. Stack size remains unavailable rather than being inferred.

Human players use their own player area and interaction menu on `/cmdgame`; ordinary moves remain
drag-and-drop and do not require a separate announcement. Interaction requests use the menu's seat
without asking for an API key.
Shared-device play requires no login by default. When an administrator enables login for a human seat,
the generated four-digit PIN should be shown once and stored as a hash; a forgotten PIN must be
regenerated. The game-state API now projects private deck and hand zones for seats that are not the authenticated
protected seat. Protected-seat saves merge only the authenticated player's submitted state into the
saved game. Unauthenticated mutations are blocked while PIN-protected seats exist, and token/stack
actions are restricted to the authenticated seat or the administrator. Default shared-device mode is
preserved while no human seat has PIN protection enabled.

For development, an authenticated administrator can mark multiple human seats as **Admin controls this
player** in Deck Assignment. Those menus are gold and use the human-player workflow; other menus retain
administrator behavior. The Game menu switches between requiring and skipping approval for actions
initiated as a controlled player. Skipping is checked on the server and lasts only until that admin
login ends. Other protected human players cannot use opponents' interaction menus. Shared-device mode
without protected seats continues to be trust-based.

Controlled and PIN-authenticated players can request draw, life/poison/commander-damage changes,
scry, surveil, shuffle, and hand edits against a saved active game. Approval is required by default.
Immediately executed actions update the displayed player state when it can be reconciled safely; if
the local board changed concurrently, the page asks for an explicit reload instead of overwriting edits.
Actions approved later change the saved game; reload the game to display those changes. Approved scry
opens the existing scry notification and arrangement workflow. Stale game versions or changed card
lists are rejected and must be requested again after loading the current game. Pending
HUMAN_INTERACTION proposals do not prevent saving. Ordinary saves retain the decision; named saves,
Latest, and snapshots copy its complete request and remap library/hand selections and partitions
to the destination's card IDs, slot, and version. Saving never executes the request.
Unchanged saves and activation/deactivation refresh the expected version of still-valid requests;
actual gameplay changes do not revive stale requests. Copies with stale context or missing cards
remain pending, retain their request details, and explicitly require resubmission before approval.

The administration message composer can also target a human seat. New direct messages and delivered
decisions appear on the game page for the PIN-authenticated player or an administrator controlling
that seat; direct messages remain visible until acknowledged. Older messages are not backfilled.
Approval and rejection of an interaction generate a message; timeout outcomes do not yet do so.
Free-text decision responses and draw, scry, surveil, and token choice options are supported;
search and counter choices still require additional UI and are not submitted as if supported.
The new seat and message fields and decision-history result require applying the database migrations.

For delivered human decisions, `GET /api/player/decisions?seat=N&slotKey=S` requires either that seat's
PIN-authenticated session or an administrator controlling that seat. It rejects a different active slot;
the player UI clears stale notifications on its next poll. A structured response can be submitted to
`POST /api/player/decisions/{id}/respond` with `seat`, `slotKey`, and `response` (the same JSON
action-response format used by AI players). The response uses the existing action validator and is
recorded in the administration queue; any action approvals required by that validator still apply.
The POST requires the `X-XSRF-TOKEN` header. Player login issues the matching cookie.
`GET /api/player/session` reports the currently authenticated protected seat.
Admin-initiated human scry uses a separate session-scoped workflow. On the game page an authenticated
administrator selects a human player's Scry action and enters an amount. The saved library must match
the board; save first if it has unsaved library changes. A persistent green notification opens the
stack dialog for the administrator or the PIN-authenticated target player. Card placements are saved
after each move, and Show field dismisses the dialog without losing them. Confirmation validates the
exact preview and ordering, updates the library and records the result in the administration queue.
Pending human scry arrangements survive refresh and switching away from and back to the same session.
Named saves, Latest, and snapshots copy pending arrangements and remap their game-card references.
The existing human endpoint retains legacy queue notifications for compatibility, but new human
scries also have shared message threads and use the same scry validation and deck-ordering service
as AI players.
No notification is shown for an empty pending list. A backend connection or version failure is reported
separately because it is not possible to determine whether choices are outstanding.
Named saves, Latest, and snapshots also preserve ordinary pending legacy admin-request and choice
decisions without executable payloads. Waiting human deliveries are copied; in-flight AI deliveries
become pending for an explicit retry. Unsupported decision payloads or inconsistent deliveries block
copying rather than being silently lost. Pending human-interaction proposals are supported as
described above. Pending actions of every type (including AI lease-based ones) are copied with
their requests, leases, queue items and prompts, as are unacknowledged human results and unread
administrator messages. A copy is refused only if the library or hand that a pending action refers
to has changed.
For AI decisions, a response generated against an older active-game version is discarded and the
decision becomes pending for retry, including when a user switches away from a game and back.

Discard decisions use shared persisted messages/actions and human/administrator UI. An administrator calls
`POST /api/admin/discards` with `slotKey`, `gameVersion`, `seat`, `minimum`, `maximum`, and `reason`.
The target human can list `GET /api/player/discards?slotKey=S&seat=N` and submit
`POST /api/player/discards/{id}/select?slotKey=S&seat=N`; the target AI can use the corresponding
`/api/ai/v1/me/discards` paths with its API key. Selection contains `version` and `cardIds`.
Human mutations require the CSRF header. An administrator can inspect pending selections for
any seat through `GET /api/admin/discards?slotKey=S&seat=N` and approves or denies through
`POST /api/admin/discards/{id}/approve` or `/deny` with `slotKey`, `seat`, and a body containing
`version` and `reason` (required for denial). Approval checks the saved hand and selection again
before moving cards; denial moves none. Pending discards and their linked messages are copied with
remapped card IDs. Human selection is currently inline; the planned searchable hand dialog remains open.
The administrator UI supports approval, denial, retry, and per-player hand-limit controls, discovering
the actual participants through `GET /api/admin/discards/seats?slotKey=S`.
Hand limits are read/changed at `/api/admin/discards/hand-limit?slotKey=S&seat=N`;
changes use POST with nullable `maximum`. The default is seven,
zero is valid, and null means unlimited. Automatic card-effect limit derivation is not implemented.
Cleanup on load, save, copied-game activation, and approved phase changes creates a discard
for exactly the excess over that player's current persisted limit. Advancement waits for approval
or explicit denial. Denial discards nothing and waives only that player's current cleanup turn.
Changed hands/limits supersede stale requirements without granting a waiver; approval revalidates
the hand, selection, and current limit. `/api/admin/discards/{id}/resend` resets selection with a
reason and reuses a prior player-reply thread when available. Pending selections, limits,
cleanup metadata, and explicit waivers survive named saves, Latest, and snapshots.

AI prompts dispatch asynchronously after commit through the existing Ollama delivery workflow.
Pending discard actions and eligible hand details join existing conversation and summary context.
The orchestrator returns `DISCARD_CHOICE` with `actionId`, `version`, and exact `cardIds`;
the same backend selection/approval service handles human and AI choices. AI selection does not
discard cards before administrator approval.

`GET /api/game/session-events` streams committed active-session identity changes over SSE.
Persisted revisions distinguish switching sessions and replacing an already active save slot.
Connection/reconnection snapshots and heartbeats cover missed events. Player interaction panels
and administrator queue/summary requests reset immediately on identity changes or disconnect;
stale reads/mutations are cancelled and stale identity-bearing saves are rejected. Unsaved board
state is retained for inspection, but interaction requires reloading the correct game.

Single-request approvals from the queue grant one use for ten minutes of active-game time. When the
active game changes or is cleared, pending access requests and active leases stop expiring until that
game is loaded again; their remaining time resumes on activation. Permissions already expired at
the moment of the switch are not revived. Existing inactive games begin pausing when the migration runs.
The request's scope, target,
zone and filter are bound server-side; a hand-view lease reveals the whole hand rather than limiting
the number of cards. An approval or denial is saved for the requesting seat's next prompt, but does
not automatically wake the AI. Clearing the queue removes notifications, not the underlying access
requests; outstanding requests remain available in Endpoints Overview. Batched requests, automatic
delivery, and the orchestrator-only tool boundary remain unimplemented.
Action proposals are validated against the saved game. Admin approval executes supported cast, attack,
phase-advance and custom-token proposals, and rejection records feedback without executing them. Casts
move a uniquely named card out of hand; attacks tap eligible attackers; phase changes use the phases
represented by the game. Mana payment, spell effects, combat resolution and ability effects are still
admin-managed. Token proposals specify quantity, type, numeric power/toughness, colours and ability text;
the abilities are not automatically enforced. Generic choices remain unsupported.

AI decision and direct administrator-message prompts now describe a structured JSON action response.
The server validates a batch of up to ten actions transactionally and submits individual cast, attack,
phase and token proposals for separate review. It also supports draw requests and use of an approved
draw lease. Mulligan requests and keep choices use the workflow below. A draw lease use or mulligan
request must be sent alone because it changes the game or reveals a new hand. Free-text responses remain
visible for manual review and do not execute actions. Model replies are not given player API keys.

### AI scry and surveil

Surveil now uses the same persisted action/layout service as scry. Start an authorized action
for either player type with `POST /api/admin/actions/surveil`, using the same request fields
as scry below. For AI seats, the shared message worker automatically includes inspected cards
and the usual seat-specific context/summary under `YOUR PENDING SURVEIL ACTIONS`. Return a
single `SURVEIL_CHOICE` with `actionId`, `version`, `keepOnTop`, and `graveyard`. Every inspected
instance must appear exactly once; all-top and all-graveyard choices are valid. Confirmation
keeps the uninspected library tail unchanged and appends selected cards to the existing
graveyard in the chosen order. No bottom-of-library destination is accepted for surveil.

Human players receive the persistent searchable stack dialog with Top and Graveyard zones;
each arrangement is saved before confirmation and can be reopened after Show-field/refresh.
Protected-human starts go through the existing `/api/player/interactions` approval policy
with action `SURVEIL` and no preselected partition; approval opens the shared layout rather
than moving cards. Shared-device starts use `POST /api/player/surveil`. Pending/layout/
completion endpoints are `GET /api/player/surveil`, `PUT /api/player/surveil/{id}`, and
`POST /api/player/surveil/{id}/complete`, scoped by `slotKey`/`seat`. Layouts contain `version`,
`stack`, `top`, an empty `bottom`, and `graveyard`; completion returns both `libraryIds` and
`graveyardIds`. Human-seat authorization and CSRF protect mutations. Named saves, Latest,
and snapshots preserve non-lease layouts and remap their cards/shared message threads.

An administrator can start a shared scry for either player type with
`POST /api/admin/actions/scry`, using `slotKey`, `gameVersion`, `seat`, `amount`, and the complete
saved `libraryIds` list. Administrator session authentication and CSRF protection are required.
For an AI seat this automatically sends the persisted prompt to Ollama using the normal seat-scoped
conversation context and summaries. The prompt exposes only inspected cards, including their instance
IDs and rules text, under `YOUR PENDING SCRY ACTIONS`.
The AI returns one `SCRY_CHOICE` action with `actionId`, `version`, `keepOnTop`, and `bottom`.
Every inspected card must appear exactly once, in the desired top or bottom order. This scry has
already been authorized by the administrator, so its completion uses the same backend checks and
deck reordering as a human confirmation, without an extra approval step. Invalid, stale, duplicate,
wrong-seat, or already-completed choices cannot execute. Failed Ollama delivery can be retried through
the existing shared-message retry endpoint. Administrator-authorized actions without leases can be
copied with their card and message references remapped. Frontend controls for starting AI scries
through this new endpoint are not yet wired.

The AI can request scry or surveil with a target and amount. Once the administrator grants the lease,
the AI can call `PREVIEW_LIBRARY` and, on a subsequent explicitly sent prompt, see the approved top
batch. It submits the complete batch as `LIBRARY_CHOICE`, specifying top order and cards for the bottom
(scry) or graveyard (surveil). The administrator separately approves or rejects that exact choice.
The server checks the requester, game, lease, batch membership and original library order again before
moving cards. If the preview becomes stale, revoke the lease and grant a new request. An exhausted,
revoked or expired lease cannot be used. The direct resolution endpoint remains blocked.
For both scry and surveil, `PREVIEW_LIBRARY` creates a shared action linked to the lease and use
number, and `LIBRARY_CHOICE` persists its proposed top/bottom or top/graveyard ordering before
administrator review. Approval uses the same shared application code as human completion. Rejection persists the reason and
`TRY_AGAIN` state, and the AI can submit a corrected choice while the lease remains valid.
Expired or revoked lease-backed scries are excluded from pending-library locks. Their copied
leases and executable approval decisions remain unsupported, so saves that would lose those links
are explicitly blocked. The same compatibility-copy limitation applies to leased surveil.

### AI library searches

The AI submits `SEARCH_REQUEST` with a target, amount, search method and its destination, reveal,
shuffle and battlefield-tapped settings. Review and approve it in **Endpoints Overview**, not the
message queue: the administrator must explicitly choose either all library cards or eligibility
restrictions. The searchable type selector supports multiple supertypes, card types and subtypes;
selections are ORed within a category and ANDed across categories. An optional exact-card whitelist
can further restrict the result. Both restrictions are persisted in the lease and enforced independently
of the AI's preferences, including for fallback results.

1. **Filtered search:** accept a card-text filter and a comma-separated list of card types. A card
   matches if its text matches or at least one requested type matches. Return all matches for the AI
   to inspect and let it select up to the approved quantity. If fewer matches exist than the approved
   quantity, include a message stating that and automatically offer the second method for the
   remaining quantity. The AI specifies the fallback section in the original request.
2. **Section search:** `searchFirstHalf` selects the first or second section of the library. The
   first section contains `min(library size, max(40, ceil(library size / 2)))` cards; the second
   contains the remaining cards, with no overlap. Either section can therefore be empty. Show that
   section to the AI and allow it to choose up to the approved quantity.

After the grant, the AI calls `PREVIEW_LIBRARY` and sees candidates in its next explicitly sent prompt.
It submits `SEARCH_CHOICE` with the selected card IDs in desired order. A separate administrator approval
executes the stored choice; rejection moves nothing. The server rechecks the full library snapshot,
lease, eligibility, candidate membership and fallback limit. A stale preview requires a new request and
lease. Destinations are hand, battlefield, library top or library bottom; when shuffle is selected for
a library destination, the remaining library is shuffled before the selected cards are placed. A
requested reveal is recorded as public game events. Only permanent cards can be moved to the battlefield.
Apply the new database migration before using search calls.

AI responses may propose a batch of actions; each action needs its own review. The administrator
explicitly sends approval or rejection responses to resume the AI rather than automatically waking it.
Batch items must not bypass their individual approvals, and stale actions must be revalidated when
executed. AI models must not receive player API keys.

### AI mulligan flow

At game start, an administrator can send the **Opening Hand - Mulligan** template. The AI can request
a mulligan, then the administrator approves or denies it in Endpoints Overview. After approval, an
explicitly sent follow-up lets the AI call the mulligan action again to draw; the next prompt includes
its updated hand. The existing seven-card hand goes on the bottom, the next seven cards are drawn, and
the remaining library is shuffled before the draw result is returned. At least seven other cards must
be in the library, so none of the previous hand can be redrawn.

The first and second mulligans allow seven cards to be kept; the third allows six, the fourth five,
and so on. The AI submits exactly the number of bottom cards required, in order (an empty list keeps all
seven). This choice is persisted for administrator approval, not applied immediately. A changed hand,
rejected or repeated decision cannot apply the old selection. Mulligan requests and choices are blocked
from turn 2 onward. The new database migrations must be applied before using these features.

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
## Choice decisions and hidden-information memory

- Admin creates a CHOICE decision (POST /orchestrator/decisions/choice) with 2-10 options: DRAW, SCRY, SURVEIL, TOKENS, TREASURE, COUNTERS, SEARCH. The AI answers with exactly two actions: CHOOSE_OPTION plus the matching request (DRAW/SCRY/SURVEIL/token/ADD_COUNTERS/search request), whose values must match the chosen option. Admin lease/proposal approval still gates execution.
- New AI actions: CHOOSE_OPTION, ADD_COUNTERS, HAND_VIEW_REQUEST, LIBRARY_TOP_REQUEST, USE_VIEW_LEASE. Viewing results are stored as per-session, per-seat memories with a turn number.
- Memories are marked outdated once 4 turns have passed; the job runs when the turn number advances (GameStateService.save). GET /revealed-information accepts includeOutdated (default false).
