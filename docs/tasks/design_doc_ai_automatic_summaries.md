# Design Document
## Long-Term AI Conversation Memory and Automatic Summarization

### Purpose

The Commander AI administration panel currently allows human administrators to send messages to individual AI-controlled seats and receive responses.

Each message is processed independently. As a result, the AI has no awareness of earlier discussions, previously given strategic advice, or historical decisions.

This document proposes an extensible conversation memory system that enables individual AI players to maintain context over long periods while preventing prompt growth from becoming unmanageable.

The design introduces:

- Persistent per-player conversation history
- Automatic conversation summarization
- Long-term memory storage
- Context reconstruction during AI requests
- Conversation summary visualization in the browser UI

---

# Goals

The system should allow:

1. AI players to remember previous discussions.
2. Long-running strategic planning conversations.
3. Persistent memory across server restarts.
4. Efficient prompt sizes.
5. Automatic maintenance without user intervention.
6. Easy frontend access to existing summaries.

Example:

Turn 2:

Human:
"Player 2 is likely a combo deck."

Turn 5:

Human:
"Focus your attacks against Player 2."

Turn 13:

Human:
"What was our assessment of Player 2 again?"

The AI should be able to recall:

- Previous concerns about combo potential.
- Earlier strategic recommendations.
- Any previous observations that were summarized.

Without requiring the administrator to repeat all earlier information.

---

# Architectural Overview

For each AI-controlled seat:

Seat 2:
- Conversation History
- Long-Term Summary

Seat 3:
- Conversation History
- Long-Term Summary

Seat 4:
- Conversation History
- Long-Term Summary

Each AI player maintains an independent memory.

No information is shared between seats unless intentionally included by the administrator.

---

# New Database Entity

## AiConversationMessage

Stores complete conversational exchanges.

Fields:

- id
- gameSessionId
- seat
- role
- content
- createdAt

Role values:

- USER
- ASSISTANT
- SYSTEM

Example:

USER:
"Attack suggestions?"

ASSISTANT:
"Player 2 represents the largest threat."

---

# New Database Entity

## AiConversationSummary

Stores long-term memory.

Fields:

- id
- gameSessionId
- seat
- summaryText
- updatedAt
- summarizedMessageCount

The summary contains important historical knowledge but excludes conversational details that are no longer relevant.

Example:

Summary:

- Player 2 identified as combo threat.
- Repeated recommendation to preserve removal spells.
- Player 4 has low board presence.
- Human administrator requested aggressive posture.

---

# Prompt Assembly

Every AI request should be built from three sections.

## Section 1: System Prompt

Defines overall behavior.

Example:

You are Player 3.

You are participating in an MTG Commander game.

Provide strategic advice.

Use existing memory where relevant.

---

## Section 2: Long-Term Summary

Loaded from AiConversationSummary.

Example:

Long-Term Memory:

- Player 2 considered combo threat.
- Board wipes recommended.
- Human prefers aggressive strategy.

---

## Section 3: Recent Conversation

Recent messages are loaded from history.

Example:

USER:
What should we attack?

ASSISTANT:
Player 2 remains the greatest threat.

USER:
Any alternative targets?

---

The final prompt remains relatively small while preserving historical understanding.

---

# Automatic Summarization

## Motivation

A conversation can continue for dozens or hundreds of messages.

Sending the entire history to Ollama on every request eventually becomes:

- Slow
- Expensive in context tokens
- More difficult for the model to reason about

Automatic summarization prevents unbounded growth.

---

# Summary Trigger

The system should continuously evaluate the conversation size.

Metrics can be:

- Character count
- Message count

Initial implementation:

Threshold = 8,000 characters, or 10 Messages

If accumulated history exceeds threshold:

Automatic summary generation is scheduled.

---

# Summary Generation Process

The system gathers:

Current summary

Plus

Older conversational messages

Then submits:

"Create an updated summary of this conversation.

Preserve:

- Strategic assessments
- Player evaluations
- Important conclusions
- Open questions
- Human preferences

Maximum length:
1000 characters."

The response becomes the new long-term summary.

---

# Conversation Pruning

After a successful summary update:

Keep:

- Long-Term Summary
- Most recent 20 conversation messages

Remove:

- Older already-summarized messages

This creates a rolling memory architecture.

---

# Background Processing

Summary generation should not delay normal AI responses.

When threshold is exceeded:

Schedule asynchronous summarization.

Recommended implementation:

AiSummaryWorker

Using the same asynchronous design pattern currently used by AiMessageWorker.

Benefits:

- No frontend delays
- No blocking requests
- Improved user experience

---

# Recovery Behaviour

If a summarization operation fails:

Existing summary remains unchanged.

A warning should be logged.

Conversation history remains intact.

A future summary attempt can be triggered automatically.

No user intervention should be required.

---

# Frontend Requirements

## Summary Visibility

Users should be able to inspect AI memory directly.

A dedicated Summary Panel should be added to the AI administration interface.

The panel should be visually separated from the normal conversation feed.

---

# Summary Selection

In  Active Game Administration, in the section for "Saved active game" , in a new subsection below the refresh game information button, 
add a new dropdown and a text area which can be altered, as well as a button to save the content of the summary, and a button "generate new summary" 

The dropdown serves as a player selector for all non-human players.

Example:

[ Player 2 ▼ ]

Options:

- Player 2
- Player 3
- Player 4

Selecting a player loads the corresponding summary.

---

# Collapsible Interface

The summary section should support expansion and collapse.

Default:

Collapsed

Controls:

▶ Show Summary
▼ Hide Summary

This prevents memory information from consuming excessive vertical space.

---

# Summary Display

The summary should appear inside a dedicated card.

Example:

Commander AI Summary
(Player 3)

- Player 2 identified as combo threat.
- Board wipe recommended.
- Aggressive strategy requested.

Last Updated:
Turn 14

---

# Visual Design

The summary area should use a light golden highlight.

Purpose:

Differentiate historical memory from live conversation messages.

Suggested CSS:

background-color: #fff8d6;
border: 1px solid #e4d18c;
border-radius: 8px;
padding: 12px;

Additional styling:

box-shadow: 0 1px 3px rgba(0,0,0,0.08);

This creates a "strategic notebook" appearance while remaining readable.

---
