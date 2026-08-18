# Hermes Dialup — Track B Requirements Specification (Option B / Native Android)

**Status:** Draft v1.0
**Date:** 2026-08-18

---

## Functional Requirements

### F1: Remote Connection Management
- [ ] Connect to remote Hermes gateway over HTTP/WebSocket with auth credentials.
- [ ] Tailscale MagicDNS resolution (primary). IP fallback support.
- [ ] Validate connection via `/api/status` health endpoint.
- [ ] Reconnect on network disruption with exponential backoff and visual feedback.

### F1: Session Management
- [ ] List active sessions from remote gateway (`GET /api/sessions`).

### F2: Chat Communication
- [ ] Send user messages to the current session via WebSocket JSON-RPC dispatch.
- [ ] Receive and display agent responses with real-time streaming (token-by-token).
- [ ] Show thinking/reasoning states during processing.
- [ ] Display inline tool call cards (name, params summary, expandable output, state indicator).

### F3: Agent Response Rendering
- [ ] Stream message tokens into formatted text bubbles as they arrive.
- [ ] Tool calls appear as collapsible cards inline with the response flow.
  - Name + truncated input shown by default.
  - Expandable to reveal full params and output.
  - State indicators (loading, complete, error).

**F7: Model Selection
- [ ] Fetch available models from remote via `GET /v1/models`.
- [ ] Set preferred model per session.

**F8: Remote File Browser
- [ ] Browse the files on the Hermes host.
- [ ] Display file contents inline (first N lines, expandable).

---

## Non-Functional Requirements

### NF1: Performance
- Connection handshake < 3s on stable network.
- First token display within 2s of message sent (on responsive gateway).
- Smooth 60fps scroll with 100+ messages loaded.

### NF2: Security
- Auth credentials + auth tokens stored in Android KeyStore (encrypted, not plaintext SharedPrefs).
- Connection URLs and non-sensitive prefs in DataStore (typed persistence layer for configuration).

**NF3: Platform Compatibility
- minSdk 26 (Android 8.0 Oreo) — covers ~95% of active devices.
- targetSdk 35 (Android 15) — current stable API level.
- Support phones and tablets (responsive layout, no fixed dimensions).

**NF4: Offline Handling**
- Graceful offline screen with reconnect button.
- Connection state persisted across orientation changes.
- Message history cached locally for the current session.
- Session switching works while offline (local cache).

### NF5: Theming
- Respect device theme preference (light/dark mode).
- Retro/retro-futuristic aesthetic matching the Hermes brand language: flat, over boxed, borderless elevation, quick functional motion (~100ms transitions), respect `reduced-motion`.

---

## Technical Constraints

### T1: Protocol Binding
- HTTP communication via OkHttp (or Retrofit for typed endpoints).
- WebSocket streaming via Kotlinx WebSocket client.
- No WebView dependency for core chat (unlike Track A).
- Wire protocol documented in PROTOCOL.md — the source of truth.

### T2: Remote Execution Only
- All agent execution tools, filesystem, skills → run on the remote Hermes host.
- Phone is a pure client / dumb terminal with its own UI stack.

**T3: Build Tooling**
- Gradle (Kotlin DSL).
- Compose for all UI.
- Hilt for dependency injection.
- Coroutines + Flow for async/data streams.

---

## Out of Scope (v1)
- Offline agent execution or local LLM inference on device.
- Push notifications (background sync is not in v1 scope).
- Voice input/output.
- F-Droid publishing is a Phase 6 deliverable (M3).
- Track A WebView wrapper (deprecated — we're going with Option B natively).
