# Protocol Contract — v3.1 target: Desktop/Webapp backend

**Status (2026-12-12):** For Desktop parity, v3.1 targets the backend that serves Hermes Desktop and the Webapp (default port 9120). The OpenAI-compatible API server (port 8642) is kept as a portable chat fallback. See [IDEA.md](../IDEA.md) section 5. Surfaces below are taken from upstream source on 2026-12-12 and are **not yet verified from a phone**.

## Surfaces

| Area | Surface |
|---|---|
| Chat, sessions, approvals, models, skills, tools, cron, profiles, projects | JSON-RPC over WebSocket `/api/ws`; upstream generates an OpenRPC contract at `apps/shared/src/gateway-contract.openrpc.json` |
| Files | `/api/fs/list`, `/api/fs/read-text`, `/api/fs/write-text`, `/api/fs/rename`, `/api/fs/stat`, `/api/fs/download`, `/api/files`, `/api/files/read`, `/api/files/upload`, `/api/files/mkdir`, `DELETE /api/files` |
| Terminal | WebSocket `/api/host-terminal`, ticket from `POST /api/webapp/socket-ticket?socket=host-terminal` |
| Git | `/api/git/status`, `/api/git/review/*`, `/api/git/branches`, `/api/git/worktrees`, `/api/git/file-diff` |
| Voice | `POST /api/audio/transcribe`, `POST /api/audio/speak` |
| Auth | Username/password sign-in or session token; one-use socket tickets |

## Portable chat fallback (API server, port 8642)

`POST /v1/chat/completions`, `POST /v1/responses`, `/api/sessions/*`, `/v1/runs/*`, bearer `API_SERVER_KEY`. Documented at [API Server docs](https://hermesagent.com/docs/user-guide/features/api-server). No file, terminal or Git surface; cannot attach to sessions owned by other surfaces.

## To confirm against a live backend (record results here)

- [ ] Native client sign-in and socket tickets for `/api/ws` and `/api/host-terminal`.
- [ ] Remote availability of the Desktop RPC methods, including approvals.
- [ ] `/api/fs/*` and `/api/git/*` with the same credentials.
- [ ] Opening and continuing Desktop/CLI sessions from the phone.
- [ ] Reconnect and replay after a network change.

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
