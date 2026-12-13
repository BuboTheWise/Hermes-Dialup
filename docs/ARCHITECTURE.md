> **v3.3 (2026-12-12):** adds the Kanban board (IDEA.md section 11). Planned packages when development resumes: `data/plugins/` (`PluginApi`, the plugin-list probe, ticketed plugin sockets), `data/kanban/` (`KanbanRepository`, `HermesKanbanRestRepository`, tolerant DTOs, fixtures) and `ui/kanban/` (board picker, column pager, task details). Plugin screens are a compile-time registry, never loaded code.
>
> **v3.2 (2026-12-12):** The goal is parity with Hermes Desktop 1.x on Android (pinned to v1.0.2). The primary transport is the 1.x gateway-hosted Webapp backend (WebSocket JSON-RPC `/api/ws`, subprotocol `hermes-gateway-v1`, native bearer sign-in, port 9120), plus its file, Git and host-terminal routes. The diagrams below describe the pre-1.0 B1–B6 shape. The OpenAI-compatible API server is a portable chat fallback. See [PROTOCOL.md](PROTOCOL.md) and [IDEA.md](../IDEA.md) section 5. There are no push features.

# High-Level Architecture — Track B (Native Android)

## System Overview

```
┌───────────────┐                          ┌──────────────────┐
│  Hermes Phone │◄──── HTTP/WS ──────►    │   Hermes Gateway  │
│  (Android)    │                          │   (Python/aiohttp)│
└───────────────┘
     │                                        │
     │ WebSocket (JSON-RPC)                   │ Local LLM + tools
     │ Agent events stream                    │ via agent profile/process run/prompt-submit
```

### Communication Paths

| Direction | Protocol | Use Case |
|-----------|----------|----------|
| Android → Gateway | HTTP REST | Session list, message history, auth, model info |
| Android → Gateway | WebSocket JSON-RPC | Chat input (submit prompt) |
| Gateway → Android | WebSocket events | Token streaming, tool calls, status updates |

### Why Option B (Native)? The agent runs the app directly — no WebView needed.

- **Offline-friendly**: Session state persisted in Room DB cache.
- **Battery efficiency**: No Chrome background process draining battery.
- **Performance**: Compose delivers smooth 60fps without WebView overhead.
- **Security-sensitive configs, tool outputs visible through native UI.
- **No browser sandbox limitations** — direct file browser access.

---

## Package Structure

```
app/
├── src/main/kotlin/com/hermesdialup/
│   ├── di/                    # Hilt modules
│   │   ├── NetworkModule.kt
│   │   ├── DatabaseModule.kt
│   │   └── RepositoryModule.kt
│   ├── data/
│   │   ├── model/             # Data classes (Session, Message, ToolCall)
│   │   ├── local/             # Room database & DAOs
│   │   ├── remote/            # OkHttp clients, Retrofit interfaces
│   │   └── repository/        # Remote-first repo + cache layer
│   ├── network/               # JSON-RPC protocol, WS client, HTTP API
│   ├── compose/               # Compose UI screens & components
│   ├── model/                 # UI state models (view models)
│   └── MainActivity.kt
├── build.gradle.kts
└── AndroidManifest.xml

docs/                          # You are here
proto/                         # Kotlin types / generated from upstream
scripts/                       # Proto extraction, sync tooling, testing
```

---

## Tech Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| UI | Jetpack Compose | Declarative, modern Android UI |
| Networking — HTTP | OkHttp + Retrofit 2.x | REST API calls (sessions, models, health) |
| Networking — WS | Kotlinx WebSocket Client | Real-time agent streaming chat |
| DI | Hilt | Dependency injection framework |
| Persistence | Room ORM + DataStore | Cached sessions/messages, user prefs |
| Concurrency | Coroutines + Flow | Async operations and reactive streams |

---

## Wire Protocol

The gateway exposes two interface types:

### 1. HTTP REST API (Standard aiohttp routes)

**Base URL:** `http://<gateway-host>:<port>`

Session management, model querying, message fetching. Full route table in PROTOCOL.md.

### 2. WebSocket JSON-RPC (Realtime chat/streaming)

**Endpoint:** `ws://<gateway-host>:<port>/api/ws?token=<ticket>&profile=<name>`

JSON-RPC 2.0 protocol over WebSocket:
- Client sends requests with methods like `"prompt.submit"` to submit messages
- Server streams events: `message.start`, `message.delta`, `tool.start`, `tool.complete`
- Auth via single-use ticket obtained from `/api/ws-ticket` endpoint or private mesh token (pre-1.0; the 1.x flow is native sign-in plus `POST /api/auth/ws-ticket`, see [PROTOCOL.md](PROTOCOL.md))

**Critical JSON-RPC Methods:**

| Method | Direction | Description |
|--------|-----------|-------------|
| `gateway.ready` | Server | Connection established, ready for chat |
| `prompt.submit` | Client → Server | Submit user message to active session |
| `model.set` | Client → Server | Switch model for current session |
| `session.switch` | Client → Server | Switch to session by ID |
| `session.info.response` | Server → Client | Session metadata update |
| `message.start` | Server → Client | Agent message begins |
| `message.delta` | Server → Client | Token chunk (streaming) |
| `message.complete` | Server → Client | Message finished + tool call data |
| `tool.call` | Server → Client | Tool invocation card with name, params, result/state |
| `status.update` | Server → Client | Status/error notification |

---

## Auth Flow (Track B Specific)

```
┌──────────┐                  ┌───────────────┐
│  Android │   HTTPS POST     │  Hermes HTTP  │
│          │◄────────────────>│  Gateway      │
│          │   ← token        │  /api/status  │
│          │                  │  X-Api-Key    │
└──────────┘                  └───────────────┘
```

### Private mesh (local) auth model:
1. Connect HTTPS to `<gateway-host>:<port>/api/...` via private network DNS.
2. API key from `API_SERVER_KEY` config value (`Authorization: Bearer ***` in HTTP requests.)
3. WS token issued as single-use ticket for the WebSocket connection.

---

## Data Flow (Chat)

```
User → [Input Bar] → ViewModel.prompt(msg)
  ↓
Repository.chat(sessionId, msg)
  ↓
OkHttp POST /api/sessions/{id}/chat/stream
  ↓
JSON-RPC response events streamed back as SSE-like WS messages
  ↓
MessageRepository.save(token) ← Room DB write
  ↓
Compose re-renders with new content
```

---

## Offline Strategy (V2 Phase)

- All chat messages cached locally in Room DB for current session.
- Connection status persisted via DataStore.
- Session list works offline from cache.
- Reconnect on network restore via OkHttp interceptors + exponential backoff.

---

## Design System

**Hermes "retro" aesthetic:**
- Dark theme by default, follows device preference when light is requested.
- Flat surfaces with subtle elevation — no box shadows.
- Borderless cards, minimal dividers.
- Quick functional transitions (~100ms duration).
- Respect `reduced-motion` accessibility setting.

### Color Palette Reference (from NOUS_DESIGN_GUIDE.md)

| Token | Value | Usage |
|-------|-------|-------|
| Surface Primary | `#0A0E14` | Background/containers |
| Surface Elevated | `#12192B` | Cards, elevated surfaces |
| Text Primary | `#FDFCFA` | Main text |
| Border Default | `rgba(36, 45, 57, 0.8)` | Subtle borders |
| Primary Accent | `#FFB800` (gold/amber) | Brand accent |

---

## Security Surface

| Concern | Mitigation |
|---------|-----------|
| API key storage | Android KeyStore (encrypted), never in SharedPreferences |
| Connection URLs | Stored securely, encrypted |
| Message content | Local Room DB with user-controlled retention |
| Tool call output sanitization | Sanitized/whitelist before rendering |
| XSS via agent responses | Compose auto-escapes — no HTML injection risk (unlike Track A WebView) |
