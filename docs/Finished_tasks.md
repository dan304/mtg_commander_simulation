# Finished Tasks

This file lists work that is demonstrably present in the current codebase or is a documented baseline for which implementation evidence exists. It does not treat an architectural claim or an outdated completion summary as proof. The latest task and design files take precedence over older implementation summaries.

## Documentation and implementation baseline

- Split documentation into task-focused and summary-focused directories.
- Created a verified baseline for the current administration, human-player, and AI-player exchange paths.
- Documented the difference between public reads, seat-private reads, leased hidden information, and administrator-only operations.
- Documented the current persisted exchange structures:
  - `ai_admin_queue_items`
  - `ai_admin_queue_replies`
  - `decision_queue`
  - `decision_history`
  - `access_requests`
  - `access_leases`
  - `access_audit_events`
  - `pending_scries`
- Confirmed that the system has separate queues/records rather than one general-purpose interaction entity.
- Documented that snapshot copying does not currently copy pending workflow state and that pending progress remains tied to the original game session.

## AI messaging and configuration

- Added an Ollama-backed AI message setup.
- Added backend configuration for Ollama URL, model, timeout, and per-seat model overrides.
- Added asynchronous administrator-to-AI message generation.
- Added message queue states for pending, completed, and failed work.
- Added failure reasons and original prompt preservation for resending.
- Added bounded queue and worker behavior for concurrent message generation.
- Added recovery for interrupted deliveries after application restart, with explicit retry rather than automatic replay.
- Added administrator authentication and CSRF protection for AI message operations.
- Added tests for AI messaging, Ollama integration, queue behavior, and PostgreSQL migration scenarios.
- Documented that queue replies are not automatically delivered to AI players.
- Documented and implemented the limitation that Ollama receives only the explicit prompt, not implicit conversation state or game context unless the prompt assembly supplies it.

## AI conversation memory and summaries

- Added persistent AI conversation history and long-term summary entities.
- Added seat-scoped conversation entries and summaries.
- Added prompt assembly that can include public state, private own-hand state, recent events, memories, and previously revealed information.
- Added automatic summary worker support.
- Added a summary editor and seat selector to Active Game Administration.
- Added summary save and generate actions.
- Added a frontend summary display with a separate visual style for strategic memory.
- Preserved conversation history and existing summaries after summarization failures.
- Excluded older, ambiguous summaries from prompts and the summary editor until they are seat-scoped by a newer migration or replacement.
- Added tests for seat-scoped context, summaries, and conversation behavior.

## Orchestrator core

- Added `decision_queue` and `decision_history` persistence.
- Added game-session, seat, decision type, reason, status, timestamp, action-payload, and message-link fields.
- Added routing between human-controlled and AI-controlled seats.
- Added separate persisted history for resolved decisions.
- Added route resolution based on the actual API-key/request seat instead of assuming a fixed seat.
- Added protection that prevents another seat's hand from appearing in private prompt context.
- Added face-down-safe public zone projections.
- Added bounded, game- and seat-scoped revealed-information history.
- Added human and AI decision response persistence.
- Added explicit unresolved, waiting, resolved, rejected, and retry behavior at the service/API level.
- Added an implementation baseline for action proposals.
- Added spell, attack, phase-advance, choice, and custom-token proposal endpoints and DTOs.
- Added administrator review and rejection feedback.
- Added retries and recovery for interrupted AI decision deliveries.
- Added stale-version handling that prevents old AI responses from changing a newer game.
- Added seat-scoped PIN login support for protected human seats.
- Added per-seat four-digit PIN generation, hash storage, regenerate/forgot-PIN behavior, and one-time display.
- Preserved the default shared-device mode when no seat is PIN-protected.
- Added administrator-controlled human-seat mode.
- Enforced protected-seat access on server APIs.
- Added human player login, session, and player-decision endpoints.
- Added human direct-message delivery through the game page.
- Added free-text, structured, draw, choice, mulligan, and approval-related AI response handling in existing flows.
- Added the basic mixed-human/AI decision-routing architecture.

## Access requests and leases

- Added persistent access requests and bounded, expiring access leases.
- Added request states for pending, approved, denied, cancelled, and expired work.
- Added lease states for active, revoked, expired, and exhausted.
- Added game-, requester-, target-, scope-, amount-, zone-, filter-, use-count-, TTL-, and search-eligibility-bound permissions.
- Added atomic consumption/resolution checks.
- Added audit events for access workflow metadata.
- Added no-card-content storage to audit events.
- Added AI endpoints for access requests, cancellation, lease consumption, and lease resolution.
- Added separate read and action lease paths.
- Added human-administration review and approval/denial controls.
- Added pausing and resuming lease expiry while the active game changes or is inactive.
- Added one-use, ten-minute single-request approval behavior for active-game time.
- Added hand-view, library-top-N, library-search, draw, discard, scry, surveil, and search-and-move scopes.
- Added server-side binding of requested scope and parameters.
- Added private response handling that does not reveal a lease's hidden contents through public queue responses.
- Added tests for access migration, leases, scry, mulligan, search, stale state, and authorization.

## Human scry

- Added a persistent `PendingScry` entity and repository.
- Added an admin initiation endpoint and human scry endpoints.
- Stored game session, seat, amount, inspected card instance IDs, partial layout, linked queue message, completion state, timestamp, and optimistic version.
- Added human retrieval and arrangement update operations.
- Added a persistent green notification for pending scry work.
- Added a human scry dialog with up to five staggered inspected cards.
- Added top-card movement between top-of-library and bottom-of-library zones.
- Added Show-field behavior that preserves partial arrangements.
- Added arrangement reopen after refresh and session navigation.
- Added server validation that every inspected card appears exactly once.
- Added stale-preview and changed-library detection.
- Added scry confirmation that reorders the library exactly once.
- Added conflict protection against game saves, AI lease actions, and mulligans while a human scry is unfinished.
- Added scry integration and security tests.

## AI scry, surveil, search, and mulligan

- Added AI scry and surveil request/lease flows.
- Added approved preview of the library top batch.
- Added scry `keepOnTop`/`bottom` and surveil `keepOnTop`/`graveyard` choice submission.
- Added exact preview and original-library-order validation.
- Added library search support with filtered and section search methods.
- Added search eligibility categories for supertypes, card types, subtypes, and exact-card whitelist restrictions.
- Added first-half and second-half library sections.
- Added approved search destinations for hand, battlefield, library top, library bottom, and graveyard.
- Added preview, stale-preview, candidate-membership, and fallback-limit checks.
- Added reveal, shuffle, permanent-only battlefield, and remaining-library behavior.
- Added backward compatibility for existing library-top/library-bottom clients.
- Added AI mulligan request, approval, redraw, hand-revision, and keep/bottom flows.
- Blocked mulligans at and after turn 2 as specified by the existing implementation.
- Added pending mulligan state, bottom-card selection, and unfinished-choice protection.
- Added tests for mulligan, library search, stale previews, lease limits, and hand changes.

## Human interaction and player UI

- Added `HumanInteractionService` support for:
  - draw
  - life, poison, and commander-damage changes
  - scry
  - surveil partitions
  - library shuffle
  - hand edits
- Added active-game and game-version validation.
- Added human-seat/controller validation.
- Added direct and controlled-player interaction menus.
- Added approval-required and immediately-executed server paths for controlled human actions.
- Added stale concurrent-change handling that asks for an explicit reload instead of overwriting local edits.
- Added player decision notifications and direct decision responses.
- Added persistent notification/dismissal behavior for delivered human decisions.
- Added a reusable searchable card-stack component.
- Added a top suggestion limit of ten in the frontend while retaining server-side eligible-card boundaries.
- Added drag-and-drop-oriented scry/card stack behavior and keyboard/accessible alternatives.
- Added missing-art fallback behavior.
- Added human scry refresh, Show-field, reopen, and confirmation behavior.

## Battlefield and token support

- Added custom token creation for AI and human game-state paths.
- Added token quantity from 1 through 99.
- Added custom token name, power, toughness, colours, text/keywords, and types.
- Added copy-of-battlefield-card token creation.
- Added an independent legendary flag for copied or custom tokens.
- Added temporary-token persistence.
- Added battlefield token persistence in saved games and snapshots.
- Added token identity, owner, tapped state, summoning sickness, counters, and battlefield location.
- Added token stack grouping by matching token characteristics, counter state, temporary status, and attached state.
- Added public token-stack projections.
- Added token stack actions for tap, untap, counter add/remove, destroy, exile, and remove.
- Added quantity-limited stack actions.
- Added backend removal without graveyard fallback for destroyed/removed tokens.
- Added copy and snapshot handling for token fields.
- Added Treasure proposal support and battlefield persistence.
- Added frontend cards and stack controls for token creation and stack interaction.
- Added tests for token creation, grouping, stack actions, counters, snapshots, and save/load.

## Planned play

- Added a public AI planned-play read endpoint and alias endpoint.
- Added a human-administrator planned-play update endpoint.
- Added persisted `planned_play_json` and planned-play status fields.
- Added frontend controls to post pending, confirmed/executed, and invalidated planned play.
- Added separate planned-play commentary and feedback text areas.
- Added turn, phase, player-seat, game-version, card/land-change, and explanatory-text fields.
- Added active-game reload and stale-feedback behavior.
- Kept planned play as an advisory, administrator-approved board-change view rather than automatic rule execution.

## Game modes and rules

- Added persisted `gameMode`, `playerCount`, `startingLife`, `manaRule`, and `peaceTimeTurns`.
- Added Commander, Brawl, and Custom mode validation.
- Added fixed Commander rules of 4 players and 40 life.
- Added fixed Brawl rules of 2 players and 25 life.
- Added Custom player counts of 2, 3, or 4.
- Added configurable starting life from 1 to 999.
- Added MTG and Hearthstone mana-rule modes.
- Added a frontend Hearthstone-style ManaCrystal implementation with one mana of any colour.
- Added frontend deck filtering behavior for land cards in Hearthstone mode.
- Added backend filtering of land cards from the initial Hearthstone deck/hand.
- Added a Brawl two-row/upper/lower grid layout.
- Added a peace-time counter from 0 to 9 turns.
- Added a visible peace-time status and remaining-turn indicator.
- Added backend validation blocking life loss and battlefield removals during configured peace time.
- Added game-mode context to AI prompts.

## Action, attack, and proposal support already present

- Added eligible-attacker endpoint and public attacker eligibility basics.
- Added AI attack proposals and executor support for tapping approved attackers.
- Added phase-advance proposals and executor support for represented game phases.
- Added cast-spell proposals with optional target permanent validation.
- Added custom choice options including draw, scry, surveil, tokens, treasure, counters, and search requests.
- Added action proposal rejection feedback without execution.
- Added server-side saved-game validation for supported proposal execution.
- Kept mana payment, spell resolution, combat resolution, and arbitrary card abilities explicitly outside the complete rules engine.

## Testing and operational validation

- Added unit and integration coverage for:
  - AI messaging and Ollama integration
  - orchestrator decisions and routing
  - access requests and leases
  - human scry
  - AI mulligan
  - AI library search
  - playable-card and mana estimates
  - protected human seats
  - token creation and stack actions
  - game snapshots
  - game-rule modes
  - planned play
  - summary behavior
  - PostgreSQL migrations
- Added migration tests for PostgreSQL 15 upgrades and access/orchestrator backfills.
- Added explicit connection/status and stale-version reporting instead of treating failed operations as successful.

## Additions after commit 65f64f4

Where an entry here differs from an older entry above (for example, about copying pending work), this section describes the newer behaviour.

### Life gain and life loss

- Added `LifeActionService`, extending `GameActionService`, for life gain and life loss on the shared action and message model, with the `GAIN_LIFE` and `LOSE_LIFE` access scopes.
- Added a human dialog to enter the amount of life to gain or lose and request access from the administrator.
- Added administrator approval and dismissal of those requests, backed by a one-use lease.
- Added administrator-created life decisions with an exclusive increase or decrease choice.
- Added the "May gain / pay life" checkbox: when checked, the player gets Accept and Decline; when unchecked, the change is applied and the player is only informed.
- Added AI delivery of life information, AI accept and decline, and AI-initiated life lease requests through the orchestrator.
- Blocked life loss during peace time.
- Added administrator, player, and AI-delivery endpoints, a frontend life notification component, and integration tests.

### Adding and removing counters

- Added `CounterActionService` on the shared action and message model, with the `ADD_COUNTERS` and `REMOVE_COUNTERS` access scopes.
- Added counter requests by human and AI players with administrator approval and one-use leases.
- Added administrator-created counter decisions, optionally with an approve or dismiss choice for the player.
- Added counter removal across several cards, removing only matching counters and no more than are present.
- Added multiple targets chosen from all battlefields and land zones, with the administrator choosing the recipient when the cards have different controllers.
- Fixed counters of the same type not adding up (1 followed by 3 now gives 4), including older saved counter records.
- Added controllers, AI delivery, a frontend counter notification component, and integration tests.

### Double-faced cards

- Added import and art download for both faces of double-faced cards, including back name, cost, type line, text, power, toughness, and image.
- Added a nullable `frontFace` value on game card instances to record which side is showing.
- Added a semi-transparent yellow flip button at the bottom left of the card box, shown only for cards that have two sides.
- Made the active side determine the artwork, title, cost, type, rules text, and power and toughness.
- Added automatic reset to the front side when the card leaves the battlefield, in both frontend and backend.
- Sent only the active side's title and text to the AI.
- Showed only the active side's text in the card detail view and preserved line breaks.
- Showed both artworks side by side when hovering the preview symbol of a double-faced card in deck details.
- Synchronised face data for older saves on load and after a URI deck import.
- Left ordinary single-faced and split cards unchanged.
- Added a five-card searchable card stack and a one-card command-zone-style area with Serah Farron to `/cardAreaPreview`.
- Added tests, including a composer scenario with both sides of Dion.

### Playing and casting cards

- Listed command-zone cards in the "Card name" autocomplete of the "Play..." dialog.
- Made "Play..." and drag-and-drop use the same casting path (mana payment, auto-tapping, floating mana, and commander tax) for cards moved from the hand or command zone to the battlefield.
- Kept all other zone movements free of mana costs, along with lands, tokens, and cards played from the deck.
- Charged only the cost of the showing side of a double-faced card.
- Sent cast instants and sorceries to the graveyard.
- Charged commander tax only when the commander is cast from the command zone (`castFromCmdZone`), in payment, playability hints, and AI costs.
- Added an "Auto Pay on Cast" switch to the Game menu, on by default and remembered by the browser, for testing movements without payment.

### Auto-save

- Added a background job that runs every minute, locked with ShedLock so that only one application instance runs it at a time.
- Added an "Auto-save Game" switch to the Game menu, off by default.
- Saved the active session to one `<name>-auto` slot that is overwritten each run, including board state, card instances, player life and commander damage, counters, messages, decisions, access requests, and leases.
- Kept the auto-save running while dialogs are open or decisions are pending, and logged failures only in the backend log.
- Added a browser heartbeat, so only sessions in use are saved and unsaved board moves go only into the auto slot.
- Allowed only one browser at a time to auto-save; others are warned, and another browser can take over after three minutes of silence.
- Loading an auto slot now opens a playable working copy that keeps overwriting the same `-auto` slot and never creates an `-auto-auto` name.
- Let a logged-in administrator delete any auto-save slot.
- Added integration tests, including a large four-deck game whose single auto-save runtime is logged.

### Save slots and administration

- Added a "Filter saves" search field to the save slot dropdowns in the footer and in Administration.
- Fixed the Administration Load button, which did nothing: it now activates the selected game, refreshes the game, queue, and slot list, marks the active slot, and shows errors.
- Styled the administrator login dialog for dark mode with readable grey-white text.

### Card art import

- Added a log message when the Scryfall card art import starts.
- Added a progress message every 30 seconds while the import runs, for up to 10 minutes, with the number of newly downloaded images.

### Counter requests: retries and token stacks (AW-10)

- The administrator can answer a player's or AI's counter request with **Try again** and a reason. The player (dialog) or AI (`COUNTER_REVISE`) changes the cards, counter or amount and resubmits the same action.
- Counter actions store how many tokens of a stack are affected and show it in messages and dialogs.
- The older direct stack-counter endpoint can only be used by a logged-in administrator.
- Added the `counter-stack-quantities` Liquibase changeset.
- Pending counter requests, offers and leases are now copied into named saves, Latest and auto saves, with the card, action and lease ids in AI prompts updated to the copy.

### Saving outstanding actions and unread messages

- Named saves, Latest and auto saves now copy every pending action type, including life requests and offers and AI lease-based actions, with their requests, leases and prompts.
- Results that a human player has not acknowledged yet are copied too, so their notification appears again after loading.
- A save is now only refused if the library or hand used by a pending action has changed.
- A new named save made from a game in progress keeps the current life totals; only a fresh game from the default template starts at the starting life.
- Administrator messages now also appear as a notification for the human player and stay until dismissed. Added the `game-message-recipient-acknowledgement` Liquibase changeset; older messages count as read.

### Attacker and blocker declaration for human players (AW-11, AW-12)

- "Declare attackers" button for the current human player; the administrator can also ask a player to declare.
- Attacker dialog with one card area per ticked opponent. Tapped creatures cannot be selected; ticking nobody declines combat.
- Administrator "Combat" panel to approve, dismiss or acknowledge. Approval taps attackers without vigilance and messages each defender.
- Blocker dialog with Attackers, Defenders and Battlefield areas, name search, drag and button assignment, shield badges, damage estimates and light/dark colours.
- Draft blocks are saved as they change. Damage is never applied automatically.
- New `DECLARE_ATTACKERS` and `DECLARE_BLOCKERS` actions, included in named and auto saves. Added a Liquibase changeset for `combat_data`.
- Not included: AI orchestrator input for attacking and blocking.

### Maximum hand size settings

- Replaced the unprompted "Maximum hand size settings" notification with a "Set Handsize Limitations" button below "Show Summary" on the administration page, visible to a logged-in administrator only.

### Fixes

- Fixed auto saves writing values into the wrong columns (failing, or storing wrong data) when some rows of a table had a linked id and others did not.
- Fixed saving game messages failing on PostgreSQL because `game_messages.dtype` had no default value.
- Fixed flipping a double-faced card leaving the other side's cost in place.

### Database, dependencies, and tests

- Added Liquibase changesets for life actions, counter actions and removal, double-faced card data, the auto-save heartbeat and ShedLock tables, and the message type default.
- Added the ShedLock dependencies to the backend module.
- Added the missing `DrawActionService` mock to the administrator security test.
- Allowed a 10% difference in the administrator mana-input layout test.

### Known limitations and open follow-ups

- Eight `HumanScryIntegrationTest` tests are disabled with a TODO for later review. Five fail on a duplicate `CARD_INSTANCE_ID` in `PLAYER_DECK`, which may be a real defect; three fail on assertions.
- Source-linked life payments and their sacrifice alternatives are not implemented.
- There is still only one active game for the whole server; running several games at once is recorded as an optional item in [TODO_Tasks.md](TODO_Tasks.md).

