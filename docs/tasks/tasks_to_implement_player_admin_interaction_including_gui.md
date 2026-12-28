# Tasks: player-admin interactions and GUI

## Intended goal

Implement persistent human-player surveil and library-search interactions with the same game rules, validation, messaging and approval boundaries as the corresponding AI interactions. Humans need visual notifications and dialogs; AI players receive messages and respond through the backend.

As far as possible, reuse the existing orchestrator's messaging, access requests, leases, decisions, approval and execution code. Do not duplicate this logic merely because the player is human. Extract shared domain logic where useful, while keeping human UI and AI message delivery appropriate to each player type.

An action initiated by a logged-in admin should not require that admin to approve it a second time. AI requests and choices must continue to follow their existing approval requirements. Both paths must enforce the same applicable server-side card, permission and game-state checks.

## Implementation tasks

1. **Generalize the searchable card stack.**
   - Adapt the existing scry-specific component to support configurable two- and three-zone layouts, labels, card ordering and drag-and-drop, without changing ordinary `card-area` behavior.
   - Keep the scry interaction working: show up to five staggered cards, allow the top card to be moved between zones, and let a player search a zone and bring a selected card to the front.
   - Replace or extend the search control with an autocomplete-style dropdown showing at most **10 matching suggestions**. This limit must not restrict the eligible cards, the number selected, or what can be found with another search.
   - Retain accessible controls for moving cards and handling missing card art.

2. **Implement the human surveil notification and dialog.**
   - Let an authenticated admin initiate surveil for a selected player and enter the amount. Route an AI target through the established AI decision/message workflow rather than opening a human dialog.
   - For a human target, show a persistent green, bold, top-right notification such as `Action sent by Admin: Surveil X`. It has no timeout and opens a foreground dialog on click.
   - Show the inspected stack and two destination zones labelled **Top of deck** and **Graveyard**. Allow moving the top card between zones and changing the order. Confirm is enabled only after all inspected cards have been assigned.
   - Provide **Show field** to hide the dialog without losing any placements. Reopening the notification restores the arrangement.
   - On confirmation, put the chosen cards on top in the chosen order and move graveyard cards out of the library into that player's graveyard. Update the displayed card areas from the confirmed game state.

3. **Implement the human search notification and dialog.**
   - Add an admin-initiated search action with a configurable number of cards, optional card-type/supertype/subtype eligibility filters and a destination. An unrestricted search of the whole library must also be possible.
   - Show a persistent, clickable notification for the target human player and a foreground dialog with two stacks: the searchable eligible deck cards and the selected destination, labelled with the configured target area.
   - Support selecting multiple distinct cards when the action permits it, moving selections back and forth, **Show field**, saved placements and confirmation according to the action's permitted count. The library stack need not be empty to confirm.
   - Reuse the existing server-side search eligibility, approved-candidate and preview validation; UI filtering alone must never authorize a choice. Preserve existing search behavior, including configured reveal, shuffle and other lease options.

4. **Add administration controls and execute every search destination.**
   - Let the admin select any of the following `SearchTargetArea` values when setting up a deck search: `BATTLEFIELD`, `LANDZONE`, `HAND`, `TOP_OF_DECK`, `GRAVEYARD`, `EXILE`.
   - Execute all selected cards into the configured destination, including multiple cards where allowed, and update the appropriate frontend card areas and other clients from the authoritative result.
   - Cards moved to another zone must leave the library and occur in the destination exactly once. `TOP_OF_DECK` is the exception: those cards remain in the library, reordered as selected. Surveilled cards assigned to the graveyard likewise leave the library.
   - Reconcile the new enum with existing search contracts: the current backend uses `LIBRARY_TOP` and also supports `LIBRARY_BOTTOM`. Preserve existing AI leases and clients, including legacy bottom-of-library behavior, through an explicit compatible mapping or migration rather than silently changing their meaning.

5. **Connect decisions, authorization and administration messages.**
   - Connect notifications, drag-and-drop arrangement changes and confirmation to controller and service operations. Persist the arrangement on the backend, scoped to the game session and player seat.
   - Reuse the existing request, lease, decision and action-validation machinery wherever applicable. Admin-initiated actions must not introduce a second approval, while AI-originated requests and choices must retain their current approval flow. Record each action and its resulting choice in the administration queue with its own meaningful message and status.
   - Support and visibly distinguish pending decisions and messages waiting for a human or AI response from completed, rejected and failed work. Keep outstanding work and its state persistent even if the AI model or backend delivery is temporarily unavailable.
   - Verify the authenticated admin or permitted target human seat, enforce CSRF protections for mutations, and do not expose another player's hidden cards. Validate counts, destination, unique card-instance IDs, exact inspected cards, approved search eligibility and active lease scope on the server.
   - Detect stale previews, concurrent library changes, duplicate confirmations and conflicting edits explicitly. Apply the decision, card movements, lease/status changes and queue updates atomically; do not report success for a failed or partial move.

6. **Preserve outstanding interactions in saves.**
   - Allow games to be saved and another save or earlier turn to be loaded while human or AI choices are pending. Switching games must dismiss the old game's dialog and notifications without applying them to the new game.
   - Include outstanding scry, surveil and search decisions in all relevant save, overwrite and snapshot paths. Preserve their request/lease, status, amount, destination, filters, preview, partial arrangement and administration-message linkage.
   - When copying to another slot or snapshot, remap game-card instance IDs and dependent decision, lease and message references to the copied game. Fail explicitly rather than silently losing or mislinking pending progress.
   - Restore the correct player's persistent notifications and partial placements after refresh, reconnection or loading the saved game. Preserve the existing pause/resume behavior for request and lease expiry while a game is inactive.

7. **Add focused automated tests.**
   - Test both dialogs, persistent notifications, reopening after **Show field**, stack drag/drop and ordering, accessibility controls, no-action empty state and the 10-suggestion limit.
   - Test single and multiple selections, every destination, empty or short libraries, unrestricted and filtered searches, duplicate or unapproved cards, wrong seats, stale previews, concurrent changes and repeated confirmation.
   - Verify that library and destination state, frontend card areas and separate administration-queue messages reflect the committed result. Include the `TOP_OF_DECK` exception and surveil graveyard moves.
   - Round-trip partially completed scry, surveil and search through refresh, session switches, save, overwrite and snapshot/load; check remapped IDs, linked messages and paused lease expiry.

8. **Run human/AI parity and regression scenarios.**
   - Run the existing AI search, scry/surveil, access request/lease, action validation, decision routing and administration-message tests alongside the new human tests.
   - For equivalent human and AI scenarios, compare the resulting game state and queue records, while asserting the intended difference in delivery and approval: visual human choices versus backend AI messages; admin-initiated actions versus AI requests requiring approval.
   - Exercise approval, denial, invalid or substituted cards, optional search filters, lease limits and stale decisions for AI players after the shared code changes. Verify that direct lease resolution cannot bypass required approval.
   - Test mixed human/AI games, private-information isolation and independent pending decisions across seats and saved sessions. Check backward compatibility of existing search destinations and saved leases.
   - Add a realistic end-to-end scenario using a controlled AI response or test double: admin grants an AI action, the AI responds through its normal messaging path, and the same game also completes a human GUI action. Confirm that both reach the correct queue and game state without leaking hidden cards.

9. **Let admins resend pending AI decisions and messages.**
   - In the game administration UI, clearly identify messages and decisions awaiting an AI response and provide an authenticated admin with a **Resend** or **Retry** button for eligible work, including recovery after an Ollama outage.
   - Reuse and extend the existing pending-decision routing and message delivery path where possible. The existing **Route to AI** control already routes pending decisions; verify its retry behavior before adding another route or control. Also cover pending or failed decision-related messages where the current control is insufficient.
   - Resend the same outstanding decision to the correct AI seat and game with its existing context, request/lease and approval state. Revalidate the active session, game version and applicable permissions; surface failures and leave the work recoverable rather than marking it successful.
   - Handle interrupted or stuck in-flight deliveries safely: allow an admin to retry when appropriate, identify the current attempt, and ignore late responses from superseded attempts. Repeated clicks, restarts or simultaneous retries must not create duplicate decisions, approvals, messages or game actions. Preserve useful attempt and failure information for the admin.
   - Test an unavailable model followed by a successful retry; failed and stuck deliveries; retries after restart or save/load; unauthorized requests; concurrent clicks and late responses; and completed or stale decisions that must not be executed again. Verify ordinary AI messaging, human decisions and approval boundaries still work.

## Scry implementation references

The following files were added or changed for the existing human scry dialog and decision workflow. They are references, not a claim that save-slot copying is already complete.

### Backend and controller

- [`PendingScry.java`](../../backend/src/main/java/com/mtg/commander/model/PendingScry.java) and [`PendingScryRepository.java`](../../backend/src/main/java/com/mtg/commander/repository/PendingScryRepository.java) - persisted pending choices.
- [`HumanScryService.java`](../../backend/src/main/java/com/mtg/commander/service/HumanScryService.java) and [`HumanScryController.java`](../../webapp/src/main/java/com/mtg/commander/webapp/HumanScryController.java) - initiation, arrangements, authorization and confirmation.
- [`iteration.xml`](../../backend/src/main/resources/db/changelog/iteration.xml) - pending-scry schema migration.
- [`GameStateService.java`](../../backend/src/main/java/com/mtg/commander/service/GameStateService.java), [`AiLeaseService.java`](../../backend/src/main/java/com/mtg/commander/service/AiLeaseService.java) and [`AiMulliganService.java`](../../backend/src/main/java/com/mtg/commander/service/AiMulliganService.java) - pending-scry library-change guards.
- [`SecurityConfig.java`](../../webapp/src/main/java/com/mtg/commander/webapp/SecurityConfig.java) - route security and CSRF configuration.

### Frontend

- [`scry-notifications.component.ts`](../../frontend/src/main/frontend/src/app/game-page/scry-notifications/scry-notifications.component.ts), [HTML](../../frontend/src/main/frontend/src/app/game-page/scry-notifications/scry-notifications.component.html), [SCSS](../../frontend/src/main/frontend/src/app/game-page/scry-notifications/scry-notifications.component.scss) and [tests](../../frontend/src/main/frontend/src/app/game-page/scry-notifications/scry-notifications.component.spec.ts) - notification, dialog and persistence integration.
- [`searchable-card-stack.component.ts`](../../frontend/src/main/frontend/src/app/game-page/searchable-card-stack/searchable-card-stack.component.ts), [HTML](../../frontend/src/main/frontend/src/app/game-page/searchable-card-stack/searchable-card-stack.component.html), [SCSS](../../frontend/src/main/frontend/src/app/game-page/searchable-card-stack/searchable-card-stack.component.scss) and [tests](../../frontend/src/main/frontend/src/app/game-page/searchable-card-stack/searchable-card-stack.component.spec.ts) - stack presentation and card movement.
- [`HumanScryApiService.ts`](../../frontend/src/main/frontend/src/services/HumanScryApiService.ts) - scry API calls.
- [`game-page.component.ts`](../../frontend/src/main/frontend/src/app/game-page/game-page.component.ts), [HTML](../../frontend/src/main/frontend/src/app/game-page/game-page.component.html), [tests](../../frontend/src/main/frontend/src/app/game-page/game-page.component.spec.ts) and [`game-page.module.ts`](../../frontend/src/main/frontend/src/app/game-page/game-page.module.ts) - game-page integration.

### Backend tests and related references

- [`HumanScryControllerTest.java`](../../webapp/src/test/java/com/mtg/commander/webapp/HumanScryControllerTest.java), [`HumanScryIntegrationTest.java`](../../webapp/src/test/java/com/mtg/commander/webapp/HumanScryIntegrationTest.java) and [`AdminSecurityTest.java`](../../webapp/src/test/java/com/mtg/commander/webapp/AdminSecurityTest.java) - scry authorization and integration coverage.
- [`AiLeaseServiceTest.java`](../../backend/src/test/java/com/mtg/commander/service/AiLeaseServiceTest.java), [`AiMulliganServiceTest.java`](../../backend/src/test/java/com/mtg/commander/service/AiMulliganServiceTest.java) and [`GameStateMulliganTest.java`](../../backend/src/test/java/com/mtg/commander/service/GameStateMulliganTest.java) - library-change regression coverage.
- Existing shared workflow references: [`LibrarySearchService.java`](../../backend/src/main/java/com/mtg/commander/service/LibrarySearchService.java), [`DecisionRoutingService.java`](../../backend/src/main/java/com/mtg/commander/service/DecisionRoutingService.java), [`GameSnapshotService.java`](../../backend/src/main/java/com/mtg/commander/service/GameSnapshotService.java) and the [orchestrator design](AI_usage_and_orchestrator_design.md).

## Additional task list: common player decisions and actions

These are further implementation tasks, not features claimed to be complete. Apply the shared human/AI, queue, approval, pending-state and save/load requirements above to every task below.

1. **Build on shared decision and action infrastructure.**
   - Reuse the orchestrator's existing decision routing, structured AI responses, access requests, leases, approvals and administration queue. Extend shared validators and executors instead of creating parallel rule implementations for humans and AI.
   - Give each decision an owner, game session, source and allowed options or card-instance IDs, quantities and status. Deliver AI choices through backend messages and human choices through persistent clickable notifications and foreground dialogs. Use the reusable searchable stack where card selection is needed.
   - Human dialogs must support **Show field**, preserve partial choices, reopen from the notification and confirm only valid selections. Keep choices pending across refresh, switching games and save-slot copies; remap referenced card and message IDs on copying.
   - Preserve the approval distinction: an action requested by a player awaits the required admin approval; an action initiated or already authorized by the admin is not approved twice. All paths validate server-side and add meaningful status and result messages to the administration queue.
   - Validate actor, controller, allowed zones, unique card identities, filters, counts and current game version. Reject stale, unauthorized, duplicate or concurrent submissions explicitly. Make execution and queue updates atomic and ensure retries do not execute actions twice.
   - Do not expose hidden cards to another player through a dialog, AI prompt or public queue entry. The authenticated admin may review information needed to administer the game; players receive only information they are permitted to see.

2. **Discard cards, including maximum hand size.**
   - **Existing starting point:** [`AiLeaseService.java`](../../backend/src/main/java/com/mtg/commander/service/AiLeaseService.java) has a discard lease execution path that moves selected hand cards to the graveyard. Reuse it or extract its domain logic; do not assume the complete automated or human workflow exists.
   - Let an admin or effect request a specified number of discards, and let the affected human choose cards from a searchable hand stack in a dialog. An AI receives the equivalent decision and submits card-instance IDs. Respect whether an effect requires an exact number or permits a range.
   - When ending a turn, have the orchestrator check the active player's hand during cleanup. With the default maximum of seven, generate an outstanding discard decision only when the hand contains **more than seven** cards; request the excess, not the whole hand.
   - Add that automatically generated decision to the admin queue in a pending state. Provide a **Send/Resend** action that delivers it to the correct human or AI player and allows retry when delivery fails. The admin can also **Deny** the generated prompt when an effect changes or removes the maximum hand size; denying it must not discard cards. Record the outcome and reason in the queue.
   - Support a configurable or effect-adjusted maximum, including no maximum, rather than permanently assuming seven. Do not silently infer unsupported card effects: let the admin correct or deny the prompt. Recheck the hand and limit before applying a choice.
   - Keep turn-end/cleanup progress recoverable while a valid discard decision awaits delivery or resolution. Complete or deny the prompt before proceeding as appropriate, without preventing saving or loading another game.
   - On approved confirmation, remove exactly the selected eligible cards from the hand, put them in the graveyard and update both frontend areas and the queue. Test hand sizes below, at and above seven, modified or disabled limits, denial, stale hands and retries.

3. **Choose targets for spells and abilities.**
   - **Existing starting point:** [`ActionProposalService.java`](../../backend/src/main/java/com/mtg/commander/service/ActionProposalService.java) accepts a limited spell proposal with an optional battlefield permanent ID. It is not a complete target-selection or rules engine.
   - Allow selecting the source card from a searchable combined hand/battlefield stack for a spell, or a battlefield/graveyard stack for an ability, as requested. Distinguish the source from its targets and preserve the source's actual zone and instance ID.
   - Let an admin configure the permitted targets and selection count for the effect: players, creatures or other permanents, including relevant type, controller and other supported restrictions. Present a human with a target-selection dialog; send an equivalent structured target choice to an AI.
   - Check the selected source and target identities against the active game and the effect's approved restrictions both when submitted and before execution. If complete legality cannot be determined from current rules, require an explicit admin-specified eligible set or review rather than presenting an unchecked choice as legal.
   - Route the chosen targets into the existing action/decision and approval flow, show source and targets in the admin queue, and apply any supported resulting action only after its required authorization. Do not claim that selecting targets automatically implements arbitrary spell effects.
   - Test player and permanent targets, combined source zones, multiple instances of the same card, invalid or changed targets, hidden information and both human/AI delivery.

4. **Choose permanents to sacrifice.**
   - Let the admin configure an effect's required or permitted number and eligibility, such as creatures, lands or other permanents controlled by the affected player. Do not confuse ownership with control.
   - Present the eligible battlefield and land-zone cards in a searchable human dialog; send the same eligible choices to an AI. Support selection and deselection before confirmation.
   - Validate that each selected instance is still an eligible permanent controlled by the player and that the count matches the effect. After the required approval, move sacrificed cards to their appropriate owners' graveyards; handle tokens according to the existing token-removal behavior. Update the frontend and queue.
   - Test mixed permanent types, control changes, token sacrifice, duplicate or stale IDs, insufficient eligible permanents and human/AI parity.

5. **Declare attackers and blockers, then show combat results.**
   - **Existing starting point:** the AI can propose attackers and approved attacker execution taps eligible attackers; combat is explicitly described as requiring manual resolution. Extend that path rather than treating it as a complete combat engine.
   - Add separate attacker and blocker decisions and separate human dialogs. The attacker dialog selects eligible attackers and their defending players; the blocker dialog assigns eligible blockers to attackers. Deliver equivalent structured choices to AI players and record each decision and its required admin approval in the queue.
   - Show each creature's power and toughness and the total power and total toughness of the relevant selected creatures. Preserve individual assignments, including which player is defending, so multiplayer combat is not reduced to one undifferentiated total.
   - In the blocker dialog, show a list of the proposed combat damage to each creature and player, life-point damage, and a total of life gained from creatures with lifelink or other applicable life-gain text. **Ignore trample for this feature:** do not assign excess blocked damage to a defending player because of trample.
   - Validate creature eligibility and assignments against the current battlefield; recheck them before executing approved decisions. Handle tapped creatures, summoning sickness and supported keywords consistently with existing rules. Compute lifelink from damage actually dealt and attribute life gain to the appropriate controller.
   - Where the current model cannot correctly determine an interaction, including unsupported damage assignments or life-gain text, show that manual admin resolution is required rather than applying a misleading automatic result. Do not count unrelated or conditional life-gain text without verifying that it applies. Preserve the existing manual path until the supported calculation is verified.
   - On confirmed, authorized resolution, update creature state, life totals, the frontend and queue exactly once. Test unblocked and blocked attackers, multiple blockers, multiplayer defenders, lifelink, zero damage, no trample overflow, stale assignments and unsupported cases.

6. **Choose cards to return or exile.**
   - Let the admin configure the source zone or zones, destination, amount and optional eligibility restrictions for a return or exile effect. Cover cards in the graveyard, battlefield and hand.
   - Show eligible cards in a searchable human dialog and provide an equivalent AI decision. Allow selecting multiple distinct cards when permitted; do not expose another player's hidden hand.
   - Validate ownership, control, zone, eligibility and count before applying the approved move. Remove each selected card from its original zone, put it in the configured destination, handle tokens consistently and refresh the corresponding card areas and admin queue.
   - Test each source zone, return versus exile, multiple cards, inaccessible or changed cards, duplicate IDs and save/load with a pending selection.

7. **Request and administer life changes.**
   - **Existing starting point:** the game page has a direct **Set Life** interaction; it is not the requested source-linked approval and decision workflow.
   - Add a human interaction-menu request to gain or lose a specified amount of life due to a card effect. The human selects the source from a searchable stack containing their hand and battlefield, submits the request and waits for admin approval. Show the pending and final result in the queue.
   - Add a game-administration message template for an AI player that specifies the affected player, gain or loss amount, and source card. Include an autocomplete search over cards belonging to any player, since an opponent's card may be the source. Respect hidden-information permissions when delivering the message.
   - For a life decrease, let the admin optionally offer a structured decision: **pay the life** or, when this is an optional sustained cost, **do not pay and sacrifice the source card** if the affected player owns it and is permitted to sacrifice it. Do not offer the sacrifice as a substitute for an ordinary mandatory life-loss effect.
   - Provide the equivalent decision as a human dialog and an AI message. Validate the selected option, amount, source, ownership/control and current state. After the applicable approval, apply either the life payment or the sacrifice, not both; update life totals or the appropriate card zones and record the result.
   - Extend the existing multiple-choice option model to support gaining life, including a choice such as draw two, gain five life or create three 4/4 Angels. Verify that only the chosen option executes.
   - Test gains, losses and life payments separately; an opponent's source; an unavailable or no-longer-controlled source; invalid sacrifice options; admin denial; duplicate responses; and human/AI choice parity.

8. **Create creature and Treasure tokens.**
   - **Existing starting point:** AI token proposals, admin-approved token creation, `TOKENS`/`TREASURE` choice options and battlefield token persistence already have partial support in [`AiActionCallService.java`](../../backend/src/main/java/com/mtg/commander/service/AiActionCallService.java), [`ChoiceDecisions.java`](../../backend/src/main/java/com/mtg/commander/service/ChoiceDecisions.java) and [`BattlefieldFeatureService.java`](../../backend/src/main/java/com/mtg/commander/service/BattlefieldFeatureService.java). Reuse and extend these paths.
   - Support an amount, name, power, toughness, types, colours and relevant text or keywords for custom tokens; also support Treasure tokens with the ability to tap and sacrifice for one mana of any colour. Ensure the Treasure ability is actually usable through the supported mana/action system, not merely displayed as text.
   - **Player request:** let a human request tokens from the interaction menu and let an AI submit the equivalent action. Show the request in the admin queue; create the tokens on the correct battlefield only after approval. Rejection must create none.
   - **Admin offer:** let the admin send an already-authorized token-creation decision to a human or AI. Show the human a persistent notification and confirmation dialog requiring no additional input. A confirmation creates the specified tokens without a redundant second admin approval.
   - **Multiple choice:** let either player choose an offered token option, such as three 4/4 Angels, alongside other options such as drawing two cards or gaining five life. Validate the selected option and its exact token details, then create only the selected tokens under the applicable approval policy.
   - Refresh the battlefield card area after creation. Persist each token's identity, quantity, characteristics and battlefield location with the game, including save/overwrite/snapshot and load. Preserve pending token decisions when saving before confirmation.
   - Test all three paths for humans and AI, admin denial, altered token details, Treasure mana use, duplicate confirmation and token save/load round trips.

9. **Run cross-feature integration and regression tests.**
   - Cover queue creation, pending/delivered/completed/denied/failed states, admin send/resend and approval, human notifications, AI responses and privacy for every new decision type.
   - Verify partial decisions survive refresh and save/load, old dialogs disappear when switching games, copied references point to the copied game, and retries or stale responses never apply an action twice.
   - Run existing scry, surveil, search, mulligan, choice, token, AI messaging and access-lease tests alongside focused tests for the new work. Compare equivalent human and AI results while retaining their intended delivery and approval differences.

## Details about blocker selection dialog

Use the [defenders mockup](dialog_mockup_defenders.png) as a layout reference for the blocker-declaration part of additional task 5. The purple text and lines are explanatory notes only; do not include them in the dialog.

### Implementation tasks

1. **Build the dialog layout.**
   - Open a foreground dialog titled **Choose your blockers** for the defending player. Arrange three modified versions of the existing card-area component vertically: **Attackers**, **Defenders against [selected attacker]**, and **Battlefield**.
   - Each area has a dark header with its label and current card count, a search-by-name field and a card display. Cards are shown side by side as in the mockup, not as the overlapping scry pile. Reuse existing card-area behavior where practical without disrupting its normal use elsewhere.
   - Provide sufficient space beside or near each card area for its combat summary. Replace the mockup's plain black numbers with clearly styled, readable CSS summary panels. Make the dialog usable at smaller viewport sizes without hiding cards, controls or summaries.

2. **Display and select attackers.**
   - Show only attackers previously declared against this defending player, including their card art, names and current power/toughness. Show the number in the **Attackers** header.
   - Allow clicking an attacker to select it and use a visible selection highlight, like the red border in the mockup. The middle area then displays only blockers assigned to that attacker.
   - Add a small shield badge to every blocked attacker's card showing its number of assigned blockers, including when another attacker is selected. Do not show the badge for unblocked attackers. Keep the red selection border independent of the badge; update badge counts as assignments change and provide an accessible label and tooltip identifying the blockers.
   - Show the total attack power of the displayed attackers and estimated life gain from applicable attacking creatures. Identify which player gains life; don't treat life gained by an attacker as life gained by the defender.

3. **Assign blockers.**
   - Change the middle heading and count with the selection, for example **Defenders against Thancred Waters (2)**. Display the cards assigned to that attacker.
   - The bottom **Battlefield** area shows the defending player's as-yet-unassigned battlefield cards, as in the mockup. Indicate which creatures are eligible to block; noncreatures or currently ineligible creatures must not be accepted as blockers.
   - Drag an eligible card from Battlefield into the middle area to assign it to the selected attacker. Allow removing or changing an assignment, and provide an accessible non-drag alternative. A creature cannot be assigned to multiple attackers unless explicitly supported by the rules.
   - Switching attackers changes the middle area's contents but retains all existing assignments. Update counts, available cards and estimates after each change. Search filters only the displayed cards; it must not discard assignments.

4. **Show combat estimates.**
   - Beside the selected attacker's blockers, show **Power blocked**, **Total toughness** of those blockers and estimated **Damage to attacker**. Show estimated **Damage to life** for the defending player near the Battlefield area, together with a list of the relevant individual damage assignments.
   - Recalculate summaries as blockers are assigned, removed or changed. Compute life gain from damage actually expected to be dealt and any supported applicable abilities; distinguish each player's gain.
   - Ignore trample for this feature. Where damage order, first strike, prevention, conditional abilities or other interactions cannot be calculated reliably, identify the estimate as incomplete and require manual admin resolution rather than silently presenting a certain result.
   - Place this disclaimer visibly in the dialog: *Damage numbers are estimates, computed values may differ from final numbers due to instant speed spells and buffs*.

5. **Connect confirmation and persistence.**
   - Include **Confirm** and **Show field**. Show field temporarily hides the dialog; its notification reopens it with every blocker assignment intact. Persist partial assignments so refresh, session switching and save/load follow the pending-decision requirements above.
   - Confirm sends the complete attacker-to-blocker mapping for server-side validation and the appropriate admin decision/approval flow. Do not apply estimated damage just because the dialog renders or a card is dragged.
   - Preserve session and player isolation, detect changed or illegal assignments, and record the eventual decision and result in the admin queue. AI players use equivalent structured backend decisions, not this visual dialog.

### Example fixture from the mockup

The card titles and printed power/toughness values are legible enough to use as a reproducible UI and combat-test fixture. Use distinct card-instance IDs, even when cards have the same name.

| Area | Card | Power/toughness |
| --- | --- | --- |
| Attackers | Loran of the Third Path | 2/1 |
| Attackers | Aerith Gainsborough | 2/2 |
| Attackers, selected | Thancred Waters | 3/5 |
| Defenders against Thancred Waters | Alisaie Leveilleur | 3/2 |
| Defenders against Thancred Waters | Uldaros Theorix | 5/5 |
| Defender against Aerith Gainsborough | Sygg, River Cutthroat | 1/3 |
| Unassigned battlefield | Birds of Paradise | 0/1 |
| Unassigned battlefield | Carnage Tyrant | 7/6 |

For the displayed arrangement, assert three attackers, two blockers against Thancred, one against Aerith and two unassigned battlefield cards. Loran is unblocked. Show shield badges **2** on Thancred and **1** on Aerith, regardless of which attacker is selected; Loran has no shield badge.

The attackers have **7 total power**. With Thancred selected, its **3 power** is blocked; its two blockers have **7 total toughness** and **8 combined power**. With Aerith selected, its **2 power** is blocked; Sygg has **3 toughness** and **1 power**. Assuming no other effects and that damage is dealt as shown, unblocked Loran deals **2 damage to the defender**, while Aerith deals **2 damage to Sygg** and gains **2 life for Aerith's controller** through lifelink.

Use explicit test state and supported ability assumptions for calculation tests; don't treat the mockup's labels alone as a rules oracle. Handle first strike and other unsupported abilities according to the incomplete-estimate rule above instead of assuming printed card text is fully implemented.

### Focused tests

- **Frontend:** render all three areas and their counts; select Thancred and verify its two blockers, then select Aerith and verify Sygg; check that both shield counts remain visible across selection changes and update after assignment changes. Search, drag, undo and use the non-drag controls; verify the disclaimer, summaries, Show field and reopen behavior.
- **Unit/service:** use the fixture with explicit combat assumptions to verify totals, individual assignments, defending-player damage, life-gain attribution, no trample overflow and incomplete estimates for unsupported interactions.
- **Integration:** submit and restore a pending human blocker decision, validate its mapping on the server, exercise admin review and queue updates, and compare the equivalent AI response. Include stale attackers/blockers, duplicate assignment, unauthorized seats, save/load and repeated confirmation.
