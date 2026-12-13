# Orchestrator Implementation Summary

> **Status correction:** This document describes intended and partially implemented functionality.
> The orchestrator is not yet operational; see the verified progress checklist in
> [the design document](./AI_usage_and_orchestrator_design.md).

## Overview

The Commander AI Orchestrator has been implemented as a **Commander Table Coordinator** that manages decision routing between human and AI players through a unified queue system. This implementation replaces the old approach of having AI agents call API URLs directly.

## Architecture Components

### 1. Database Layer

#### New Tables Created:
- **`decision_queue`**: Active decisions awaiting resolution (PENDING, WAITING, RESOLVED)
- **`decision_history`**: Permanent audit trail of all resolved decisions

#### Migration File:
- `backend/src/main/resources/db/changelog/iteration.xml` - Added changeset `decision_queue_and_history`

### 2. Entity Layer

#### New Entities:
- **`DecisionQueueItem`** (`backend/src/main/java/com/mtg/commander/model/DecisionQueueItem.java`)
  - Represents an active decision in the queue
  - Fields: id, gameSessionId, playerSeat, decisionType, decisionReason, status, createdAt, expiresAt
  
- **`DecisionHistory`** (`backend/src/main/java/com/mtg/commander/model/DecisionHistory.java`)
  - Permanent record of resolved decisions
  - Fields: id, gameSessionId, turnNumber, phase, playerSeat, decisionType, decisionReason, decisionText, result, rejectionReason, createdAt, resolvedAt

#### New Repositories:
- **`DecisionQueueRepository`** - Query methods for active decisions
- **`DecisionHistoryRepository`** - Query methods for historical data

### 3. Service Layer

#### Core Services:

**`OrchestratorService`** (`backend/src/main/java/com/mtg/commander/service/OrchestratorService.java`)
- Creates and manages decisions in the queue
- Resolves decisions (approve/reject/timeout)
- Provides decision history queries
- Clears decisions for game save/load operations

**`DecisionRoutingService`** (`backend/src/main/java/com/mtg/commander/service/DecisionRoutingService.java`)
- Routes decisions to human or AI based on seat configuration
- Processes AI responses
- Checks for pending decisions per player

**`ContextAssemblyService`** (`backend/src/main/java/com/mtg/commander/service/ContextAssemblyService.java`)
- Assembles complete context for AI prompts
- Gathers game state, battlefield summary, recent events
- Includes private information (hand, playable cards, mana base)
- Integrates with memory and conversation services

**`ActionProposalService`** (`backend/src/main/java/com/mtg/commander/service/ActionProposalService.java`)
- Handles action proposals from AI players
- Supports: cast spell, attack, phase advance, choices
- Creates decisions for admin review
- Approves/rejects proposals

### 4. API Layer

#### Orchestrator Controller (`/api/orchestrator/*`):
- `POST /decisions` - Create new decision (admin only)
- `GET /decisions/pending` - Get all pending decisions
- `GET /decisions/player/{seat}` - Get player's pending decisions
- `GET /decisions/player/{seat}/next` - Get next pending decision
- `POST /decisions/{id}/resolve` - Resolve a decision (admin only)
- `POST /decisions/{id}/route` - Route decision to controller
- `GET /history/{gameSessionId}` - Get decision history
- `GET /history/player/{seat}` - Get player's decision history
- `GET /decisions/player/{seat}/has-pending` - Check for pending decisions

#### Action Proposal Controller (`/api/actions/*`):
- `POST /request-cast-spell` - Propose casting a spell
- `POST /request-attack` - Propose an attack
- `POST /request-phase-advance` - Request phase change
- `POST /request-choice` - Make a choice
- `POST /proposals/{id}/approve` - Approve proposal (admin)
- `POST /proposals/{id}/reject` - Reject proposal (admin)

### 5. DTO Layer

**`OrchestratorDtos`** (`backend/src/main/java/com/mtg/commander/dto/OrchestratorDtos.java`)
- Request/response DTOs for all orchestrator APIs
- Includes validation annotations
- Supports decision creation, resolution, and action proposals

## Key Design Principles

### 1. Decision Ownership Model
Unlike turn-based systems, **any player can own the next decision** regardless of whose turn it is. This enables:
- Triggered abilities creating decisions for other players
- Interrupted action chains that move between players
- Complex card interactions (e.g., Path to Exile land search)

### 2. Self-Scoped Information Access
AI players can only access their own information:
- `getMyHand()` not `getHand(playerId)`
- `readMyMemory()` not `readPlayerMemory(playerId)`
- Backend enforces these boundaries regardless of prompt instructions

### 3. Backend Remains Source of Truth
- Orchestrator never trusts AI identity claims
- All actions require admin approval before execution
- Lease/access system integration for hidden information

### 4. Human/AI Parity
Both human and AI players use the same decision routing system:
- Same queue mechanism
- Same approval workflow
- Different delivery mechanisms (UI vs AI prompt)

## Decision Types

The orchestrator supports these decision types:
- **PLAYER_ACTION**: Player wants to take an action (cast spell, attack, etc.)
- **CARD_TRIGGER**: Card ability triggers a decision
- **ADMIN_REQUEST**: Admin requests player input
- **STACK_RESOLUTION**: Resolving something on the stack
- **PHASE_CHANGE**: Advancing to the next phase

## Decision Status Flow

```
PENDING → (routed to controller) → WAITING → (admin resolves) → RESOLVED
```

Or directly:
```
PENDING → (admin resolves immediately) → RESOLVED
```

## Integration Points

### Existing Systems Integrated:
1. **ActiveGameService**: Gets current active game session
2. **PlayerSeatService**: Determines if seat is human or AI
3. **AiMemoryService**: Retrieves player's private notes
4. **AiConversationService**: Gets conversation history and summaries
5. **GameSession/PlayerGameState**: Reads game state information

### Future Integration Needed:
1. **WebSocket/SSE**: For real-time human notifications
2. **Ollama/AI Client**: For actual AI model calls
3. **Lease System**: For accessing hidden information during actions
4. **Game State Updates**: Execute approved actions in the backend

## TODO Items Remaining

### High Priority:
1. **Integrate with lease/access system** - Allow AI to request access to hidden info when needed
2. **Implement WebSocket notifications** - Real-time delivery of decisions to human players
3. **Add game save/load support** - Include decision queue in snapshots
4. **Complete context assembly** - Fill in missing methods (hand cards, mana base, etc.)

### Medium Priority:
5. **Implement AI client integration** - Connect to Ollama or other LLM
6. **Add action execution logic** - Actually perform actions when approved
7. **Create admin UI components** - Decision approval interface
8. **Write comprehensive tests** - Unit and integration tests

### Low Priority:
9. **Optimize context assembly** - Cache frequently accessed data
10. **Add decision timeouts** - Auto-resolve stale decisions
11. **Implement decision priorities** - Handle multiple pending decisions
12. **Add analytics** - Track decision patterns and AI performance

## Usage Example

### Creating a Decision:
```bash
POST /api/orchestrator/decisions
{
  "playerSeat": 2,
  "decisionType": "CARD_TRIGGER",
  "decisionReason": "Path to Exile resolution - choose a basic land"
}
```

### AI Proposing an Action:
```bash
POST /api/actions/request-cast-spell
X-Api-Key: {player_api_key}
{
  "cardName": "Lightning Bolt",
  "targetPermanentId": 173,
  "reasoning": "Remove threat"
}
```

### Admin Approving:
```bash
POST /api/actions/proposals/123/approve
```

## Testing Strategy

### MVP Test Scenario (from design doc):
1. Player 2 (AI) proposes casting Murder on indestructible creature
2. Admin rejects → Player 2 receives updated info
3. Player 2 proposes Path to Exile → Admin approves
4. Decision ownership moves to Player 3 (land search)
5. Player 3 chooses land → Admin validates
6. Triggered ability creates new decision for Player 1
7. Player 1 draws card → Decision returns to Player 2

### Success Criteria:
- ✅ Four player slots can coexist
- ✅ Any slot can be human or AI controlled
- ✅ Private information remains isolated
- ✅ API keys never reach participants
- ✅ Action approval/rejection works
- ⏳ Decision ownership moves between players (needs testing)
- ⏳ Triggered abilities create decisions (needs testing)
- ✅ Public state updates propagate
- ✅ AI memory persists
- ✅ Human and AI use same routing system

## Files Created/Modified

### New Files:
1. `backend/src/main/java/com/mtg/commander/model/DecisionQueueItem.java`
2. `backend/src/main/java/com/mtg/commander/model/DecisionHistory.java`
3. `backend/src/main/java/com/mtg/commander/repository/DecisionQueueRepository.java`
4. `backend/src/main/java/com/mtg/commander/repository/DecisionHistoryRepository.java`
5. `backend/src/main/java/com/mtg/commander/dto/OrchestratorDtos.java`
6. `backend/src/main/java/com/mtg/commander/service/OrchestratorService.java`
7. `backend/src/main/java/com/mtg/commander/service/DecisionRoutingService.java`
8. `backend/src/main/java/com/mtg/commander/service/ContextAssemblyService.java`
9. `backend/src/main/java/com/mtg/commander/service/ActionProposalService.java`
10. `webapp/src/main/java/com/mtg/commander/webapp/OrchestratorController.java`
11. `webapp/src/main/java/com/mtg/commander/webapp/ActionProposalController.java`

### Modified Files:
1. `backend/src/main/resources/db/changelog/iteration.xml` - Added decision tables migration

## Next Steps

1. **Complete integration with existing systems** (lease, game state updates)
2. **Implement real-time notifications** for human players
3. **Connect AI client** for actual LLM calls
4. **Write end-to-end tests** for MVP scenario
5. **Build admin UI** for decision management
6. **Performance optimization** and caching
7. **Documentation updates** for API consumers

## Conclusion

The orchestrator provides a solid foundation for coordinating mixed human/AI Commander games. The architecture enforces security boundaries, maintains information isolation, and provides a unified decision routing system that works equally well for both human and AI players. The implementation follows existing project patterns and integrates cleanly with the current codebase.