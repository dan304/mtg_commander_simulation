# 4 Player Commander Simulator

A Java Spring Boot application with Angular frontend for simulating Magic: The Gathering Commander games.

## Project Structure

- `backend/` - JPA domain, repositories, services, DTOs, and Liquibase migrations
- `frontend/` - Angular frontend application
- `webapp/` - Executable Spring Boot application, controllers, security, and runtime configuration

## Features

- Track 4 players' life points, hands, graveyards, and battlefields
- Manage lands and mana resources
- Display battlefield cards in a scrollable list with search functionality
- Persist the card catalog, dynamic card types, and game state in PostgreSQL
- Load the protected Default starting template and save games in existing slots or named snapshots
- Load decks from .txt files
- Import JSONL card data in batches, skipping cards already stored by Scryfall ID
- Assign prepared decks to the four players, view, edit and delete decks (see [Deck Assignment](#deck-assignment-version-068))
- Save games into new save slots, overwrite them, and autosave a "Latest" state on End Turn
- Shuffle a player's deck from the interaction menu

## Deck Assignment (version 0.6.8)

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
  players that used the deck; their already created card instances stay until a deck is assigned
  again, which rebuilds the template.

**Deck import (`/api/import/deck`)**
- Supports the MTG Arena style "proper" list: main list, optional `SIDEBOARD:` block (imported), then a
  blank line and the commander. The older `Commander`/`Deck`/`Name` format still works.
- Decks without a name are called `Deck-1`, `Deck-2`, … (highest existing number plus 1).
- Import fails with "Card not found in catalog" when a card is missing in the database.

**Game page**
- The save dropdown has a "New Save" option that asks for a title and creates a new save slot.
- Loading a save asks for confirmation ("Are you sure you want to load Save …?").
- Ending a turn stores the state in the session titled "Latest".
- *Shuffle Deck* in the interaction menu shuffles the player's library with the same algorithm as the
  fresh-game initialisation, without drawing seven cards.

**Deck endpoints**
- GET `/api/prepared-decks` - List decks (id, name, description)
- GET `/api/prepared-decks/{id}` - Deck details with cards
- GET `/api/prepared-decks/{id}/usage` - Players assigned in the template and saves referencing the deck
- PUT `/api/prepared-decks/{id}` - Update name, description and optionally the remaining cards/amounts
- DELETE `/api/prepared-decks/{id}` - Delete a deck and detach it from players
- GET/PUT `/api/game/deck-assignments` - Read or save the four seat assignments (`preparedDeckId` may be `null`)

After pulling these changes run `npm install` in `frontend/src/main/frontend` (Font Awesome).

## Running the Application

From the repository root, build the executable webapp and its backend dependency:

```text
mvn -pl webapp -am -DskipTests package
java -jar webapp/target/webapp-0.0.1-SNAPSHOT.jar
```

The backend runs on port 8080 and expects PostgreSQL at `localhost:25600`. The Windows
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
- GET `/api/game/slots` - List sessions with their ID, slot key, title and default-template flag
- GET `/api/game/{slot}` - Load a complete four-player game state
- PUT `/api/game/{slot}` - Save the complete game state (optimistic version check)
- POST `/api/game/{sourceSlot}/snapshots/{targetSlot}` - Create a new named copy; existing slots are not overwritten
- GET `/api/game/{slot}/player-states` - List the player states and persistent player IDs for a slot
- GET `/api/game/player-states?playerId={id}` - List saved states for a persistent player ID
- GET `/api/game/player-states/{id}` - Load one player state
- PUT `/api/game/player-states/{id}` - Save one player state using the returned DTO and version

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

The current game and card APIs are permitted without authentication for local use. Access-management
routes require authentication, but the frontend does not currently provide a login flow. Do not expose
this development configuration to an untrusted network.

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

## Default Starting Game

The protected Default template uses the imported Serah, Y'shtola, Squirrel and Ghalta decks for
seats 1–4. Import each of the four deck files once before loading Default; missing or duplicate
deck names are reported as errors. Tippy-Toe is taken from the Squirrel deck as its commander.
Each load moves every library card once by a random distance with wraparound and draws seven cards.
The current source lists are incomplete: after drawing, the libraries contain 70, 64, 73 and 78
cards respectively. Card quantities are preserved, including multiple copies of basic lands.
The legacy `default` and `last_saved` slots and existing snapshots remain unchanged.

## Testing the Application

1. Start PostgreSQL and the backend using the instructions above.
2. Verify game slots at: `http://localhost:8080/api/game/slots`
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
  2. Starts Spring Boot backend (port 8080)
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
It builds the Maven reactor, starts the webapp on port 8080 and the frontend on port 4201, and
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
POST http://localhost:8080/api/import/cards?lines=0
```

Deck lists use `Name ...`, optional `Commander`, `Deck` and optional `Sideboard` sections, with
card lines in the form `quantity card name`. Sideboards are ignored. Card names must already
exist in the catalog; an invalid or missing card aborts the import without saving a partial deck.
When multiple printings share a name, the lowest-ID catalog entry is selected. If there is no exact
match, a front-face name can match a catalog name of the form `front face // back face`.

## New Game Page Implementation

A new game page has been implemented at `/cmdgame` with a grid layout featuring:

### Page Structure:
1. **Header** - Contains player information and life points, highlighting the current player
2. **Main Grid Layout** - Organized in 3 columns:
   - Left Column: Player information and controls
   - Center Column: Battlefield view (scrollable card list)
   - Right Column: Detailed card view and player stats
3. **Footer** - Contains game phases, turn number, and control buttons

### Implementation Details:
- Created new Angular component for the game page
- Added routing configuration for `/cmdgame` path
- Implemented responsive grid layout using CSS flexbox
- Added header and footer components to maintain consistent UI elements across pages
- Integrated with existing application structure and services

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