# 4 Player Commander Simulator

A Java Spring Boot application with Angular frontend for simulating Magic: The Gathering Commander games.

## Project Structure

- `backend/` - JPA domain, repositories, services, DTOs, and Liquibase migrations
- `frontend/` - Angular frontend application
- `webapp/` - Executable Spring Boot application, controllers, security, and runtime configuration

## Updating the Version

Set `VERSION` in `scripts/set-version.sh` and run `bash scripts/set-version.sh`, or pass a
version directly: `bash scripts/set-version.sh 0.8.4`. The script requires Node.js and updates
the Maven project and module versions, frontend package and lockfile, and frontend fallback version.
It sets the specified version; it does not increment it automatically.

## Features

- Track 4 players' life points, hands, graveyards, and battlefields
- Manage lands and mana resources
- Display battlefield cards in a scrollable list with search functionality
- Persist the card catalog, dynamic card types, and game state in PostgreSQL
- Load the protected Default starting template and save games in existing slots or named snapshots
- Load decks from .txt files
- Import JSONL card data in batches, skipping cards already stored by Scryfall ID
- Assign prepared decks to the four players, view, edit and delete decks (see [Deck Assignment](#deck-assignment-and-game-features-version-070))
- Save games into new save slots, overwrite them, and autosave a "Latest" state on End Turn
- Shuffle a player's deck from the interaction menu
- Start a fresh game from the Home page with the currently assigned decks
- Expanded single-player view with arrow-key navigation between players
- Card area with horizontal scrolling and a highlighted selected card
- Active Game Administration offers editable, database-backed turn and response message templates

## Database backups

Log in as an administrator and select **Backup full DB** at the bottom of Database Overview.
The server runs `pg_dump` against the configured PostgreSQL database and writes a uniquely named
custom-format `.dump` archive to the project's `db-backups` directory. Only a successful dump
appears as a completed backup; warnings also cause the backup to fail. The directory is ignored by Git; restrict filesystem access because
the archive contains database data, including sensitive values. Copy backups to separate storage.

The configured database user must be able to read all database objects and rows. `pg_dump` must be
at least as new as the PostgreSQL server. The default configuration runs it inside the
`commander-db` Docker container and connects to the configured endpoint through
`host.docker.internal`. To run a locally installed client instead, set
`app.database-backup.docker-container` to an empty value and, if necessary, set
`app.database-backup.pg-dump` to its executable path. Set `app.database-backup.docker-host` if
the container needs a different hostname to reach a localhost database, and
`app.database-backup.directory` to an absolute path when running outside the project tree.
The JDBC URL must contain one host and no connection parameters.

This is a backup of one database, not cluster-wide roles or tablespaces, and it does not include
external files such as card artwork. Test restoration into a separate database with `pg_restore`;
restoring with `--clean` removes existing objects, so do not restore into a live database without
reviewing the consequences. PostgreSQL roles referenced by the dump must already exist when needed.

## Deck card art synchronization

Use **Database Overview → Import Controls** to import a JSONL file of card image URLs, then sync
normal card images for prepared decks. Without a selected file, the import uses
`card-arts.import.file-path`. Alternatively, POST a multipart `file` or server-side `path` to
`/api/import/card-art-uris`, then POST to `/api/import/card-art-sync`. Both operations report counts;
the sync can take considerable time. Uploaded files are limited to 2 GB by default.
The deck import and card-art import/sync buttons are enabled only while logged in as an admin.
This is a UI restriction; it does not add authentication to the import API endpoints.
In a deck's detail dialog, **Sync Scryfall Normal Card Art** syncs only that saved deck
(`/api/admin/card-art-sync/{deckId}`, protected by the admin session and CSRF); unsaved deck edits
are not included. Hover or focus the image icon for two seconds to preview a locally available
image. The preview fits smaller windows.
In game card areas, hover a card with available art for three seconds to preview it. Art is
cached in the browser until the page is reloaded or closed (up to 50 images, oldest first);
cached images show after one second. Face-down cards do not show previews.
The light/dark theme and the Game menu's Show Card Art/Show Card UI choice are saved in a
browser cookie and restored on reload. The cookie expires after 400 days of inactivity, subject
to browser cookie policies; individual card flips remain temporary.
The cookie also tracks the last server-confirmed admin-controlled seats. The database remains
authoritative: after admin login, its current seat settings replace any stale cookie values.

Local JPEGs are available at `/api/card-art/{filename}`; API card responses expose the relative
filename as `imagePath`. Use the circular flip button at the bottom of a card to switch between
its controls and downloaded image; tapped cards tilt on the image side and overlap adjacent
upright cards slightly. Cards without available art display a bundled placeholder. Configure
`card-arts.directory` (default: `art-images`, relative to the application working directory) and
`card-arts.user-agent` (default: `CommanderSimulator/0.8.5`) as Spring properties. Database paths are
filenames relative to that directory. Already recorded paths are preserved, and valid files left by
an interrupted sync are reused.
If a recorded image file is missing, sync attempts to restore it at its existing safe filename.

The sync sends sequential HTTPS requests only to `cards.scryfall.io`, at least two seconds apart,
with a descriptive User-Agent and an image Accept header. A 429 skips that image and delays the
next request by at least 60 seconds or the longer `Retry-After` value. Other failed images are
skipped and logged. The pacing applies to this application instance; other processes sharing the
same IP are not coordinated.

## Active Game Administration

Open **Administration → Active Game Administration** to see the saved active game's turn, phase,
player and version. Unsaved changes on the game page are not reflected. Select a template and an
AI-controlled seat, then edit the draft and replace its `{placeholders}` manually. Selecting another
template replaces the draft; edits do not change the stored template. Seat configuration is managed
in Deck Assignment, and loading seats and templates requires the normal admin login.

Liquibase creates and populates `admin_message_templates`; the human-only
`GET /api/admin/message-templates` returns the templates and `GET /api/admin/active-game` returns
the saved game summary. Send posts
`{"targetSeat": 2, "message": "..."}` to `/api/admin/ai/messages` using the admin session and CSRF
token. **That endpoint and the AI orchestrator do not exist yet:** those outgoing messages are not
delivered or saved automatically. The page reports an error if the request fails.

### Moves and decisions queue

The left-hand queue shows moves and decisions for the currently active saved game. It refreshes every
10 seconds and can also be refreshed manually. The warning icon marks an outstanding item; clicking it
acknowledges the item. Saving an admin reply with one or more intended AI seats also acknowledges it.
Replies are stored in the thread but **are not delivered**; the future orchestrator must implement delivery.
Messages and replies stay attached to their saved game; creating a snapshot does not copy the queue.

An AI-controlled seat can submit a move or decision using its own `X-Api-Key` to
`POST /api/ai/v1/me/queue`. The `slotKey` must match the currently active game. Examples:

```json
{"slotKey":"save1","kind":"MOVE","move":{"cards":[{"cardName":"Example card","targets":["Player 3"]}],"comment":"My plan"}}
```
```json
{"slotKey":"save1","kind":"DECISION","decision":{"choice":"TreasureToken","reasoning":"Need more mana"}}
```

The `cards` and `targets` arrays may be empty; the comment, choice and reasoning must be nonempty.
The sender seat comes from the API key, not the body. `GET /api/admin/ai/queue` lists the active
game's queue, while human-only `POST /api/admin/ai/queue/{id}/acknowledge` and
`POST /api/admin/ai/queue/{id}/replies` acknowledge or save a reply. Reply bodies have the form
`{"recipientSeats":[2,3],"message":"..."}`. Admin routes require the session and CSRF protection
described below. These submissions and replies do not alter game state or grant action leases.
Linking an admin decision request to mutually exclusive one-use draw/token leases is deferred.

## Deck Assignment and Game Features (version 0.7.0)

The deck assignment page lets you give each of the four players one of the prepared decks stored in
the database, however many there are.

**Assignments**
- Each seat has a dropdown with all prepared decks plus "— not assigned —". A seat may be empty
  (`null` deck); the application, template preparation and saving all work with one or more empty
  seats. An empty seat has no cards in the game.
- Saving the assignments rebuilds the default template from the selected decks. Seat numbers must be
  distinct and every chosen deck must exist (otherwise HTTP 400/409).
- Each seat has a **View details** button that opens the deck dialog in *read-only* mode.

**Edit prepared deck**
- A separate section below the assignments has a dropdown (`#id · name`) listing every prepared deck
  and an **Edit Deck** button that opens the dialog in edit mode.

**Deck dialog**
- Name and description (text area) are editable and saved with *Save deck details*.
- The card table has no type column; the commander is highlighted with an underlined bold name and a
  border (gold in dark mode, blue in light mode). The dialog follows the dark/light theme.
- Each non-commander card has a red trash icon (Font Awesome). Removals are applied only when the
  deck is saved. The commander cannot be removed.
- Basic lands (cards with both the `Basic` and `Land` types) have a pencil icon to change their
  amount (minimum 1). All other cards keep their amount.
- **Delete Deck** is enabled only after ticking the "Confirm" checkbox.
- Before deleting, the dialog warns when the deck is still used: it lists the players it is assigned
  to in the template and the saves that reference it.
- In read-only mode, editing, saving and deleting are hidden.

**Deleting an assigned deck**
- Deletion is allowed. The reference in `player_game_states.prepared_deck_id` is set to `NULL` for all
  players that used the deck. Leftover card instances of such an empty seat are removed the next time
  the default template is prepared.

**Deck selects**
- Every deck dropdown (assignments and the edit section) shows the commander name as a tooltip, both
  on the options and on the closed select. `GET /api/prepared-decks` returns a `commanderName`
  (multiple commanders joined with " / ").
- In the deck dialog the commander rows are always listed first.

**Deck import (`/api/import/deck`)**
- Supports the MTG Arena style "proper" list: main list, optional `SIDEBOARD:` block (skipped, not part of the deck), then a
  blank line and the commander. The older `Commander`/`Deck`/`Name` format still works.
- Decks without a name are called `Deck-1`, `Deck-2`, … (highest existing number plus 1).
- Import fails with "Card not found in catalog" when a card is missing in the database.

**Home page**
- **Start fresh Game** opens `/cmdgame` with the default template: the decks currently assigned to
  the four players, shuffled, seven cards drawn each, 40 life points. The default template is never
  bound to fixed decks; it is rebuilt whenever the assignment changes **or** the content of an
  assigned deck (cards or amounts) no longer matches the template, so library counts always equal
  the deck size (e.g. 92 or 100 cards). Seats without a deck are skipped when shuffling.

**Game page**
- In the card detail viewer, the arrow next to the selected card's name expands or collapses
  its full-size art. The image can be scrolled horizontally when wider than the detail panel.
- The **Game** navigation menu opens the current game, starts a fresh unsaved game from the
  default template, or switches all game card boxes between art and card UI. Individual cards
  can still be flipped separately; the bulk setting also applies to collapsed and filtered areas.
- The save dropdown has a "New Save" option that asks for a title and creates a new save slot.
- Loading a save asks for confirmation ("Are you sure you want to load Save …?").
- Ending a turn stores the state in the session titled "Latest".
- *Shuffle Deck* in the interaction menu shuffles the player's library with the same algorithm as the
  fresh-game initialisation, without drawing seven cards.
- Each player header shows only the name, life points and the deck size ("Deck: n"); the hand, lands
  and poison counters were removed from the page. The life point counter sits next to the name.
- **Expanded view:** the magnifier-plus button left of the pencil enlarges one player area to the whole
  player grid; it turns into a magnifier-minus button that restores the 4-player grid. The card detail
  viewer keeps its width in both modes. In expanded view the **left/right arrow keys** switch to the
  previous/next player (4 → 1 and 1 → 4 wrap around); the keys are ignored while typing in an input,
  textarea or select.
- **Card area:** expanding it does not widen the player grid (columns use `minmax(0, 1fr)`). If more
  cards exist than fit, a horizontal scrollbar appears, styled separately for light and dark mode.
  The card selected for the detail viewer has a light-blue border (slightly orange in dark mode).

**Seats: human flag and api keys**
- Every player row on the assignment page has a **Human** checkbox. A click saves immediately
  (`PUT /api/seats/{seat}/human`), independent of the deck assignment save.
- Every seat has a generated api key (32 random bytes, URL-safe). **ApiKey neu generieren** creates a new
  key (after a confirmation), the copy icon button shows the current key in a dialog and copies it to the
  clipboard.
- Human flag and keys live in the table `player_seats` (seat 1–4) and are **not** bound to a game
  session, so they stay the same when another save is loaded or the backend restarts; an AI keeps its
  seat number across game states.
- Endpoints: `GET /api/admin/seats`, `PUT /api/admin/seats/{seat}/human`, `GET|POST /api/admin/seats/{seat}/api-key`
  (read / regenerate). `PlayerSeatService.findSeatByApiKey` resolves a key to its seat for the AI endpoints.
- Protection: everything under `/api/admin/**` requires a human session and a CSRF token. The human logs in with
  `POST /api/admin/login` (`{"password": "..."}`, password from `app.admin.password`; if empty a random one is
  logged at startup). The session cookie is the identity; an `X-Api-Key` never grants it. State-changing admin
  requests must echo the `XSRF-TOKEN` cookie in an `X-XSRF-TOKEN` header, which the frontend seat service does
  (it prompts for the password on HTTP 401).
  Unauthenticated requests get HTTP 401. Keys are stored in clear text for now (see T04 in
  `Todos_endpoints_for_AI.txt`).

**Deck endpoints**
- GET `/api/prepared-decks` - List decks (id, name, description)
- GET `/api/prepared-decks/{id}` - Deck details with cards
- GET `/api/prepared-decks/{id}/usage` - Players assigned in the template and saves referencing the deck
- PUT `/api/prepared-decks/{id}` - Update name, description and optionally the remaining cards/amounts
- DELETE `/api/prepared-decks/{id}` - Delete a deck and detach it from players
- GET/PUT `/api/game/deck-assignments` - Read or save the four seat assignments (`preparedDeckId` may be `null`)

After pulling these changes run `npm install` in `frontend/src/main/frontend` (Font Awesome).

## Running the Application

Install JDK 25 and set `JAVA_HOME` to its installation directory before running Maven or the
application. Confirm both `java -version` and `mvn -version` report Java 25.

### Docker

Build the combined Angular and Java image from the repository root:

```powershell
docker build -t commander-simulator:local .
```

The frontend build uses `npm ci --legacy-peer-deps` because the existing lockfile contains
conflicting Angular ESLint peer dependencies.

The existing PostgreSQL container must be running and its port must be published to the host.
The image defaults to `jdbc:postgresql://host.docker.internal:25600/commander_db`, matching the
local `commander-db` port mapping. Set `SPRING_DATASOURCE_URL` if the host port or database name
differs. Docker Desktop supplies `host.docker.internal`; on Linux add
`--add-host host.docker.internal:host-gateway` to the run command.

Set `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `APP_ADMIN_PASSWORD` in your
shell before starting the container; use the existing PostgreSQL credentials and a separate admin
password. Docker environment variables are visible to users who can inspect the container. Do not
put passwords in the Dockerfile or commit them. In PowerShell:

```powershell
New-Item -ItemType Directory -Force art-images, db-backups | Out-Null
docker run -d --name commander-simulator `
  -p 127.0.0.1:8082:8082 `
  -e SPRING_DATASOURCE_USERNAME -e SPRING_DATASOURCE_PASSWORD -e APP_ADMIN_PASSWORD `
  --mount "type=bind,source=$((Get-Location).Path)\art-images,target=/app/art-images" `
  --mount "type=bind,source=$((Get-Location).Path)\db-backups,target=/app/db-backups" `
  commander-simulator:local
```

If needed, add `-e SPRING_DATASOURCE_URL` after setting it in the shell. Open
`http://localhost:8082`. To avoid a port conflict, publish another host port, for example
`-p 127.0.0.1:8083:8082`, and open that port instead. The bind mounts retain card art and
database backups outside the container. Docker-hosted Ollama defaults to
`http://host.docker.internal:11434`; override `APP_OLLAMA_URL` if needed. Server-side import
paths refer to the container filesystem, so mount any import files you want to use.

Starting the application applies pending Liquibase migrations and initializes save slots in the
configured database. Back up the database before the first start. The image includes `pg_dump`
for the database backup feature; its client version must be at least the PostgreSQL server version.
Use `docker logs commander-simulator` to inspect startup and `docker stop commander-simulator`
to stop it.

To rebuild and deploy using Git Bash or Bash, export the three credentials above and run:

```bash
bash scripts/update-and-deploy-docker-image.sh
```

The script stops `commander-simulator` if it is running, compiles both applications in Docker,
builds the image and waits for the replacement to connect to the database. It restores the previous
container if deployment fails, and retains it under a `commander-simulator-previous-*` name after
success. The replacement uses the bind mounts shown above; other settings and files in the old
container's writable layer are not copied. Set `HOST_PORT` to change the host port, and export
`SPRING_DATASOURCE_URL` or `APP_OLLAMA_URL` to override those defaults. Review and back up the
database before deploying: startup can apply migrations. The script refuses to stop a container
started with `--rm`, since stopping it would automatically delete it.

### Local Maven build

From the repository root, build the executable webapp and its backend dependency:

```text
mvn -pl webapp -am -DskipTests package
java -jar webapp/target/webapp-0.0.1-SNAPSHOT.jar
```

The backend runs on port 8082 and expects PostgreSQL at `localhost:25600`. The Windows
`scripts/run-backend.bat` builds and launches the webapp module. `scripts/run-complete.sh` starts
the PostgreSQL container, builds the Maven reactor, and launches the backend.

For IntelliJ, reload the repository-root `pom.xml` as a Maven project, then run
`com.mtg.commander.CommanderSimulatorApplication` with the `webapp` module classpath. The `backend`
module contains persistence/domain code; it is not a Spring Boot application.

### Frontend (Angular)
1. Navigate to `frontend/src/main/frontend` directory
2. Run: `ng serve --port 4201`
3. The frontend will start on port 4201

## API Endpoints

### Cards
- GET `/api/cards` - Get all cards
- GET `/api/cards/{id}` - Get specific card

### Game State
- GET `/api/game/slots` - List sessions with their ID, slot key, title, default-template and active-game flags
- GET `/api/game/{slot}` - Load a complete four-player game state
- PUT `/api/game/{slot}` - Save the complete game state (optimistic version check)
- POST `/api/game/{sourceSlot}/snapshots/{targetSlot}` - Create a new named copy; existing slots are not overwritten
- GET `/api/game/{slot}/player-states` - List the player states and persistent player IDs for a slot
- GET `/api/game/player-states?playerId={id}` - List saved states for a persistent player ID
- GET `/api/game/player-states/{id}` - Load one player state
- PUT `/api/game/player-states/{id}` - Save one player state using the returned DTO and version

### AI Information API
These read-only routes expose only the active game. Loading a saved game or creating a fresh save makes it
active; loading the default template clears the active game. Requests return HTTP 404 when no saved game is
active. Public routes require no API key; they expose only public information and are intended for local use.

- GET `/api/ai/v1/game/state` - Active slot, turn, phase, current player and version
- GET `/api/ai/v1/game/players` - Public player totals and counts, including hand/library sizes
- GET `/api/ai/v1/game/battlefield` - Battlefield cards by player
- GET `/api/ai/v1/game/battlefield/token-stacks` - Face-up tokens grouped by player and matching
  characteristics, with a representative `card`, `quantity`, `temporary`, and `legendary`.
  The original battlefield endpoint still returns individual cards. Changes made in the UI are
  reflected in this API after saving the game.
- GET `/api/ai/v1/game/graveyards` - Graveyard cards by player
- GET `/api/ai/v1/game/command-zones` - Command-zone cards by player
- GET `/api/ai/v1/game/exile` - Exiled cards by player; face-down cards are represented by a generic
  placeholder without identity or card text
- GET `/api/ai/v1/game/lands` - Lands by player
- GET `/api/ai/v1/me/hand` - The API-key owner's hand
- GET `/api/ai/v1/me/playable-cards` - Compact, mana-based candidates from the API-key owner's hand
- GET `/api/ai/v1/me/foretold-cards` - The API-key owner's foretold exiled cards

Private `/me` routes require the owner's `X-Api-Key` header and do not accept a seat as identity.
Human-approved access requests and leases are administered on the Endpoints Overview page.

**AI mulligans:** With an active saved game, an AI posts to `/api/ai/v1/me/mulligan` to request approval.
The human reviews the seat and count, without card names, on Endpoints Overview. The AI checks
`GET /api/ai/v1/me/mulligan` and posts again after approval to draw seven cards. If it keeps a hand after
the second or later mulligan, it posts `{"cardIds":[...]}` to `/api/ai/v1/me/mulligan/bottom` with
exactly the reported number of cards. The first mulligan is free. Counts belong to the seat and saved game.
Both actions close when game turn 2 begins (after the first player's turn), and an unfinished bottom
selection blocks that transition. The first turn transition saves the active slot before autosaving Latest.
After an AI changes cards, reload the active game before saving; stale saves are rejected. The full AI
request and response formats are in [AI_player_role.skill](docs/summaries/AI_player_role.skill).

The player-state DTO contains its own `id`, the persistent `playerId` (`Long`), `slotKey`,
game `version`, optional `preparedDeckId`, and a `player` object in the existing frontend shape.
The nested `player.playerId` is the seat number (1–4), not the persistent player ID. Player-state
saves check the version of the entire game. Slot names contain 1–30 letters, digits, underscores
or hyphens and are case-insensitive.
The Default template is read-only. Create an editable game with
`POST /api/game/{templateSlotKey}/snapshots/{newSlotKey}`; reload the page to see the new slot.
The dropdown displays nonblank session titles, falling back to `Save-{id}`. Saving is enabled only
after the selected editable slot has been loaded, preventing accidental overwrites.

### Card Import
- POST `/api/import/cards?lines=0` - Import all available JSONL records
- POST `/api/import/cards?lines=1000` - Import up to 1,000 records
- GET `/api/import/statistics?deckImport=false` - Retrieve card-import statistics (`true` selects deck statistics)
- POST `/api/import/deck` - Import a UTF-8 deck list as multipart form field `file`

## Security

The current game and card APIs, and the public AI information routes, are permitted without authentication
for local use. The private AI routes validate `X-Api-Key` at the controller boundary. Everything under
`/api/admin/**` requires a human session and CSRF token (see the seat section). The prototype `/api/access/*`
access-code endpoints were removed; persisted request/lease/audit tables (`access_requests`,
`access_leases`, `access_audit_events`) and `AccessRecordService` replace them, with the HTTP request and
decision routes still to come (T13/T14). Do not expose this development configuration to an untrusted network.

## Data Model

### Card Entity
- Shared catalog data includes card name, Scryfall/Oracle IDs, mana cost, type line, power/toughness,
  card text, colors, and dynamically persisted card types.
- The `mana` convenience object and legacy game-state fields are transient; mutable game state belongs
  to `GameCardInstance` rows, not shared catalog cards.

### Game State
- `GameSession` owns turn, phase, current player, and a save-slot key.
- `Player` holds the reusable player identity; each session has four `PlayerGameState` seats with
  their own life, counters, commander and ordered card zones. A player can appear in multiple saves.
- A `PreparedDeck` is a reusable card list, referenced by a player state but not changed during play.
- `GameCardInstance` stores per-copy state such as owner, tapped/commander state, counters, and
  attachments; `GameCardCounter` stores individual counters.

### Mana-based hand evaluation

`GameStateService.getPlayableCardsOnHand` estimates each card independently, without tapping sources
or spending mana. It supports basic land types, straightforward tap-for-mana abilities, flexible
colors, multi-mana sources, generic, colorless, hybrid and phyrexian costs, and X as zero. Tapped
permanents and summoning-sick creatures without haste cannot produce mana. Commander-identity sources
use the commander's stored colors and mana symbols as an approximation of its identity.

Lands in hand are always included as candidates: the game does not track land plays per turn. If
`withLandDropPossibleCheck` is true, the caller asserts a land drop is available; each spell is also
checked with at most one suitable untapped land from hand. Common basic-land check conditions are
recognized; other conditional entry rules are conservatively treated as tapped. `wantsToPayLife`
allows mixing mana and life for phyrexian symbols, while keeping life above zero. During a human
player's turn, the hand also shows a gold inset border on cards returned by this estimate with
`withLandDropPossibleCheck=false` and `wantsToPayLife=true`. The preview evaluates the current client
snapshot without saving it and remains a visual hint, not a legality check.

This is not a full rules engine: it does not evaluate timing, targets, cost reductions, additional or
alternative casting costs, mana already floating, filter lands, conditional/granted mana abilities,
opponents' sources, or most restrictions. Unknown mana costs and unsupported sources are not assumed
playable. `PreparedDeckManaExamples.find("%Add%")` searches oracle text only among cards in imported
100-card prepared decks; its argument is a SQL LIKE pattern.

The private playable-cards endpoint and AI decision context use the same evaluator with no hypothetical
land drop or phyrexian life payment. They return only name, text, type tokens, power, toughness,
the original mana cost, and its `colouredMana` map (`cl` is generic mana). The result is a mana
estimate, not a legality ruling; land cards remain candidates even if a land has already been played.

## Default Starting Game

The protected Default template uses the prepared decks currently assigned to seats 1–4 on the Deck
Assignment page (see above). Import decks with `/api/import/deck` first and assign them.
Each load moves every library card once by a random distance with wraparound and draws seven cards
(the shuffle and draw are applied to the loaded state only, so every load shuffles anew). Card
quantities are preserved, including multiple copies of basic lands. A commander is the card flagged
as commander in the deck; the legacy name-based fallback (Tippy-Toe) only applies to decks without a
flagged commander. Existing saves keep their own cards and are never rebuilt.

## Testing the Application

1. Start PostgreSQL and the backend using the instructions above.
2. Verify game slots at: `http://localhost:8082/api/game/slots`
3. Start frontend: `ng serve --port 4201` 
4. Access UI at: `http://localhost:4201`

## Backend Persistence Status

The backend module owns the PostgreSQL entities, Spring Data repositories, transactional services,
DTOs, and Liquibase migrations. The webapp module is the only executable Spring Boot application and
depends on the backend module. This root Maven reactor layout replaces the previous nested/missing
webapp build references.

The card catalog and discovered card types are persisted. Game state is persisted in the built-in
and named slots, including four player seats, ordered zones, game-card instances, counters,
attachments, commander state, and commander damage. Game state is loaded and saved through the
`/api/game` endpoints above. Startup initializes missing slots idempotently; it does not overwrite
existing slot data. Liquibase migrates existing game players and zones into player-state rows,
retaining their IDs and saved data. Legacy player rows remain separate identities; they are not
automatically merged across slots. Back up an existing database before applying the migration.

The PostgreSQL integration test requires an **empty disposable database**. Set
`COMMANDER_TEST_DATABASE_URL`, `COMMANDER_TEST_DATABASE_USER`, and `COMMANDER_TEST_DATABASE_PASSWORD`
and run `mvn -pl webapp -am -Dtest=PlayerGameStateIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test`.
Without the URL the integration test is skipped.

The game-state persistence plan and its acceptance criteria below document the intended data contract
and follow-up verification scope; they are not a statement that the backend is still in-memory.

## Angular Frontend Structure

The frontend has been restructured using proper Angular component-based architecture:

### File Structure:
- `src/app/app.component.html` - Main HTML template
- `src/app/app.component.ts` - Component logic and Angular bindings  
- `src/app/app.component.scss` - CSS styles for the application
- `src/app/app.module.ts` - Application module with imports and declarations

### Features Implemented:
1. **Component-Based Architecture** - Clean separation of concerns
2. **Responsive Design** - Grid layout matching requirements
3. **Proper Angular Structure** - Entry point through main index.html
4. **CSS Styling** - Complete styling in SCSS files
5. **Module Configuration** - Proper Angular module setup

### Angular Components:
- `app-root` component serves as the main application container
- Header, Main Content Grid, Detail View, and Footer components are implemented
- All UI elements match the original design requirements

## Footer Behavior Rules

For this application, the footer serves only to display the version number in the format "version X.Y" (e.g., "version 0.2").
The header is responsible for navigation links between different sections of the application.

## Game Page Header/Footer Implementation

### Game Header
- Displays names and life point counts of four players
- Highlights the current player in red text
- Updates dynamically during gameplay

### Game Footer  
- Shows game phases with the current phase highlighted
- Displays turn number (e.g., "Turn: 14")
- Contains navigation buttons for "Previous Phase", "Next Phase", and "End Turn"
- Positioned at the bottom of the screen during active gameplay

## Docker Database Setup

### Database Startup Scripts
The project now includes scripts for managing the PostgreSQL database:

- `start-db.sh` - Starts the PostgreSQL container with:
  - Database name: `commander_db`
  - Username: `commander_user`
  - Password: `commander_password`
  - Port mapping: `25600:5432`

- `stop-db.sh` - Stops the database container

- `run-complete.sh` - Starts the complete system:
  1. Starts PostgreSQL database
  2. Starts Spring Boot backend (port 8082)
  3. Waits for initialization and provides status information

### Docker Setup Notes
The database will be accessible at:
- Host: `localhost`
- Port: `25600` 
- Database name: `commander_db`
- Username: `commander_user`
- Password: `commander_password`

### Database Initialization
The application uses Liquibase for database schema management. When the backend starts:
1. It will connect to the PostgreSQL database
2. Liquibase will automatically create tables if they don't exist
3. The database schema will be initialized with proper structure

### Troubleshooting Docker Issues
If you encounter npipe errors or Docker connection issues:
1. Ensure Docker Desktop is running
2. Check that your user has permissions to access Docker
3. Restart Docker Desktop and try again
4. Verify Docker daemon is responsive by running: `docker info`

### Running the System
Start PostgreSQL separately with `scripts/start-db.sh`, and install the frontend dependencies in
`frontend/src/main/frontend` with `npm install`. Then run `scripts/start-all.sh` in Git Bash.
It builds the Maven reactor, starts the webapp on port 8082 and the frontend on port 4201, and
waits for both to respond. Output is written to `backend.log` and `frontend.log` in the project
root. The services continue running after the script exits.

Alternatively, `scripts/run-complete.sh` starts PostgreSQL and the backend only.

### Stopping the System
Use `scripts/stop-all.sh` to stop the backend and frontend started by `start-all.sh`. It does not
stop independently launched services or PostgreSQL. Use `scripts/stop-db.sh` to stop the database.

## Data Import

The full card-import button in Database Overview is temporarily disabled. The endpoint
`POST /api/import/cards` remains available and accepts:

- `lines`: number of JSONL records to process; `0` imports the complete file
Legacy requests with `testOnly=true` are rejected rather than starting an actual import.
The service reads the path configured by
`cards.import.file-path`, defaulting to `import cards/default-cards-20261109100640.jsonl` relative to
the repository root. Override the property if the backend starts elsewhere. It parses records in batches of 1,000 through
`CardsFromJsonParserFactory`, and the controller returns the imported-card count or an HTTP error.
The UTF-8 file is read once. Invalid records or database errors stop the import; previously committed
batches remain in the database, and the import can be run again.

Imported cards and their dynamically discovered types are persisted to PostgreSQL. Existing cards are
identified by Scryfall ID and skipped on subsequent imports. Different printings with the same Oracle
ID remain separate cards. Types from each batch are matched by normalized name and new types are
saved before the cards. The full catalog import can be lengthy; use the `lines` parameter to run a
smaller import first.
SQL statement output is disabled by default, and Hibernate logs at WARN or higher.
Avoid running multiple imports concurrently.
Types are inferred from printed type lines, so unusual novelty-card wording can produce extra type
names. The catalog does not model individual card faces: when power or toughness appears only on
faces, those values are not currently stored.

Example request:

```text
POST http://localhost:8082/api/import/cards?lines=0
```

Deck lists are either the MTG Arena "proper" format (main list, `SIDEBOARD:` block, blank line,
commander) or the older `Name ...`, optional `Commander`, `Deck` and optional `Sideboard` format, with
card lines in the form `quantity card name`. Sideboards are ignored. Card names must already
exist in the catalog; an invalid or missing card aborts the import without saving a partial deck.
When multiple printings share a name, the lowest-ID catalog entry is selected. If there is no exact
match, a front-face name can match a catalog name of the form `front face // back face`.

## New Game Page Implementation

The game page at `/cmdgame` has this layout:

### Page Structure:
1. **Header** - Contains player information and life points, highlighting the current player
2. **Main Layout** - Two areas:
   - Left (75 %): a 2×2 player grid (or one expanded player area) with name, life points, deck size,
     commander and the card zones
   - Right: the card detail viewer, which keeps its width in every view mode
3. **Footer** - Contains game phases, turn number, and control buttons

### Implementation Details:
- Created new Angular component for the game page
- Added routing configuration for `/cmdgame` path
- Implemented responsive grid layout using CSS flexbox
- Added header and footer components to maintain consistent UI elements across pages
- Integrated with existing application structure and services

## AI Player API: Remaining Work

The public and own-private read endpoints are implemented as described above. Remaining work includes
persisted, game-scoped access leases for opponents' hidden information, human approval/revocation UI,
auditing without storing revealed card contents, and broader authorization/visibility integration tests.
See [Todos_endpoints_for_AI.txt](Todos_endpoints_for_AI.txt) for the refined task breakdown.

## AI Assistant Development Guidelines

1. This is a local-use web application. The Angular initial-bundle budget may be increased up to 3 MB as needed.
2. After Angular frontend changes, verify compilation with `scripts/run-angular-serve.sh` and inspect `frontend/src/main/frontend/angular-serve-feedback.txt`. If compilation fails, make up to two corrective attempts. Once compilation succeeds, report completion.
3. Do not run browser automation (including Playwright or browser MCP tools) unless the user explicitly requests it. The user will test visual changes in their browser and provide feedback.

## Game-State Persistence Design and Verification

The implementation separates shared catalog card data from mutable game-card instances. The target
schema and acceptance criteria below remain useful for reviewing completeness and planning additional
tests. In particular, keep catalog definitions immutable during gameplay; counters, tapped state,
attachments, zone membership, and other mutable values belong to a game-specific card instance.

### Target data model

1. Keep `cards` as the shared catalog, keyed by its database ID and unique Scryfall ID. Store printed
   name/title, oracle text, mana cost, types, colors, and permanent classification there. Do not store a
   player's mutable copy of a card on this row.
2. Add `game_session` with an ID, optional name, creation/update timestamps, turn number, current phase,
   current-player reference, and an optimistic-lock version.
3. Add `game_player` with a generated ID, game-session foreign key, seat number (1-4), display name,
   life total, poison counters, human/AI flag, and commander reference. Enforce one player per seat in a
   game and exactly four players when a game is initialized.
4. Add `game_card_instance` to represent each physical/logical copy in a game. It should reference a
   catalog card when applicable and record owner, controller, token status/name for tokens without a
   catalog row, tapped state, commander tax, and other per-copy state. Zone membership should live only
   in the zone tables. Counters should be
   child rows keyed by card instance and counter type/name; attachments should use a join table between
   card instances with foreign keys and self-attachment protection.
5. Implement the explicitly requested ordered zone tables: `player_deck`, `player_hand`,
   `player_graveyard`, `player_battlefield`, `player_exile`, `player_lands`, and `player_command_zone`.
   Each row should reference a player and a `game_card_instance`, include a zero-based position, and
   have a uniqueness constraint on `(player_id, position)`. Ensure an instance belongs to exactly one
   zone through service-level validation inside the same transaction; never duplicate a catalog card
   just to move it between zones.
6. Add foreign keys, indexes for game/player/zone lookups, unique seat and position constraints, and
   Liquibase migrations. Define delete behavior explicitly: deleting a game removes its player/instance/
   zone state but must not delete shared catalog cards.

### Implementation phases

1. **Audit and contract:** inventory the existing card/player fields and frontend zones; define DTOs for
   game creation, full-state load/save, zones, counters, and attachments. Decide which fields are
   canonical catalog data versus per-game state before writing migrations.
2. **Schema and entities:** add versioned Liquibase changesets and JPA entities/relationships for the
   game, players, instances, counters, attachments, and each required zone table. Add repository
   interfaces with narrowly scoped queries. Keep database entities out of controller responses.
3. **Transactional services:** implement idempotent initialization of exactly four seats and a default
   game; implement atomic state save/load and zone movement. Validate ownership, controller, valid
   positions, attachment cycles, commander uniqueness, and cross-game references before commit. Use
   optimistic locking to reject stale saves rather than silently overwriting newer state.
4. **API and seed migration:** expose versioned DTO-based endpoints to create/load/save a game and
   mutate player/zone state. Replace hard-coded in-memory player/card fixtures only after equivalent
   database-backed behavior exists. Make default demo-game creation idempotent so application restart
   does not append duplicate players/cards.
5. **Frontend integration:** add an Angular game-state service; load a game at `/cmdgame`, persist edits
   through the API, and preserve stable instance IDs across hand, battlefield, graveyard, exile, lands,
   deck, and command-zone moves. Keep the current local fixture available only as an explicit demo or
   offline fallback, not as a success-shaped response to API failures.
6. **Verification and rollout:** test Liquibase against an empty database and an existing catalog,
   validate four-player constraints, save/load round trips, ordering, tokens, counters, tapped state,
   attachments, commander state, and rollback on invalid moves. Add repository/service/controller tests,
   then run an end-to-end game-state test before removing old transient arrays and fixtures.

### Acceptance criteria

- Restarting the backend and loading the saved game reproduces all four seats, life totals, every zone's
  card order, tokens, tapped state, counters, attachments, and commander state.
- Moving a card between zones is atomic, preserves its game-card instance identity, and cannot create
  duplicate zone membership.
- Saving a game never mutates or deletes the shared catalog card.
- Creating the default game more than once is idempotent; concurrent stale writes are reported instead
  of silently losing changes.
- Frontend errors are surfaced to the user, and the API never substitutes mock state for failed loads.