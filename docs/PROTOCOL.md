# Protocol Contract — v3.0 target: Hermes API server

**Status (2026-12-12):** v3.0 moves Dialup to the documented Hermes API server (default port 8642, bearer auth `Authorization: Bearer <API_SERVER_KEY>`). See [API Server docs](https://hermesagent.com/docs/user-guide/features/api-server) and [IDEA.md](../IDEA.md) section 5. The observed Desktop WebSocket contract further down is **legacy** (pinned 2026-08-18) and kept only to explain the B1-B6 code.

## Target endpoints

| Method | Path | Use |
|---|---|---|
| GET | `/health` | Liveness |
| GET | `/v1/capabilities` | Feature detection (`session_*`, `run_approval`, tool progress) |
| GET / POST | `/api/sessions` | List (paginated) / create sessions |
| GET / PATCH / DELETE | `/api/sessions/{id}` | Read, rename, delete |
| GET | `/api/sessions/{id}/messages` | History |
| POST | `/api/sessions/{id}/chat/stream` | SSE turn: `assistant.delta`, `assistant.commentary`, `tool.started`, `tool.completed`, `tool.failed`, terminal `run.completed` / `run.failed` / `run.cancelled` |
| POST | `/v1/runs` | Start a run (`session_id` optional; `Idempotency-Key` recommended) |
| GET | `/v1/runs/{id}`, `/v1/runs/{id}/events` | Run status (incl. `pending_controls`) and SSE events incl. `approval.request` |
| POST | `/v1/runs/{id}/approval`, `/clarify`, `/stop` | Resolve approval (`request_id`, `execution_generation`, `choice`), answer clarification, stop |
| POST | `/v1/chat/completions`, `/v1/responses` | Standard OpenAI formats; portable fallback |

Notes:
- API sessions cannot attach to sessions owned by CLI, Desktop or messaging surfaces (HTTP 409 `permission_denied`).
- SSE streams emit `: keepalive` comments every 10 s; parsers must skip them.
- Optional: community `hermes-mobile-adapter` WebSocket plugin; not the default.

## To confirm against a live server (record results here)

- [ ] Tool-card detail available on `chat/stream` (argument and result previews).
- [ ] Whether approvals appear on `chat/stream`, or the Runs API is required.
- [ ] Re-attaching to a run's event stream after disconnect.
- [ ] Which sessions `GET /api/sessions` returns.
- [ ] Any speech-to-text endpoint (none documented).

---

# Legacy: Observed Desktop Protocol Contract (v2.0)


This document records the HTTP + WebSocket API contract observed from the Hermes Agent Desktop client. It is our single source of truth — if something changes, we update this doc first, then update our network layer.

> **Status: In Progress.** Baseline observation session Aug 18 2026; upstream pin `979ca57a5`.

---

## Authentication

### Token-Based Auth
The Android client connects to a Hermes instance on a trusted private network. The auth model is **token-based**:
```
X-Hermes-Session-Key: <session-token>  # HTTP header for session continuity
Authorization: Bearer <api-token>       # Optional; used by some endpoints)

### WebSocket Auth
The WebSocket connection URL includes a query token:
```
ws://<gateway-host>:<port>/api/ws?token=<session-ticket>
```
Single-use tickets are issued via the HTTP auth flow for OAuth-gated connections. For local private network connections, a session profile or key parameter works.

---

## WebSocket Connection

### Endpoint
```
ws://<gateway-host>:<port>/api/ws?token=<ticket>&profile=<name>
```

### JSON-RPC Protocol

The WS transport uses JSON-RPC 2.0. Every message has this envelope:

```json
{
  "id": "<unique-id>",
  "method": "<method-name>",
  "params": { ... }
}
```

### WebSocket Events (Server → Client)

These are streaming events pushed from the gateway to track agent execution:

| Event Name | Description |
|---|---|
| `gateway.ready` | Gateway connection established and ready. |
| `session.info` | Session metadata update. |
| `session.usage` | Token usage statistics (prompt/completion). |
| `message.start` | New agent message begins. |
| `message.delta` | Incremental text token/stream chunk. |
| `message.interim` | Intermediate/thinking fragment. |
| `message.complete` | Agent message finished. |
| `thinking.delta` | Reasoning/thinking process update. |
| `reasoning.available` | Reasoning model output ready. |
| `status.update` | Connection/status change notification. |
| `tool.start` | Tool invocation started. |
| `tool.progress` | Tool execution progress update. |
| `tool.complete` | Tool invocation finished with result. |
| `tool.generating` | Tool output streaming (e.g., file write). |

### JSON-RPC Commands (Client → Server)

Observed command handlers in GatewayRunner._commands dict (~L15760-L15829 of run.py):

```python
# Agent interaction
"prompt":           "_handle_prompt_command",       # Submit user message
"goal":             "_busy_goal_command",           # Set/update session goal
"model":            "_handle_model_command",        # Switch model for session
"profile_set":      "_handle_profile_command",      # Set active profile

# Session management
"session.list_all": "_handle_session_list_command", # List all sessions
"session.switch":   "_handle_session_switch",       # Switch to session by ID
"session.create":   "_create_session_command",      # Create new session
"session.delete":   "_delete_session_command",      # Delete/archive session

# Memory & context
"memory":           "_handle_memory_command",        # Read/write persistent memory
"context_push":     "_handle_context_push",          # Inject user context
"reset":            "_handle_reset_command",         # Reset conversation

# UI/UX controls
"verbose":          "_handle_verbose_command",       # Toggle verbose tool output
"yolo":             "_handle_yolo_command",          # YOLO mode toggle
"heartbeat":        "_handle_heartbeat_command",     # Keep-alive ping
"footer":           "_handle_footer_command",        # Footer/config display

# System info
"help":             "_handle_help_command",         # Available commands list
"commands":         "_handle_commands_command",      # List all RPC methods
"capabilities":     "_handle_capabilities_command",  # Supported capabilities
```

---

## HTTP REST Endpoints

Observed from `api_server.py` route definitions:

### OpenAI-Compatible API (`/v1/`)

| Method | Path | Description |
|--------|------|-------------|
| POST   | `/v1/chat/completions` | Chat completions (OpenAI format) |
| GET    | `/v1/capabilities` | Available models & capabilities |
| DELETE | `/v1/responses/{response_id}` | Delete response record |

### Hermes Gateway API (`/api/`)

| Method | Path | Description |
|--------|------|-------------|
| GET    | `/api/status` | Health/liveness check |
| POST   | `/api/sessions` | Create new session |
| GET    | `/api/sessions` | List all sessions |
| DELETE | `/api/sessions/{session_id}` | Delete/archive session |
| GET, POST | `/v1/models` | Available models |
| GET    | `/api/sessions/{session_id}/messages` | Fetch messages for a session |

### Auth Endpoints (Observed in `apps/shared/src/websocket-url.ts`)

| Path | Description |
|------|-------------|
| OAuth login flow | OAuth-gated gateways (requires server-side ticketing) |
| Token auth | Bearer token or API key in HTTP header |

---

## Observing Protocol Changes

When upstream Hermes Agent updates:
1. Compare observed API responses against this document.
2. `../scripts/check-compat.sh` will fail on schema mismatches.
3. Update this doc, then update `proto/` Kotlin types.
