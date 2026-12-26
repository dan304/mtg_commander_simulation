# AI messaging setup

The administrator can send text prompts to AI-controlled seats. Ollama receives
the current game context, seat-specific information, conversation history and
summary. Generated responses appear in the same text thread. Decisions and
action/access records still use their legacy workflows.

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

1. Load a saved active game and configure an AI seat in Deck Assignment.
2. In Active Game Administration, select a seat and send a message or reply.
3. The server persists the message and returns HTTP 201. This confirms
   acceptance, **not** successful model generation. The thread displays its AI response status.
4. If another AI seat is configured, send it a message while the first is pending.
   The backend can process up to four generations concurrently; each response is
   associated with its own seat and parent message, regardless of completion order.
   Up to ten additional jobs can wait for a worker.
5. On completion, the response is stored as a child of the prompt. Supported
   structured actions still use the existing action/access handlers. Failures
   display a reason and a retry button on the original message.

The HTTP request does not hold a database transaction during generation. The
active game and AI seat are checked again before completion. If either is no
longer valid, the message fails instead of producing a reply. Prompts and
persisted text replies are limited to 4,000 characters. There are no automatic retries.

Jobs are held in memory while running. After an application restart, pending
messages are marked failed so the administrator can explicitly retry them. A
save copied while a response is pending marks the copied delivery failed rather
than transferring the in-flight job. Recovery assumes a single application
instance; do not run multiple instances against the same database with this prototype.

If Ollama is offline, a model is missing, a timeout occurs, or a response is
invalid, inspect the failed message and server logs. If the worker queue is
full, the saved message is marked failed and can be retried. Admin endpoints still
require an authenticated human session and CSRF token.

## Tests

Run the targeted backend tests with
`mvn -pl backend -Dtest=AiMessageServiceTest,OllamaClientIntegrationTest test`.
The queue integration tests additionally require a disposable PostgreSQL
database configured via `COMMANDER_TEST_DATABASE_URL`,
`COMMANDER_TEST_DATABASE_USER`, and `COMMANDER_TEST_DATABASE_PASSWORD`.

See [the orchestrator design](../tasks/AI_usage_and_orchestrator_design.md) for the
broader planned feature.
