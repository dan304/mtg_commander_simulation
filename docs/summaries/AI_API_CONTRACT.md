# AI API contract and visibility matrix (T01)

Prefixes: `/api/ai/v1` (AI players: public reads and `X-Api-Key` reads), `/api/admin` (humans only: session + CSRF),
`/availableAttackers/{playerId}` (public).

Visibility classes: PUBLIC (any caller), OWN_PRIVATE (valid seat `X-Api-Key`, own seat only),
LEASED_HIDDEN (another seat's hidden information; only through an active, game-scoped lease approved by a human).

| Information | Class | Notes |
| --- | --- | --- |
| Battlefield, graveyard, exile, command zone, stack, life, counters, turn/phase | PUBLIC | face-down cards are redacted |
| Card counts of hand and library | PUBLIC | counts only |
| `/availableAttackers/{playerId}` | PUBLIC | untapped, not summoning sick, no Stun counter |
| Own hand, own foretold cards (`/me/*`) | OWN_PRIVATE | `X-Api-Key` must match the seat |
| Opponent hand, library order/contents | LEASED_HIDDEN | needs a lease (`AccessScope`: HAND_VIEW, LIBRARY_TOP_N, LIBRARY_SEARCH, ...) |
| Actions on another seat's cards (DRAW, DISCARD, SCRY, SURVEIL, SEARCH_AND_MOVE) | LEASED_HIDDEN | each use is spent atomically |
| Seat management, API keys, approvals | HUMAN | `/api/admin/**`, session cookie + `X-XSRF-TOKEN` |

Status codes: 401 missing/invalid credential, 403 valid credential without the needed lease or CSRF token,
404 unknown or foreign record (no existence leak), 409 invalid state transition, 400 invalid input.

Access records (T05): `access_requests` (PENDING, APPROVED, DENIED, CANCELLED, EXPIRED), `access_leases`
(ACTIVE, REVOKED, EXPIRED, EXHAUSTED; bounded amount, uses and TTL), `access_audit_events`. Audit rows never store
revealed card contents. Not modeled yet: HTTP routes for requests/decisions/leases (T13-T15), scheduled expiry,
API key hashing and rotation (T04).
