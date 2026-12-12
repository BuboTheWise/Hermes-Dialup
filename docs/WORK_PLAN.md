# Superseded (2026-12-12)

This v1.0 work plan is out of date. The current plan is the phases in [IDEA.md](../IDEA.md) section 4 and the resume milestones in section 10. Kept for history.

---

# Hermes-Dialup — Work Plan (Native Android)

**Status:** Draft v1.0
**Date:** 2026-08-18
**Depends on:** IDEA.md §8 Milestones, protocol inspection complete

---

## Current State Assessment

| Component | Status | Notes |
|-----------|--------|-------|
| IDEA.md (v2.0) | ✅ Done | Full spec: architecture, milestones, constraints, UI/UX reqs |
| docs/ARCHITECTURE.md | ✅ Done | Package structure, tech stack, data flows, retro palette |
| docs/UPSTREAM.md | ✅ Done | Pinned to commit 979ca57a5 |
| docs/PROTOCOL.md | ✅ Done | 28 HTTP routes observed from api_server.py source |
| docs/REQUIREMENTS.md | ✅ Done | Functional + non-functional requirements |
| scripts/extract-proto.sh | ⬜ Placeholder | Needs actual implementation |
| scripts/check-compat.sh | ⬜ Placeholder | Depends on proto/ types |
| proto/ | ⬜ Empty | Awaiting Kotlin type generation |
| app/ (Kotlin project) | ⬜ Empty dirs only | No Gradle build, no sources yet |
| build.gradle.kts | ⬜ Missing | Root + app-level builds not created |
| .gitignore | ✅ Done | Covers Gradle, IDE, Android, secrets, CAP |

---

## Phase 1: Protocol Discovery & Docs (M0)

**Goal:** Establish the wire protocol contract before any Kotlin code is written.

### 1.1 Observe Gateway API
- **Task Coordinator:** Complete protocol inspection subagent (already delegated)
- **Inputs needed from agent:**
  - HTTP REST endpoints with methods, paths, params, response schemas
  - WebSocket connection URL structure and auth tokens
  - JSON-RPC method names (already identified from source: `gateway.ready`, `session.info`, `message.start`, `message.delta`, `message.complete`, `thinking.delta`, `tool.start`, `tool.complete`, etc.)
  - Auth flow for remote connections (token-based, OAuth)
- **Deliverable:** docs/PROTOCOL.md filled with actual endpoint data

### 1.2 Pin Upstream Commit
- **Task Coordinator:** Run `hermes kanban` to create task → identify current upstream commit hash from the local hermes-agent checkout → update docs/UPSTREAM.md

### 1.3 Generate Proto Types (Skeleton)
- **Task Implementer:** Create minimal Kotlin data classes in proto/ that match the observed protocol:
  - `proto/messaging.kt` — JSON-RPC message types, envelope struct
  - `proto/sessions.kt` — Session list/create/switch response schemas
  - `proto/gateway.kt` — Connection config and status types
  - `proto/tools.kt` — Tool call/result streaming types

### 1.4 Implement extract-proto.sh
- **Task Developer:** Write actual script that:
  - Clones upstream at commit hash
  - Extracts TypeScript type definitions from `apps/shared/src/`
  - Generates Kotlin data classes in proto/
  - Updates UPSTREAM.md with pin info

---

## Phase 2: Android Project Skeleton (M0)

**Goal:** Buildable Gradle project that runs on device/emulator, shows a shell Compose UI.

### 2.1 Project Structure
- **Task Implementer:**
  - Root `build.gradle.kts` with Kotlin DSL, compose compiler plugin, dependencies
  - App-level `app/build.gradle.kts` with:
    - minSdk 26, targetSdk 35
    - Compose BOM
    - OkHttp + Kotlinx WebSocket
    - Hilt DI
    - DataStore for prefs
  - AndroidManifest.xml with network permission, no internet restriction (private network only)
  - `MainActivity` with empty NavHost

### 2.2 Basic Navigation Shell
- **Task Implementer:** Compose screens with nav graph:
  1. **ConnectScreen** — URL input, auth fields, connect button (first-run wizard)
  2. **SessionsScreen** — Empty list + FAB for new session
  3. **ChatScreen** — Placeholder message list + input bar
  4. **SettingsScreen** — Connection config display

### 2.3 Dependency Injection Setup
- **Task Implementer:** Hilt modules for:
  - OkHttp client (with connection timeout, keep-alive)
  - Shared preferences / DataStore repository

---

## Phase 3: Network Layer (M1)

**Goal:** Working HTTP + WebSocket connection to remote Hermes gateway.

### 3.1 Connection Manager
- **Task Implementer:** `network/gateway.kt`
  - Connect to remote URL with auth
  - Validate connection via `/api/status` or equivalent health endpoint
  - Connection state enum: `CONNECTED`, `DISCONNECTING`, `ERROR`, `OFFLINE`
  - State flow exposed to UI

### 3.2 HTTP Client
- **Task Implementer:** REST calls via OkHttp for:
  - Session list → `GET /api/sessions` (observed endpoint)
  - Session create → `POST /api/sessions`
  - Session switch → context change in WS
  - Model listing/capabilities

### 3.3 WebSocket Client
- **Task Implementer:** Kotlinx WebSocket for streaming:
    - Connect with auth token from config
  - Subscribe to agent event events: `message.start`, `message.delta`, `message.interim`, `message.complete`, `thinking.delta`, `reasoning.delta`, `tool.start`, `tool.progress`, `tool.complete`
  - Reconnection logic with exponential backoff
  - Send user messages via proper JSON-RPC method

### 3.4 Credential Storage
- **Task Implementer:** Encrypted storage via:
  - Android Keystore for tokens (not SharedPrefs plaintext)
  - DataStore for non-sensitive prefs (theme, URL)

---

## Phase 4: Chat Streaming (M1 Core)

**Goal:** End-to-end chat with streaming responses and inline tool calls.

### 4.1 Message Model
- **Task Implementer:** Compose data classes:
  - `ChatMessage` — user/agent messages, role, timestamp
  - `ToolCallCard` — name, params (truncated), output (expandable), state
  - `StreamingState` — agent is thinking/waiting/responding

### 4.2 Chat ViewModel
- **Task Implementer:**
  - State holder for current session messages
  - Handles WS events → appends to message list, updates streaming state
  - Send user input over WS connection (JSON-RPC method)

### 4.3 Compose UI Components
- **Task Developer:**
  - `MessageBubble` — User message card with avatar/timestamp
  - `AgentResponseCard` — Agent text response with thinking indicator
  - `ToolCallCard` — Collapsible card showing tool name, truncated input, expandable output
  - `StreamingDots` — Animated "thinking" indicator

### 4.4 Session List UI
- **Task Implementer:**
  - Fetch session list on-connect
  - Swipe-to-archive/delete on long press
  - FAB for new session

---

## Phase 5: Polish & File Browser (M2)

**Goal:** Settings screens, model picker, file browser, theme support.

### 5.1 Model Picker
- **Task Implementer:**
  - Pull capabilities from remote server via HTTP endpoint
  - Display available models in a list/dropdown
  - Set preferred model for current session

### 5.2 Remote File Browser
- **Task Implementer:** Tree view of files on the Hermes host:
   - Directory tree (collapsible)
   - File read → inline display (first N lines, expandable)
   - File write → inline editor dialog

### 5.3 Error States & Edge Cases
- **Task Implementer:**
   - Offline screen with reconnect button
   - Authentication error screens with retry
   - Session load failure handling
   - WebSocket disconnect/reconnect UX (snackbar, status bar)
   - Safe area insets for notch/rounded-screen devices

---

## Phase 6: Release Preparation (M3)

**Goal:** Package APK, CI compatibility checks, documentation.

### 6.1 Build & Sign
- **Task Implementer:** release.sh implementation:
  - Gradle assembleRelease with signing config
  - Keystore generation instructions in docs
  - F-Droid metadata template

### 6.2 check-compat.sh Implementation
- **Task Developer:**
   - Hitting live API endpoints against actual Hermes host
  - Schema validation on responses
  - Fail the script on mismatch so it serves as CI gate

### 6.3 Testing Checklist
- Manual test scenarios documented in README:
  - Connect over private network (MagicDNS and IP)
  - Chat streaming works end-to-end
  - Tool calls visible inline
  - Session switching persists
  - Reconnect after network interruption
  - Theme toggle
  - Hardware back navigation

---

## Estimated Effort by Phase

| Phase | Tasks for Coordinator | Tasks for Implementer | Est Duration |
|-------|---------------|-------------------|--------------|
| P1: Protocol & Docs | 2 (pin upstream, run checks) | 2 (proto types, extract-proto.sh script) | ~2-3 days |
| P2: Android Skeleton | 1 (push skeleton to GitHub) | 2 (gradle + compose shell, nav graph, DI) | ~2-3 days |
| P3: Network Layer | 0 | 3 (gateway connection manager, HTTP endpoints, WS client, credential storage) | ~3-4 days |
| P4: Chat Streaming | 0 | 4 (message model, ViewModel, compose UI components, session list) | ~4-5 days |
| P5: Polish & File Browser | 1 (review/testing) | 3 (model picker, file browser, error states) | ~3-4 days |
| P6: Release Prep | 1 (signing + F-Droid setup) | 1 (check-compat.sh, testing checklist) | ~2 days |
| **Total** | **~5 tasks** | **~15 tasks** | **~15-20 working days** |

---

## Kanban Board Setup

Board will be created under the Hermes-Dialup project. Each phase maps to a column: Backlog → Ready → Running → Done. Tasks are assigned by profile capability (Coordinator = GitHub, Implementer = code).

## Next Steps

1. **Wait for protocol inspection subagent to complete** — this blocks Phase 1
2. Create kanban tasks for Phase 1 and dispatch
3. Pin upstream commit and update docs/UPSTREAM.md
4. Begin Phase 2 skeleton work in parallel with proto types
