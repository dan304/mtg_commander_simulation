# Administration, player, and API exchange: historical implementation baseline

The baseline below predates the shared game-message and action work. Human scry
arrangements now live in `actions` as `GameAction` records, while their delivery
still uses the legacy queue. AI scry and decision routing remain on their legacy
paths. See [the implementation backlog](../TODO_Tasks.md) for current progress.

## Communication paths and queues

The application has separate persisted records for administrator/AI messages, orchestrated decisions, and access requests. `ai_admin_queue_items` stores AI-submitted moves and decisions, administrator-to-AI message jobs and responses, access-request queue entries, and some direct messages and status messages for human players. Administrator replies to an AI queue item are stored separately in `ai_admin_queue_replies`; saving a reply acknowledges the item, but does not itself deliver the reply to an AI. Queue items belong to a game session, and the administration queue API lists items for the active game.

Administrator prompts to AI seats are processed asynchronously by the configured model worker. The queue item records pending, completed, or failed delivery state and any failure reason. Pending work is held in memory while processing; after a restart, interrupted work is made recoverable for explicit retry rather than automatically resubmitted. This is a different path from a player decision routed through the orchestrator.

The orchestrator uses `decision_queue` for outstanding decisions and `decision_history` for resolved outcomes. A decision records its game, player seat, type, reason, status, optional action payload, and optional link to a message-queue item. Routing checks whether the seat is human or AI: a human decision is exposed through player decision APIs, while an AI decision is sent to the configured model with assembled game context. The queue item is linked to the decision while it is waiting for a response. The administrator can review and resolve decisions, and resolved decisions are copied into history. Not every proposal is executable: action proposals have their own approval/execution route, and the general decision resolver does not execute arbitrary stored action payloads.

AI access requests use a further set of records: `access_requests`, `access_leases`, and `access_audit_events`. An AI seat creates a request for a defined scope and target seat; the request is linked to an administration-queue item for human review. Approval records a bounded, expiring lease for the same requester, target, and scope. Limits can include amount, zones, filters, use count, and search eligibility. The AI then consumes a read lease or resolves an action lease through the AI lease API; the server checks the requester, active game, lease status, and applicable limits. Requests and leases can be cancelled, denied, revoked, expired, and reviewed in history. The audit records workflow metadata rather than returned hidden card contents.

## Human-player actions and scry

Human actions currently use `HumanInteractionService` for actions including draw, life/poison/commander-damage changes, scry, surveil, shuffle, and hand edits. The service validates the active game/version, human seat, and submitted card snapshots. A submitted action may be recorded as an orchestrator decision with a serialized request in its action payload. Depending on the actor and administrator's session-level approval setting, the request is either left pending or executed directly. The generic decision resolver does not execute arbitrary stored action payloads, so this is not yet a complete general approve-and-execute workflow for pending human interactions. The generic interaction request can apply a supplied surveil partition, but it does not itself provide the persistent, editable human surveil dialog that exists for scry.

Human scry has a dedicated `PendingScry` entity and `pending_scries` table, repository, and service. Starting a scry stores the game session and seat, amount, inspected card-instance IDs, current layout, linked administration-queue message ID, completion state, timestamp, and optimistic version. The player can retrieve pending scry work, update its layout, and confirm it through the player scry API. The service validates that each inspected card appears exactly once, checks that the library preview has not changed, then reorders the library and marks both the scry and linked queue message complete. The administration queue message therefore reports the scry lifecycle, while the `PendingScry` row holds the actual unfinished arrangement.

An unfinished scry blocks conflicting library changes. Game-state saves, AI lease actions, and mulligan operations check for a pending scry before changing the affected library. This protection is currently scry-specific: several services depend directly on `PendingScryRepository`, and the interaction service uses the same repository to prevent conflicting library actions.

## Identity, approval, and persistence boundaries

The main trust boundaries are different for each caller: administrator APIs use a human session and CSRF protection; AI private APIs identify the seat from `X-Api-Key`; human-player APIs use the authenticated player seat or administrator seat-control configuration. Public AI game reads are separate and do not provide hidden information. Server-side validation remains authoritative; a UI-selected seat, card, or destination is not by itself permission to perform an operation.

Game snapshots copy game/session configuration, player state, card instances, and their zones. The snapshot-copy service does not copy pending scry rows, orchestrator decisions, admin queue items/replies, access requests, leases, or audit events into the snapshot. Pending workflow records remain associated with the game session in which they were created; their state is not currently part of the game snapshot format.

## Current structural consequence

Some behavior is already shared at the level of validation, orchestration, queue records, and access leases, but the persisted state is spread across multiple record types and services. A pending decision, a human scry arrangement, an AI access request, a lease, a queue message, and a queue reply each have different fields and lifecycle rules. Scry is a concrete example of a player action whose in-progress choices are persisted in a flow-specific table and linked to a queue message by ID.

This is the current baseline only. It does not prescribe whether future communication, decision, authorization, and action-flow state should be unified, nor how the existing records should relate to any future shared model.


# Design Ideas for messages, decisions, actions, and the queue

## Defintions

- "Message": This should be the basic class that other message queue / interaction classes extend. We call any communication object delivered between player and admin, in either direction, a message. A message has String "text" , a sender (value via enum, can be PLAYER_1, PLAYER_2, PLAYER_3, PLAYER_4 or ADMIN) , a recipient (same ENUM) , a timestamp when it was sent, int recipientPlayerId  , messageStatus which is an enum with "PENDING, SENT, ANSWERED", sessionId (id of the game session, in case it is saved as a savegame it needs to be loaded for the correct game later on again) - Basic messages containing text without any actions can be sent by admins and players anytime they wish (for AI players with a cooldown of 15 seconds, max 6 messages per player per two minutes - we do not want to encourage spamming messages). Also, each message needs to have a parentId field which refers to the id of the previous message, if it is a direct response to one. This will be used in the frontend for the queue to distinguish between gameplay steps  and responses tied to certain messages. Not every message to the same player / admin will have a filled parentId field, this depends on the the "message thread" so to speak. E.g. if a back and forth about how many tokens can be correctly created between player and admin goes over 4 messages , is finished, and then admin writes a new message about declaring attackers to the same player, but not by using the response button in the frontend in the message queue , thenm parent_id stays null, and visually a new message bubble begins, visually seperated form the previous repsonse.


- "Decision": Both players and admins can send messages of type Decision to each other;  

    Admin -> Player: 
    The admin uses such decision messages to inform about card effects that have taken place, usuallly a decision is tied to a "sourceCard" a GameCard that is the reason for the effect, and sometimes it has a "targetCard" and requires a response. For example an admin writes to a player, that the player has the choice between the action "draw 2 cards", or "create 1 treasure token " . In that case, the "type" of that decision would be "CHOICE", to let the orchestrator (or UI for human players) know how to handle this . It is expected for the player to respond to such a "CHOICE" message with an AccessRequest.
    If a decision is about a specific action , like SCRY , and is offered by the admin to the player, type SINGULAR is set. In that case, a lease is already given for the corresponding endpoint / orchestrator function for the target player of the decision message. Which means no access request is needed by the player, and the response to such should be to execute the associated action and then respond with a decision message that sets the associated values for the scry (in the example case of scry, that would be json arrays for top of deck / bootom of deck). 

    Player -> Admin:
    The player can respond to regular Messages and decisions from the admin with a decision, the player should always name a card or multiple cards in case they make a play. 
    A player also uses this object to respond to a decision message by the ADMIN of type "SINGULAR" , in case the admin has given the Player information about the game (e.g. "Attackers have been declared against you. Choose blockers.") which requires a response from the player after viewing the delivered additional information.
    Decisions from players also  have an approve or deny button for the admin in the message queue GUI.

    

- "AccessRequest" : A message in which a player, either human or AI, requests the Admin to grant access to an action that returns them information they usually would not have, due to a card effect . An AI may request Access to multiple different actios in the same Access Request Message at once. Those are listed in the forntend orderly in the same message, each with a pair of approve / dismiss buttons

- "AccessRequestResponse": A message from the admin, either grants access or denies it, sometimes with a String reasoning; ENUM access "GRANTED" or "DENIED"

- "Action" : what we call things like scry, surveil, explore, draw,  create token, sacrifice creature, search in deck, discard, gain life, pay life, etc... . Any access request has a field , or rather  a set of actions that can be requested to be executed (multiple action requests can be made in a single message, the admin can confirm or deny the individual points and then send one response with those granted / denied answers).  ActionType needs to be an Enum,  but for each action we do need a method in the ActionService.java and aT table and entity  for actions. Each of these actions also requires its own frontend dialog for the human interface. Multiple actions can be linked via foreign key to the same message / decision. In the action table, the different kinds of Game Actions like scry, surveil, draw, search in Deck, sacrfice, create token etc are all being persisted. A "state" field tells us its state "PROPOSED", "LEASED", "RESPONDED", "COMPLETED" ,  "TRY_AGAIN" and "DISMISSED". We need to draw a line between the Admin dismissing an action because the handed-in result of the AI Player is invalid and thus the Admin encouraging him with "TRY_AGAIN" to do it again with a proper result, and a button for dismissing an Action in addition to denying it, if it is straight up invalidated and should not be executed after all. Maybe a grey X in the frontend for the message.
The Action table then also needs to contain columns that persist the player repsonse if it decides on an action - namely for scry a column "top_of_deck" , and oner "bottom_of_deck" , which lists an array of those cards. For SURVEIL "top_of_deck", and "graveyard" , for Search in deck a column "chosen_targets" , a column "search_prefilter" and a column "toArea" which determines either Hand, Battlefield or Graveyard as the Target where the searched for card gets placed.
For "create token" we of course need column for the types, power, toughness and optional text. Also actions needs an "amount" column for all of these (DRAW 1, SCRY 2, SURVEIL 3, Search in Dekc 2, Create 4 tokens etc). For "Sacrifice" we can use "Chosen_targets" , for "RETURN_FROM_GRAVEYARD" , "DISCARD" and "BOUNCE" actinos we can use the same column each time. Important is, that for each of these cases, multiple cards can be the "chosen_targets" , and it might help to refer to card instances for that specific game session instead of the regular card table. 
I do not want ACTIONS split up across multiple different tables, we will implement more helping columns for arguments if deemed necessary. Actions should always be linked to messages, any Action done in the game via Frontend UI by players should also result in messages to the admin too, of course.

Organizing actions like this will help tremendously streamlining gameplay and communications.

# Mulligan Example for those:
Another messaging example case: Mulligan. Game starts, admin sends each player a template message about the game (You are a player in a commander game, read your role informations under /AI-player-roleskill , look at the seven cards in your hand, which are [.... <names of all 7 cards, this part of the message collapsed in the frontend for admins unless clicked on > ...] Do you wish to take a mulligan for 7 cards again?") 
This is a decision message, the endpoint for mulligan is leased, in case the player wants to take it. They may respond with a confirmation or a no, in case they are ready. 
Now, then the admin will procede to offer any player who did take the first mulligan with another tewmplate message ("Are you happy with your cards? If you are not, request another mulligan for {cardCount} cards via an access request")

Players will either respond with a no message, or with an access request for the second mulligan for 6 cards to keep.
And now an AccessRequestResponse from the admin can aprove of that mulligan request, which prompts the player to look at the new cards they receive , and respond with either a simple message that they are fine with the new hand, or create another mulligan request, this time for 5 cards to keep. This then keep going with AccessRequest and AccessRequestResponse.


