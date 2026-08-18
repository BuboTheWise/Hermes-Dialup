# Observed Protocol Contract

This document records the HTTP + WebSocket API contract observed from the Hermes Agent Desktop client. It is our single source of truth — if something changes, we update this doc first, then update our network layer.

> **Status: In Progress.** Baseline observation session Aug 18 2026; upstream pin `979ca57a5`.

---

## Authentication

### Token-Based Auth
The Android client connects to a Hermes instance behind Tailscale (trusted network). The auth model is **token-based**:
```
X-Hermes-Session-Key: <session-token>  # HTTP header for session continuity
Authorization: Bearer <api-token>       # Optional; used by some endpoints)

### WebSocket Auth
The WebSocket connection URL includes a query token:
```
ws://<gateway-host>:<port>/api/ws?token=<session-ticket>
```
Single-use tickets are issued via the HTTP auth flow for OAuth-gated connections. For Tailscale (local) connections, a session profile or key parameter works.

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
