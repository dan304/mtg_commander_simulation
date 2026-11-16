# 4 Player Commander Simulator

A Java Spring Boot application with Angular frontend for simulating Magic: The Gathering Commander games.

## Project Structure

- `backend/` - Spring Boot backend application
- `frontend/` - Angular frontend application
- `webapp/` - New web module containing controllers, security config and main application class

## Features

- Track 4 players' life points, hands, graveyards, and battlefields
- Manage lands and mana resources
- Display battlefield cards in a scrollable list with search functionality
- Connect to PostgreSQL database for card information
- Load decks from .txt files
- API access control for human vs AI player interactions
- Import statistics tracking
- Full card import functionality

## Running the Application

### Backend (Spring Boot)
1. Navigate to `backend` directory
2. Run: `mvn spring-boot:run`
3. The backend will start on port 8081

### Frontend (Angular)
1. Navigate to `frontend/src/main/frontend` directory
2. Run: `ng serve --port 4201`
3. The frontend will start on port 4201

## API Endpoints

### Cards
- GET `/api/cards` - Get all cards
- GET `/api/cards/{id}` - Get specific card

### Game State (Human player access only)
- GET `/api/game/read/players/{playerId}/life` - Get player life points
- GET `/api/game/read/players/{playerId}/hand-size` - Get player hand size
- GET `/api/game/read/players/{playerId}/battlefield` - Get battlefield cards
- GET `/api/game/read/players/{playerId}/graveyard` - Get graveyard cards
- GET `/api/game/read/phase` - Get current game phase

### Read-Only Endpoints (AI Players)
- GET `/api/game/read/players/{playerId}/battlefield/getAllCreatures` - Get all creatures on battlefield
- GET `/api/game/read/players/{playerId}/battlefield/getAllArtifacts` - Get all artifacts on battlefield
- GET `/api/game/read/players/{playerId}/battlefield/get/{cardid}` - Get specific card from battlefield
- GET `/api/game/read/players/{playerId}/resources/getManaAvailable` - Get available mana
- GET `/api/game/read/players/{playerId}/resources/getLandsTapped` - Get tapped lands count
- GET `/api/game/read/players/{playerId}/resources/getTreasuretokensAvailable` - Get treasure tokens count
- GET `/api/game/read/players/{playerId}/hand/getFullHand` - Get full hand (requires access code)
- GET `/api/game/read/players/{playerId}/hand/getOneCardRandom` - Get random card from hand (requires access code)
- GET `/api/game/read/players/{playerId}/deck/scry/{number}` - Scry top cards (requires access code)

### Edit Endpoints (Human Player Only)
- POST `/api/game/edit/players/{playerId}/battlefield/removeTargetCard` - Remove card from battlefield
- POST `/api/game/edit/players/{playerId}/battlefield/exileTargetCard` - Exile card from battlefield
- POST `/api/game/edit/players/{playerId}/battlefield/removeAll` - Remove all cards from battlefield
- POST `/api/game/edit/players/{playerId}/graveyard/returntoHand` - Return card to hand
- POST `/api/game/edit/players/{playerId}/graveyard/returnToBattlefield` - Return card to battlefield
- POST `/api/game/edit/players/{playerId}/graveyard/exile` - Exile card from graveyard
- POST `/api/game/edit/players/{playerId}/hand/addCard` - Add card to hand
- POST `/api/game/edit/players/{playerId}/hand/removeCard` - Remove card from hand
- POST `/api/game/edit/players/{playerId}/deck/search` - Search deck for card (requires access code)
- POST `/api/game/edit/players/{playerId}/deck/mill/{number}` - Mill cards from top of deck (requires access code)
- POST `/api/game/edit/players/{playerId}/deck/draw/{number}` - Draw cards from deck (requires access code)
- POST `/api/game/edit/players/{playerId}/deck/drawForTurn` - Draw card for turn (automatic access)

### Access Management (Human player only)
- GET `/api/access/endpoints` - Get available endpoints for access codes
- POST `/api/access/generate` - Generate access code for specific endpoint
- POST `/api/access/validate` - Validate an access code

### Import Statistics
- GET `/api/import/statistics` - Get latest import statistics
- GET `/api/database/import-statistics` - Get latest import statistics (alternative endpoint)
- POST `/api/import/cards?lines=10000&testOnly=false` - Start card import process

## Security Features

1. **Access Control**: Only human players can perform destructive actions (destroy, exile, bounce)
2. **API Keys**: AI players can only access specific endpoints with generated access codes
3. **One-time Use Codes**: Access codes are single-use and expire after one hour
4. **Restricted Endpoints**: Most write operations are restricted to human player only

## Data Model

### Card Entity
- `id`: Unique identifier
- `name`: Card name
- `alternativeTitle`: Alternative card title (for reprints)
- `permanent`: Whether the card is permanent
- `manaAsString`: Mana cost as string
- `text`: Card effect text
- `mana`: Embedded ManaCost object with colorless and colored mana
- `type`: Set of card types (CREATURE, INSTANT, SORCERY, etc.)
- `colour`: List of card colors (WHITE, BLUE, BLACK, RED, GREEN)
- Transient fields for game state tracking

### Creature Card Subclass
- `creatureType`: Enum of creature types
- `power` and `toughness`: Creature stats
- Special tracking flags for adventure/prepared status, summoning sickness, commander status

## Dummy Data

The application includes dummy cards for testing:
1. "Card 1" - Creature with 1/1 power/toughness and tap effect
2. "Card 2" - Instant spell with target creature effect
3. "Card 3" - Aura enchantment with +2/+2 to target creature effect

## Testing the Application

1. Start backend: `mvn spring-boot:run`
2. Access API at: `http://localhost:8081/api/demo`
3. Start frontend: `ng serve --port 4201` 
4. Access UI at: `http://localhost:4201`

## Next Steps

1. Connect to PostgreSQL database with card data
2. Implement full game state management
3. Create proper AI player integration
4. Add detailed battlefield and graveyard tracking
5. Implement comprehensive game phase handling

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
  2. Starts Spring Boot backend (port 8081)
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
To start the complete system:
1. Run `run-complete.sh` in Git Bash
2. The scripts will automatically handle database, backend, and frontend startup
3. All processes will run in the background
4. Press Enter to keep them running

### Stopping the System
Use `stop-all.sh` to stop both backend and frontend services.
Use `stop-db.sh` to stop just the database.

## Data Import

### JSON File Structure
The application will process a JSONL file containing Magic: The Gathering card data with the following key fields:
- `name`: Card name
- `oracle_text`: Card effect text (this is the primary text field we use)
- `mana_cost`: Mana cost string (e.g., "{1}{U}{R}{W}")
- `cmc`: Converted mana cost (sum of all mana costs)
- `type_line`: Full type line with card types and subtypes
- `id`: Sryfall ID for duplicate detection

### Example JSON Structure
```json
{
  "name": "Lightning Bolt",
  "oracle_text": "Deal 3 damage to any target.",
  "mana_cost": "{R}",
  "cmc": 1,
  "type_line": "Instant"
}
```

### Import Process Features
The card import system includes:

1. **Parallel Processing**: 
   - Uses batch processing of 1000 lines at a time
   - Processes large JSONL files efficiently without memory issues
   - Saves batches to database in chunks

2. **Error Handling**:
   - Graceful handling of malformed JSON lines
   - Logs each problematic line with line number and error details
   - Continues processing even if individual lines fail
   - No single point of failure during import

3. **Duplicate Prevention**:
   - Checks for duplicate Sryfall IDs to prevent database conflicts
   - Skips cards that already exist in the database
   - Maintains data integrity

4. **Progress Tracking**:
   - Logs progress every 5,000 cards processed
   - Shows percentage completion relative to total file size
   - Provides real-time feedback during long imports

5. **Memory Efficiency**:
   - Processes files in batches (no loading entire 600MB file into memory)
   - Handles large JSONL files without performance issues
   - Efficient parsing and object creation

### Import Endpoint
The application provides an API endpoint for importing cards:
- `POST /api/import/cards?lines=10000&testOnly=false`
- `lines`: Number of lines to process (default 10,000)
- `testOnly`: Set to true for test mode without actual database changes

### Testing Import
To test the import functionality:
1. Run `./run-complete.sh` to start database and backend
2. Make a POST request to `/api/import/cards?lines=10000&testOnly=false`
3. Monitor logs for progress and errors
4. Check database for imported cards

### Example Test Output
```
INFO  Starting card import from G:\default-cards-20261109100640.jsonl
INFO  Processing batch 1 with 1000 lines
INFO  Saved batch 1 with 1000 cards
INFO  Processing batch 2 with 1000 lines
INFO  ...
INFO  Import completed successfully. Total cards: 10000, Unique types: 14
```

### Card Type Parsing
- `type_line` is parsed to extract card types:
  - "Creature" → CREATURE type
  - "Instant" → INSTANT type  
  - "Sorcery" → SORCERY type
  - "Enchantment" → ENCHANTMENT type
  - "Artifact" → ARTIFACT type
  - "Land" → LAND type
  - "Planeswalker" → PLANESWALKER type
  - "Legendary" → LEGENDARY type

### Mana Cost Parsing
- `mana_cost` is parsed into:
  - Colorless mana amount (e.g., "1" from "{1}{U}{R}{W}")
  - Colored mana costs (W, U, B, R, G)
  - Phyrexian mana (e.g., "W/P") treated as base color
  - Stored in `manaAsString` field for later processing

## Import Process

The import system will:
1. Read JSONL file in batches of 1000 lines
2. Convert each card to our internal Card format
3. Extract all relevant information including type line parsing
4. Check for duplicate Sryfall IDs to avoid database conflicts
5. Write converted cards to database in batches for efficient storage

## Memory Optimization

- Cards are stored as base `Card` objects unless they are creatures (when `isCreature()` returns true)
- Only creature cards are converted to `CreatureCard` subclass when more detailed information is available
- This approach saves memory by avoiding unnecessary object hierarchy

## Import Statistics Tracking

The application now tracks import statistics including:
1. **Import Date**: Timestamp of when the import occurred
2. **Cards Imported**: Total number of cards processed in this import
3. **Unique Types Imported**: Number of unique card types found during import
4. **Status Message**: Status information about the import (success, error, etc.)

### API Endpoints for Import Statistics:
- `GET /api/import/statistics` - Get latest import statistics
- `GET /api/database/import-statistics` - Get latest import statistics (alternative endpoint)

These endpoints return an ImportStats object with the following fields:
- `importDate`: Date and time of import
- `cardsImported`: Count of cards imported
- `uniqueTypesImported`: Count of unique card types
- `statusMessage`: Status message ("never" if no imports yet, or error messages)

## Import Button in Database Overview

The database overview page now includes buttons to trigger card import:

1. **Start Test Import (1000 lines)** - Run a test import with 1000 lines for quick testing
2. **Start Full Import (10000 lines)** - Run a full import with 10,000 lines

The import process will:
- Read from `G:/project-mtg-commander-simulator/import cards/default-cards-20261109100640.jsonl`
- Parse cards in batches of 1000 lines
- Save to the database
- Track and save statistics automatically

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