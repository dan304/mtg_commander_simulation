# Agent Context: MTG Commander Simulator

## Project Overview
This is a full-stack web application for simulating 4-player Magic: The Gathering Commander games. It tracks game state, manages card catalogs, handles deck assignments, and provides AI integration endpoints for automated players.

## Technology Stack
- **Backend**: Java 25, Spring Boot 3.5, Spring Data JPA, PostgreSQL
- **Frontend**: Angular (TypeScript), PrimeNG components, RxJS
- **Build**: Maven multi-module project, npm for frontend
- **Database**: PostgreSQL with Liquibase migrations

## Project Structure

```
project-mtg-commander-simulator/
├── backend/                    # Core domain logic, entities, repositories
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
├── frontend/                   # Angular SPA
│   └── src/main/frontend/src/app/
│       ├── game-page/         # Main game interface component
│       ├── deck-assignment/   # Deck management UI
│       ├── database-overview/ # Card catalog browser
│       ├── endpoints-overview/# AI access administration
│       └── shared/            # Shared components (card-area)
├── scripts/                    # Startup and utility scripts
├── docs/                       # Additional documentation
└── import cards/               # JSONL card data files
```

## Key Architectural Patterns

### 1. Module Separation
- **backend module**: Contains all JPA entities, repositories, services, and DTOs
- **webapp module**: Executable Spring Boot app with controllers and security configuration
- This separation allows testing backend logic independently of the web layer

### 2. Game State Management
- **Catalog cards** (`cards` table): Immutable shared definitions
- **Game card instances** (`game_card_instances`): Mutable per-game state (counters, tapped status, attachments)
- **Player game states**: Per-session seat data with life totals, zones, commander info
- **Ordered zone tables**: Separate tables for deck, hand, graveyard, battlefield, exile, lands, command zone

### 3. AI Authorization Model
- **Public endpoints** (`/api/ai/v1/game/*`): No authentication, exposes only public information
- **Private endpoints** (`/api/ai/v1/me/*`): Require X-Api-Key header, resolve seat from key
- **Lease-based access**: Human-approved grants for accessing hidden information
- **Active game tracking**: Only one saved game can be active at a time for AI endpoints

### 4. Security Model
- **Admin routes** (`/api/admin/*`): Session-based authentication with CSRF protection
- **AI routes**: API key validation at controller boundary
- **Human/AI flags**: Persistent per-seat configuration independent of game state
- **CSRF pattern**: Frontend echoes XSRF-TOKEN cookie in X-XSRF-TOKEN header

## Important Conventions

### Entity Design
- Use `@Entity` with explicit `@Table(name = "...")` annotations
- Implement `equals()` and `hashCode()` based on database IDs where applicable
- Use `@PrePersist` and `@PreUpdate` lifecycle callbacks for timestamps
- Keep catalog data immutable during gameplay; mutable state belongs to game instances

### Service Layer
- Annotate services with `@Service`
- Use `@Transactional(readOnly = true)` for read-only operations
- Validate business rules before persisting changes
- Handle optimistic locking conflicts explicitly

### Repository Pattern
- Extend `BaseRepository<T, ID>` which provides JpaRepository + JpaSpecificationExecutor
- Use Spring Data query methods or `@Query` annotations
- Keep repository interfaces focused on data access, not business logic

### Import Hygiene (Code Readability)
**Always use proper imports instead of fully qualified class names for better readability.**
Use explicit types for Java local variables, resources, and lambda parameters; do not use `var`.

#### Rules:
1. **Import all classes at the top** of the file with other imports
2. **Use short class names** in declarations, method bodies, constructor calls, and static method calls
3. **Never use fully qualified names** like `com.mtg.commander.repository.PlayerRepository` when you can import it
4. **Exception**: Only use fully qualified names if there's a naming conflict with another class

#### Example:
```java
// ❌ WRONG - Poor readability:
private final com.mtg.commander.repository.PlayerRepository playerRepository;

// ✅ CORRECT - Clean and readable:
import com.mtg.commander.repository.PlayerRepository;
private final PlayerRepository playerRepository;
```

### Naming Conventions (CRITICAL)
**Never use underscores in variable names or method names. Use camelCase for all regular identifiers.**

#### Rules:
1. **Variables and methods**: Always use camelCase (e.g., `isAdminAuthenticated`, `checkAuth()`, `playerName`)
2. **Constants only**: Underscores are allowed ONLY in constant names (e.g., `final static String EXAMPLE_OF_CONSTANT`, `const EXAMPLE_2_OF_CONSTANT: string = 'value'`)
3. **Database identifiers**: Underscores are allowed ONLY in PostgreSQL table/column names (e.g., `player_id`, `art_url`)
4. **No exceptions**: Do not use underscores for private fields, local variables, parameters, or method names

#### Examples:
```typescript
// ❌ WRONG - Never do this:
private readonly _isAdminAuthenticated = new BehaviorSubject<boolean>(false);
const _userName = 'John';
function _calculateTotal() { }

// ✅ CORRECT - Clean and readable:
private readonly isAdminAuthenticatedSubject = new BehaviorSubject<boolean>(false);
const userName = 'John';
function calculateTotal() { }
```

```java
// ❌ WRONG - Never do this:
private final String _playerName;
public void _updateGameState() { }

// ✅ CORRECT - Clean and readable:
private final String playerName;
public void updateGameState() { }
```

This improves code scanning, reduces visual clutter, and makes the codebase more maintainable.

### Database Access Guidelines (CRITICAL)
**NEVER write raw SQL strings in service classes or use JdbcTemplate for application data queries.**

#### Required Approach:
1. **Always create proper JPA repository methods** for any database operations
2. **Use Spring Data method naming conventions** for simple queries:
   - `findFirstByNameStartingWithOrderByIdAsc()`
   - `findBySlotKey(String slotKey)`
   - `countByActiveGameTrue()`
3. **Use @Query annotations** for complex queries that can't be expressed with method names:
   ```java
   @Query("SELECT COUNT(DISTINCT g.slotKey) FROM GameSession g")
   long countDistinctSlotKeys();
   ```
4. **Never use JdbcTemplate.queryForObject()** or similar methods in services
5. **Exception**: Only use JdbcTemplate for database metadata queries (system catalogs, table sizes, etc.)

#### Examples of Correct Implementation:
```java
// ❌ WRONG - Never do this in services:
public long getUniqueSavedGamesCount() {
    String sql = "SELECT COUNT(DISTINCT slot_key) FROM game_sessions";
    return jdbcTemplate.queryForObject(sql, Long.class);
}

// ✅ CORRECT - Use repository methods:
public long getUniqueSavedGamesCount() {
    return gameSessionRepository.countDistinctSlotKeys();
}
```

#### Repository Method Creation:
- Create new methods in existing repositories or create new repository interfaces
- Follow the entity relationship structure (e.g., DeckCardRepository for prepared_deck_cards)
- Use proper JPA query syntax, not native SQL unless absolutely necessary

### Controller Structure
- Place REST controllers in `webapp` module under `com.mtg.commander.webapp` package
- Use `@RestController` with explicit `@RequestMapping` paths
- Return DTOs, never JPA entities directly
- Handle errors with appropriate HTTP status codes

### Frontend Patterns
- Use Angular modules for feature organization (GamePageModule, DatabaseOverviewModule, etc.)
- Create services with `@Injectable({ providedIn: 'root' })`
- Use RxJS observables for API calls and reactive state management
- Follow Angular component-based architecture with separate HTML/TS/SCSS files

## Database Migrations
- All schema changes must go through Liquibase changesets
- Never modify existing changesets; create new ones instead
- Test migrations against both empty and existing databases
- Maintain backward compatibility when possible

## Testing Strategy
- Unit tests for services in backend module
- Integration tests for controllers in webapp module
- PostgreSQL integration test requires empty disposable database
- Set environment variables: `COMMANDER_TEST_DATABASE_URL`, `COMMANDER_TEST_DATABASE_USER`, `COMMANDER_TEST_DATABASE_PASSWORD`

## Common Tasks

### Adding a New Entity
1. Create JPA entity in `backend/src/main/java/com/mtg/commander/model/`
2. Create repository interface extending `BaseRepository<T, ID>`
3. Add Liquibase changeset for table creation
4. Create service with business logic
5. Create DTOs for API responses
6. Add controller endpoints if needed

### Adding a New API Endpoint
1. Determine which module (backend vs webapp)
2. Create/update DTO in `dto` package
3. Implement service method with validation
4. Add controller endpoint with proper HTTP method and path
5. Add security configuration if required
6. Write tests for the endpoint

### Frontend Component Work
1. Navigate to appropriate feature module directory
2. Create/update component files (TS, HTML, SCSS)
3. Add to module declarations if new component
4. Update services for API communication
5. Test compilation with `scripts/run-angular-serve.sh`

## Current Development Focus
Based on `Todos_endpoints_for_AI.txt`:
- **Completed**: AI read endpoints, access request/lease system, private memory
- **In Progress**: Contract documentation, key hardening, prototype cleanup
- **Remaining**: Active lease management UI, comprehensive test matrix, OpenAPI docs

## Running the Application

### Quick Start (Development)
```bash
# Terminal 1: Start database and backend
scripts/start-db.sh
mvn -pl webapp -am -DskipTests package
java -jar webapp/target/webapp-0.0.1-SNAPSHOT.jar

# Terminal 2: Start frontend
cd frontend/src/main/frontend
npm install
ng serve --port 4201
```

### Complete Startup Script
```bash
scripts/start-all.sh  # Starts everything with logging to backend.log and frontend.log
```

### Access Points
- Frontend UI: http://localhost:4201
- Backend API: http://localhost:8082
- Database: localhost:25600 (commander_db)

## Important Files Reference
- **README.md**: Comprehensive feature documentation and user guide
- **Todos_endpoints_for_AI.txt**: Detailed AI implementation task breakdown
- **pom.xml**: Maven parent POM with module definitions
- **frontend/src/main/frontend/package.json**: Frontend dependencies
- **scripts/**: Startup, build, and utility scripts

## Security Notes
⚠️ **This is a local-use development application**
- Public AI routes are intentionally unauthenticated (assumes trusted local network)
- API keys currently stored in clear text (hardening planned in T04)
- Admin requires session authentication with password from config
- Do NOT expose to untrusted networks without security review

## When Working on This Project

1. **Always check the existing patterns** before introducing new approaches
2. **Run tests** after making changes, especially integration tests
3. **Update documentation** when adding features or changing APIs
4. **Follow the module structure** - backend for domain logic, webapp for runtime
5. **Use Liquibase** for all schema changes, never manual SQL
6. **Test frontend compilation** with the provided script before committing
7. **Respect the AI authorization model** - don't bypass lease-based access controls
8. **Verify backend endpoints exist for all frontend API calls** - A common failure mode is having a service method implemented but forgetting to expose it via a `@DeleteMapping` or other controller annotation (e.g., queue deletion was broken because the endpoint was missing despite `queue.deleteAll()` existing in the service layer)
9. **Track implementation progress in `docs/TODO_Tasks.md` on every task** - Check off verified finished work and add subtasks when only part of a larger item is complete. Leave unfinished work unchecked.

## Useful Commands
```bash
# Build backend only
mvn -pl backend clean compile

# Build webapp with dependencies
mvn -pl webapp -am -DskipTests package

# Run tests
mvn test

# Frontend development server
cd frontend/src/main/frontend && ng serve --port 4201

# Check Angular compilation feedback
cat frontend/src/main/frontend/angular-serve-feedback.txt
```

---
*Last updated: 2026-12-08*
*This file provides context for AI assistants working on this codebase.*