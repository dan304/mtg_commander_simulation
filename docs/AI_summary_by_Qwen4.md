# MTG Commander Simulator Project Summary

## Project Overview

The MTG Commander Simulator is a Java-based web application built with Spring Boot that provides a digital platform for playing Magic: The Gathering Commander games. The project consists of a backend API service and a frontend UI, allowing players to manage game sessions, decks, and game states.

## Current Architecture

### Backend (Spring Boot)
- **Core Services**: The backend is organized around several key services including `PlayerService`, `GameStateService`, `AiGameInformationService`, and various repository classes for data persistence.
- **Data Models**: Core entities include `Card`, `GameSession`, `PlayerGameState`, `PlayerSeat`, `DeckCard`, `ManaCost`, and `Colour`.
- **API Endpoints**: The application exposes REST endpoints for game management, deck assignment, player seating, and AI-related operations.
- **Database**: Uses JPA with Hibernate for data persistence, with entities mapped to database tables.

### Frontend (Angular)
- **UI Components**: The frontend is built using Angular with modular components for different game features like card previews, game sessions, and database overview.
- **Services**: Includes services for API communication such as `GameStateApiService`, `PreparedDeckApiService`, and `AdminApiService`.
- **Data Models**: TypeScript classes representing entities like `Card`, `ManaCost`, `GameSession`, and various DTOs.

## Current Capabilities

### Game Management
- Multiplayer game sessions with up to 4 players
- Card management including deck building, hand management, battlefield tracking, graveyard management
- Commander format support with specific rules for commander damage tracking
- Mana cost calculations and tracking
- Life point management
- Turn-based gameplay with phases (Upkeep, Draw, Main, Combat, End)

### AI Integration
- Several AI-related endpoints including:
  - `AiVisibilityController` - Controls AI visibility grants
  - `AiMulliganController` - Manages AI mulligan decisions
  - `AiMemoryController` - Handles AI memory management
  - `AiLeaseController` - Manages AI access leases
  - `AiGameController` - Core AI game functionality
  - `AiAccessRequestController` - Handles AI access requests
- AI-related services such as `AiVisibilityService`, `AiMulliganService`, `AiMemoryService`, and `AiLeaseService`
- Integration with game state through `AiGameInformationService`

### Data Management
- Card database with comprehensive card information including mana costs, types, colors, and text
- Deck management system with preparation of decks for games
- Import functionality for cards from external sources (Scryfall)
- Statistics tracking for imports and game sessions

## Key Components for AI Orchestrator

Based on the existing codebase, the following components are relevant for AI orchestrator development:

### Existing AI Infrastructure
1. **Access Management**: `AiVisibilityGrant`, `AiLease`, `AccessRequest` models with associated services and repositories
2. **Game State Information**: `AiGameInformationService` provides detailed game state access
3. **API Endpoints**: Multiple endpoints for AI interaction including visibility, memory, mulligan, etc.
4. **Player Management**: Services for player seat assignment and game state management

### Current Data Models Relevant to AI
- `Card`: Represents individual Magic cards with properties like type, color, mana cost, text
- `GameSession`: Contains game session information including turn number, current phase, active players
- `PlayerGameState`: Tracks individual player states including hand, battlefield, graveyard, etc.
- `ManaCost`: Manages mana costs for cards and game actions
- `Colour`: Enum representing card colors (white, blue, black, red, green)

## Outstanding Todos for Orchestrator Addition

### 1. Backend API Endpoint Development
- Create new endpoints for AI orchestrator communication:
  - Authentication and authorization endpoints for AI agents
  - Game state query endpoints with more granular access control
  - Decision-making endpoint for AI actions
  - Memory and visibility management endpoints
  - Resource allocation and tracking endpoints

### 2. Enhanced Data Access Layer
- Implement new repository methods for AI-specific queries
- Add indexing or caching strategies for frequently accessed game data
- Develop specialized DTOs for AI consumption

### 3. Security and Access Control
- Establish secure communication channels for AI agents
- Implement fine-grained access control for different AI functionalities
- Design proper authentication mechanisms for AI entities

### 4. Integration Points
- Connect existing game logic with new orchestrator components
- Ensure compatibility with current game state management
- Implement proper error handling and logging for AI operations

### 5. Testing Framework
- Create test cases for AI orchestrator functionality
- Develop integration tests for AI interactions with game state
- Implement mock services for testing without full game environment

## Technical Considerations

### Current Technology Stack
- Java 17+ with Spring Boot 3.x
- PostgreSQL database (inferred from JPA entities)
- Angular 15+ frontend framework
- RESTful API design principles

### Scalability Aspects
- The current system is designed for multiplayer games but could be extended to support AI orchestration
- Database queries and access patterns need optimization for AI decision-making workflows
- Current session management can be leveraged for AI agent state tracking

### Data Consistency
- The system uses JPA with versioning (optimistic locking) which will be important for maintaining consistency when AI agents make concurrent changes
- Game state updates are atomic through the existing transaction management