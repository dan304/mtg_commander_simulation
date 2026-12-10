# MTG Commander Simulator - Project Analysis

## Overview
A full-stack application for simulating 4-player Magic: The Gathering Commander games with Spring Boot backend and Angular frontend.

## Project Structure

### Backend Architecture (Multi-module Maven)
```
project-mtg-commander-simulator/
├── backend/                    # JPA domain, repositories, services, DTOs
│   └── src/main/java/com/mtg/commander/
│       ├── model/             # JPA entities (Card, GameSession, Player, etc.)
│       ├── repository/        # Spring Data repositories
│       ├── service/           # Business logic services
│       ├── dto/               # Data Transfer Objects
│       └── controller/        # Legacy controllers (mostly moved to webapp)
├── webapp/                     # Executable Spring Boot application
│   └── src/main/java/com/mtg/commander/
│       ├── webapp/            # REST controllers, security config
│       └── service/           # Application-specific services
└── frontend/                   # Angular SPA
    └── src/main/frontend/src/app/
        ├── game-page/         # Main game interface
        ├── deck-assignment/   # Deck management
        ├── database-overview/ # Card catalog browser
        ├── endpoints-overview/# AI access administration
        └── shared/            # Shared components (card-area)
```

## Technology Stack

### Backend
- **Java 17** with Spring Boot 3.1.0
- **Spring Data JPA** for persistence
- **PostgreSQL** database (port 25600)
- **Liquibase** for schema migrations
- **Maven** multi-module build

### Frontend
- **Angular** (modern standalone components + modules)
- **TypeScript** with strict typing
- **PrimeNG** UI components
- **RxJS** for reactive programming

## Key Features Implemented

### ✅ Core Game Features
- 4-player game state tracking (life, zones, counters)
- Card catalog with dynamic types and colors
- Deck management and assignment system
- Save/load game states with version control
- Default template initialization
- Card import from JSONL files

### ✅ Player Management
- Persistent player seats (1-4) with API keys
- Human/AI flag per seat
- Prepared decks database
- Commander tracking and commander tax

### ✅ AI Integration (Partial)
- Public game information endpoints (`/api/ai/v1/game/*`)
- Private player reads (`/api/ai/v1/me/*`)
- Access request system for hidden information
- Lease-based authorization model
- Mulligan workflow support

### ✅ Security & Administration
- Session-based admin authentication
- CSRF protection for state changes
- API key validation for AI endpoints
- Active game tracking (only one active save)

## Database Schema Highlights

### Core Entities
- **cards** - Shared catalog (immutable during play)
- **game_sessions** - Save slots with turn/phase/version
- **players** - Reusable player identities
- **player_game_states** - Per-session seat data
- **game_card_instances** - Physical card copies in games
- **prepared_decks** - Reusable deck lists

### Game State Tables
- **player_deck**, **player_hand**, **player_graveyard**
- **player_battlefield**, **player_exile**, **player_lands**
- **player_command_zone**
- **game_card_counters**, **game_card_attachments**

### AI Access Control
- **access_requests** - Pending/approved/denied requests
- **access_leases** - Time-limited grants
- **access_audit_events** - Decision history
- **ai_private_notes** - Seat-scoped memory
- **ai_revealed_observations** - Observation records

## API Structure

### Human UI Routes (`/api/game/*`, `/api/admin/*`)
- Full game state load/save with version checking
- Deck assignment management
- Card catalog operations
- Import statistics and deck import

### AI Public Routes (`/api/ai/v1/game/*`)
- Game state summary (turn, phase, current player)
- Player public information (life, counts, zones)
- Battlefield, graveyard, exile, lands reads
- Token stacks aggregation

### AI Private Routes (`/api/ai/v1/me/*`)
- Hand and foretold cards (requires API key)
- Mulligan workflow endpoints
- Private notes and revealed information
- Access request submission

### Admin Routes (`/api/admin/*`)
- Seat management and API key rotation
- Access request review/approval
- Lease management and revocation
- Visibility grant administration

## Current Development Status

### Completed Phases (from Todos_endpoints_for_AI.txt)
- ✅ T07-T11: AI response projections and read endpoints
- ✅ T12-T16: Access request/lease system with approval workflow
- ✅ T18-T19: Private memory and persistent visibility grants

### Remaining Work
- ⏳ T01-T06: Contract documentation, key hardening, prototype cleanup
- ⏳ T17: Active grant management UI and audit history
- ⏳ T20: AI helper endpoints (deferred until state modeling complete)
- ⏳ T21-T23: Test matrix, OpenAPI docs, deck reconciliation

## Running the Application

### Prerequisites
- Java 17+, Maven, Node.js, Docker (for PostgreSQL)

### Quick Start
```bash
# Start database
scripts/start-db.sh

# Build and run backend
mvn -pl webapp -am -DskipTests package
java -jar webapp/target/webapp-0.0.1-SNAPSHOT.jar

# Frontend (separate terminal)
cd frontend/src/main/frontend
npm install
ng serve --port 4201
```

### Alternative: Complete Startup Script
```bash
scripts/run-complete.sh  # Starts DB + backend
scripts/start-all.sh     # Starts everything with logs
```

## Key Architectural Decisions

1. **Separation of Concerns**: Backend module for domain/persistence, webapp for runtime
2. **Game State Persistence**: Catalog cards are immutable; game-specific state in instances
3. **Version Control**: Optimistic locking prevents stale saves
4. **AI Authorization**: Lease-based model with human approval, not endpoint allow-lists
5. **Active Game Tracking**: Only one saved game active at a time for AI endpoints

## Testing Strategy

- Unit tests for services (backend module)
- Integration tests for controllers (webapp module)
- PostgreSQL integration test requires empty disposable database
- Frontend component tests with Jasmine/Karma

## Security Notes

⚠️ **Development Configuration**: Current setup is for local use only
- Public AI routes intentionally unauthenticated (local network assumption)
- API keys stored in clear text (T04 pending hardening)
- CSRF protection via cookie/header pattern
- Admin requires session authentication

**Do not expose to untrusted networks without security review.**

## Next Steps for Development

1. **Complete T01-T06**: Document contracts, harden keys, remove prototype code
2. **Implement T17**: Active lease management UI and audit filtering
3. **Add T21 tests**: Comprehensive authorization test matrix
4. **Create T22 docs**: OpenAPI examples and operator guide
5. **Reconcile T23**: Verify prepared decks match source lists

## File Locations Reference

- **Main README**: `README.md` (comprehensive feature documentation)
- **AI Task Breakdown**: `Todos_endpoints_for_AI.txt` (detailed implementation plan)
- **Database Scripts**: `scripts/` directory
- **Frontend Build Output**: `frontend/src/main/frontend/dist/commander-simulator/`
- **Backend Logs**: `backend.log`, `frontend.log` (when using start-all.sh)

---
*Generated: 2026-12-08*