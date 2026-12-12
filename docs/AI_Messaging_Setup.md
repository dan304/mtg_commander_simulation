# AI messaging setup

The administrator can send independent text prompts to AI-controlled seats. Ollama
receives only the prompt, not the game state or previous messages. Queue replies
are saved but are not delivered to an AI.

## Ollama and models

Install and start [Ollama](https://ollama.com), then pull a model, for example
`ollama pull qwen3:8b`. Verify the installed models with `ollama list`.

Configure the backend in `application.properties` or with Spring environment
variables:

```properties
app.ollama.url=http://localhost:11434
app.ollama.model=qwen3:8b
app.ollama.timeout-seconds=300
```

`app.ollama.model` is the default when a seat has no model assigned. Select an
installed model for each AI seat in Deck Assignment to override it. The timeout
is per generation request, and defaults to five minutes to allow four-minute
responses. Increase it for slower hardware; the connection timeout is at most
30 seconds. Ollama itself must have enough resources to serve the chosen models;
parallel requests can still be queued internally by Ollama.

## Sending and monitoring messages

1. Load a saved active game and configure at least two AI seats in Deck Assignment.
2. In Active Game Administration, select a seat and send a message.
3. The server persists a pending queue item and returns HTTP 202. This confirms
   acceptance, **not** successful model generation. The queue displays its status.
4. While the first request is pending, send a different message to another seat.
   The backend can process up to four generations concurrently; each response is
   associated with its own seat and queue item, regardless of completion order.
   Up to ten additional jobs can wait for a worker.
5. On completion, the item contains the model's response as a MOVE with no cards.
   Failures display a reason; the original prompt remains visible for resending.

The HTTP request does not hold a database transaction during generation. The
active game and AI seat are checked again before completion. If either is no
longer valid, the item fails instead of producing a move. Generation responses
over 10,000 characters are rejected, not truncated; prompts are limited to
4,000 characters. There are no automatic retries.

Jobs are held in memory while running. After an application restart, pending
items are marked failed so the administrator can explicitly resend them. This
recovery assumes a single application instance; do not run multiple instances
against the same database with this prototype.

If Ollama is offline, a model is missing, a timeout occurs, or a response is
invalid, inspect the failed queue item and server logs. If the worker queue is
full, the request is rejected and the draft is retained. Admin endpoints still
require an authenticated human session and CSRF token.

## Tests

Run the targeted backend tests with
`mvn -pl backend -Dtest=AiMessageServiceTest,OllamaClientIntegrationTest test`.
The queue integration tests additionally require a disposable PostgreSQL
database configured via `COMMANDER_TEST_DATABASE_URL`,
`COMMANDER_TEST_DATABASE_USER`, and `COMMANDER_TEST_DATABASE_PASSWORD`.

See [the orchestrator design](./AI_usage_and_orchestrator_design.md) for the
broader planned feature.
