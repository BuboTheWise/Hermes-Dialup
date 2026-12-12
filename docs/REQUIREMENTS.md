# Hermes Dialup — Track B Requirements Specification (Option B / Native Android)

**Status:** v3.0 (paused at B6)
**Date:** 2026-12-12

> v3.0 supersedes the v1.0 requirements below where they conflict. Transport is the Hermes API server (see [PROTOCOL.md](PROTOCOL.md)); the file browser (F6) moves to later/maybe.

---

## Functional Requirements

### F1: Remote Connection Management
- [ ] Connect to remote Hermes gateway over HTTP/WebSocket with auth credentials.
- [ ] Private network connection (MagicDNS or IP). IP fallback support.
- [ ] Validate connection via `/api/status` health endpoint.
- [ ] Reconnect on network disruption with exponential backoff and visual feedback.

### F2: Session Management
- [ ] List active sessions from remote gateway (`GET /api/sessions`).

### F3: Chat Communication
- [ ] Send user messages to the current session via WebSocket JSON-RPC dispatch.
- [ ] Receive and display agent responses with real-time streaming (token-by-token).
- [ ] Show thinking/reasoning states during processing.
- [ ] Display inline tool call cards (name, params summary, expandable output, state indicator).

### F4: Agent Response Rendering
- [ ] Stream message tokens into formatted text bubbles as they arrive.
- [ ] Tool calls appear as collapsible cards inline with the response flow.
  - Name + truncated input shown by default.
  - Expandable to reveal full params and output.
  - State indicators (loading, complete, error).

### F5: Model Selection
- [ ] Fetch available models from remote via `GET /v1/models`.
- [ ] Set preferred model per session.

### F6: Remote File Browser
- [ ] Browse the files on the Hermes host.
- [ ] Display file contents inline (first N lines, expandable).

### F7: F-Droid Repository Integration
- [ ] Release APKs to GitHub Releases with metadata suitable for ad-hoc F-Droid repository setup.
- [ ] Provide `metadata.yml` or equivalent so users can point their device's F-Droid app at this repo URL for automated installations and updates.
- [ ] Deterministic, reproducible builds (gradle-signing-plugin with detached key handling) to satisfy F-Droid build verification when the repo is eventually submitted to the official index.

---

## Non-Functional Requirements

### NF1: Performance
- Connection handshake < 3s on stable network.
- First token display within 2s of message sent (on responsive gateway).
- Smooth 60fps scroll with 100+ messages loaded.

### NF2: Security
- Auth credentials + auth tokens stored in Android KeyStore (encrypted, not plaintext SharedPrefs).
- Connection URLs and non-sensitive prefs in DataStore (typed persistence layer for configuration).

### NF3: Platform Compatibility
- minSdk 26 (Android 8.0 Oreo) — covers ~95% of active devices.
- targetSdk 35 (Android 15) — current stable API level.
- Support phones and tablets (responsive layout, no fixed dimensions).

### NF4: Offline Handling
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

### T3: Build Tooling
- Gradle (Kotlin DSL).
- Compose for all UI.
- Hilt for dependency injection.
- Coroutines + Flow for async/data streams.

### T4: Distribution
- GitHub Releases as the primary distribution channel.
- APKs must include proper `metadata.yml` so users can add this repo as an ad-hoc F-Droid source on their device.
- Deterministic builds via gradle-signing-plugin (detached key handling) for eventual official F-Droid index submission.

---

## v3.0 Requirements (narrowed v1)

- [ ] Connect to the API server (default port 8642) with a bearer key over a private network; health check via `/health` and `/v1/capabilities`.
- [ ] Chat with streamed replies and inline tool cards.
- [ ] Sessions: list, create, open, rename, delete, load history.
- [ ] Approvals and clarifications answered inline; stop a running turn.
- [ ] Push-to-talk: on-device or self-hosted transcription, no cloud speech service.
- [ ] Notifications by polling; optional UnifiedPush via a self-hosted distributor. No FCM, APNs or third-party relay.
- [ ] No Google Play Services, Firebase or Crashlytics; F-Droid repository distribution.

## Out of Scope (v1)
- Offline agent execution or local LLM inference on device.
- Push notifications (background sync is not in v1 scope).
- Live voice mode (push-to-talk is in scope as of v3.0).
- File browser and remote terminal (later / maybe; the Webapp covers them).
- iOS.
- Official F-Droid index submission (ad-hoc repo support is in scope; official indexing is later).
