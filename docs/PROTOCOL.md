# Protocol Contract — v3.3 target: Hermes 1.x gateway (Desktop/Webapp backend) plus the Kanban plugin API

**Status (2026-12-12):** Pinned to Hermes Agent **v1.0.2**, commit `750c82d8c6ea29fe0d431cd71d4baef86692eb64`. Everything below is taken from upstream source and docs at that pin and is **not yet verified from a phone**. The legacy v2.0 contract further down describes the pre-1.0 protocol and is superseded wherever it differs; B1–B6 code still follows it. See [IDEA.md](../IDEA.md) section 5.

## Surfaces

| Area | Surface |
|---|---|
| Chat, sessions, approvals, models, skills, tools, cron, profiles, projects, groups, inbox | JSON-RPC over WebSocket `/api/ws`, subprotocol `hermes-gateway-v1`, one-use ticket. Contract: [gateway-contract.openrpc.json](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/apps/shared/src/gateway-contract.openrpc.json) (OpenRPC 1.3.2, `info.version` "1", 268 methods, 20 server-request types, 80 notification types) |
| Files | `/api/fs/list`, `/api/fs/read-text`, `/api/fs/write-text`, `/api/fs/rename`, `/api/fs/stat`, `/api/fs/download`, `/api/files`, `/api/files/read`, `/api/files/upload`, `/api/files/mkdir`, `DELETE /api/files` |
| Terminal | WebSocket `/api/host-terminal`, ticket from `POST /api/webapp/socket-ticket?socket=host-terminal` |
| Git | `/api/git/status`, `/api/git/review/*`, `/api/git/branches`, `/api/git/worktrees`, `/api/git/file-diff` |
| Voice | `POST /api/audio/transcribe`, `POST /api/audio/speak` |
| Kanban | HTTP `/api/plugins/kanban/*` and WebSocket `/api/plugins/kanban/events`, a bundled plugin API outside the gateway socket. Full route table, shapes, auth and fallbacks: [IDEA.md](../IDEA.md) section 11 |
| Plugin availability | `GET /api/dashboard/plugins` (entries carry `name`, `version`, `has_api`) |
| Health and auth discovery | `GET /api/status` (reports `auth_required`, `auth_providers`), `GET /api/auth/providers`, `GET /api/auth/me` |
| Default port | 9120 (gateway-hosted Webapp). Port 9119 (`hermes serve` / dashboard) is deprecated. |

## Authentication (native client)

Source: [routes.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/dashboard_auth/routes.py), [native_flow.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/dashboard_auth/native_flow.py), [webapp_sign_in.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/webapp_sign_in.py).

| Step | Request | Result |
|---|---|---|
| 1 | `GET /auth/native/authorize?code_challenge=<S256>&code_challenge_method=S256&redirect_uri=http://127.0.0.1:<port>/<path>&state=<s>[&provider=<name>]` | Redirect to `/login` (password providers) or the identity provider. `redirect_uri` must be a canonical loopback IP URL (no `localhost`). |
| 2 | User signs in (`POST /auth/password-login` from the form) | Redirect to the loopback URI with `code` (120 s, single use) and `state` |
| 3 | `POST /auth/native/token {code, code_verifier}` | `{access_token, refresh_token, token_type: "Bearer", expires_at, provider, user_id}`, no cookie |
| 4 | `POST /auth/native/refresh {refresh_token, provider?}` | New token set; 401 `session_expired` means sign in again |
| 5 | `POST /api/auth/ws-ticket` (bearer) | `{ticket, ttl_seconds: 30}`, single use; open `/api/ws?ticket=<ticket>` with a fresh one on every reconnect |

Other accepted credentials on a gated Webapp: the deployment session token (`HERMES_DASHBOARD_SESSION_TOKEN`) as bearer, which has no refresh. Tokens from a browser login do not work alone as bearers.

## Socket handshake and rules

1. Connect with the ticket and offer subprotocol `hermes-gateway-v1`. Receive `gateway.ready` (carries skin data and handshake capabilities such as `resumed_handshake`).
2. Send `client.capabilities {server_requests: true}` only if the app can answer server-to-client requests (`approval`, `clarify`, `sudo`, `secret`). Do not claim the desktop-bridge requests (`preview.*`, `window.read`, `device.*`, `terminal.read`, `display.*`, `theme.*`, `vault.*`).
3. Call `runtime.describe` (instance, profile, `capabilities`, `session_create` sources and parameters) before `session.create`.
4. On a reconnect, if `resumed_handshake` is advertised, the first frame is `client.hello {capabilities, watermarks, session_epochs, session_profiles}`; the reply carries each session's replay window and all open requests. A backend without it answers `-32601`; fall back to `session.resume` / `session.events.since` on the same socket.
5. Core calls: `session.list` (picker mode, `cursor` paging), `session.create`, `session.resume`, `session.transcript`, `prompt.submit` (with `prompt.receipt`), `prompt.cancel`, `session.interrupt`, `session.steer`, `approval.respond`, `clarify.respond`, `session.mutate`.
6. `-32601` means "not available here"; hide the feature. Some legacy methods answer only for a full interactive grant.
7. Rewind, edit and regenerate are `prompt.submit` with `truncate_before_row_id` (preferred) or `truncate_before_user_ordinal` plus `confirm_truncate`; see the [programmatic-integration docs](https://hermesagent.com/docs/developer-guide/programmatic-integration).

## Portable chat fallback (API server, port 8642)

`POST /v1/chat/completions`, `POST /v1/responses`, `/api/sessions/*`, `/v1/runs/*`, bearer `API_SERVER_KEY`. Documented at [API Server docs](https://hermesagent.com/docs/user-guide/features/api-server). No file, terminal or Git surface; cannot attach to sessions owned by other surfaces.

## To confirm against a live backend (record results here)

- [ ] Native sign-in (steps 1–5) with username/password over the private network.
- [ ] Whether the ticket carries the full interactive grant or only canonical session methods.
- [ ] Whether `/api/fs/*`, `/api/git/*`, `/api/audio/*` accept the native bearer, and which ticket route `/api/host-terminal` accepts for it.
- [ ] How rename, archive, delete, pin and branch map onto `session.mutate`.
- [ ] Opening and continuing Desktop/CLI sessions from the phone.
- [ ] Reconnect and replay (`client.hello`) after a network change.
- [ ] Kanban: bearer on `/api/plugins/kanban/*`; `/events` with a `socket=plugin` ticket (subprotocols `hermes-plugin-v1, hermes-plugin-ticket.<t>`) and with `?token=`; `GET /api/dashboard/plugins` lists `kanban` with `has_api: true`; `GET /workflow` shape; `GET /board` cost on a large board; whether the router publishes an OpenAPI document. Full list: IDEA.md 11.11.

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
