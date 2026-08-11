```markdown
# Project Specification: Hermes Dialup — Android Client
(Downstream of NousResearch/hermes-agent)

Document version: 2.0
Date: 2026-08-10

Goal: Produce a maintainable Android application that provides full Hermes Agent functionality (chat with tools, sessions, skills, file operations, terminal) through a native phone-optimized UI, connecting to an existing remote Hermes Agent instance over a private network. The app speaks the same gateway protocol as the Desktop client but renders everything natively — no WebView renderer dependency for core functionality.

---

## 1. Vision & Success Criteria

Vision
A phone that does what the desktop does: real-time agent conversations with streaming tool output, session management, file operations, workflow orchestration — all through a native Android UI designed for small screens, not a squished desktop renderer. The protocol is shared; the presentation is entirely ours.

Success criteria
- Can connect to any existing remote Hermes backend, with Tailscale (or equivalent private mesh/VPN) as the primary and recommended connection method.
- Full agent conversations work end-to-end: send messages, receive streamed responses including tool calls, file reads/writes visible in-context, terminal output rendered as collapsible cards.
- Session list, switching, creation — all native components.
- Skill browsing and settings screens designed for mobile, not ported from desktop.
- Resilient to upstream UI changes — only protocol-level API changes affect us.
- Pure FLOSS, suitable for F-Droid submission (MIT license).
- APK stays lean (target under 30 MB without bundled models or Python runtime).

Explicit non-goals (v1)
- Local bootstrap / packaging of the full Python Hermes Agent runtime inside the APK.
- Official Nous Research branding or claim of official status (this is a community downstream).
- Forking or reusing upstream React components. We own all presentation.
- Multi-window or tablet-specific layouts in v1 (phone-first, single-pane).

---

## 2. Architecture

Dual-track design — both tracks speak to the same Hermes gateway:

### Track A: WebView Renderer Wrapper (fast path / MVP fallback)
Layer                | Source                  | Ownership           | Notes
---------------------|-------------------------|---------------------|------
Protocol             | apps/shared (upstream)  | Upstream            | HTTP + JSON-RPC/WebSocket via bridge
UI Renderer          | apps/desktop/src        | Upstream (WebViews) | Boots the actual Desktop React renderer in Capacitor WebView
Bridge               | New TypeScript code     | Downstream          | Implements window.hermesDesktop preload contract

Purpose: Proves the bridge/connection pipeline works. Gives something usable on day one that actually renders the real Hermes UI. Abandonable once Track B is functional.

### Track B: Native Android UI (primary goal)
Layer                | Source                  | Ownership           | Notes
---------------------|-------------------------|---------------------|------
Protocol Client      | Extracted from upstream | Downstream          | Direct HTTP + WebSocket client in Kotlin, speaks the same API as apps/shared
Native UI            | Jetpack Compose         | Downstream          | Phone-optimized chat, sessions, skills, settings, file browser
Network              | OkHttp + Kotlinx WebSocket | Downstream        | Connection management, auth, streaming, reconnection

Purpose: The real product. Native UI that does everything the desktop does but looks and behaves like an Android app designed for a phone from the start.

### Resilience model (critical)

Upstream changes fall into two categories:
1. **Protocol-level** (API endpoints, message schemas, auth flows) — these affect us directly. Mitigated by pinning upstream releases and testing against new commits before upgrading.
2. **Presentation-level** (React components, CSS, Electron-specific behavior) — these DON'T affect Track B at all. We only care about the protocol contract, not how upstream renders it.

Key principle: **We observe the protocol, we don't depend on the renderer.** If upstream completely rewrites their UI, our native app is unaffected. If they change an API endpoint, we get a clear type mismatch and can adapt.

### Runtime model (v1)
- Phone is a pure client.
- All agent execution, tools, filesystem, terminal, memory, skills run on the remote Hermes host.
- Connection expected over Tailscale (MagicDNS name or Tailscale IP) or another private network.
- First-run flow: "Connect to existing Hermes" — no local install option in v1.

---

## 3. Repository Layout

hermes-dialup/
├── proto/                        # Protocol types extracted from upstream
│   ├── connection.kt            # Gateway connection types
│   ├── messages.kt              # Chat, tool call, streaming message schemas
│   └── api.kt                   # REST endpoint definitions
│
├── app/                          # Android native application (Track B)
│   ├── compose/                 # Jetpack Compose UI components
│   │   ├── chat/               # Message list, input bar, streaming renderer
│   │   ├── sessions/           # Session list, switcher, creation dialog
│   │   ├── skills/             # Skill browser and picker
│   │   ├── settings/           # Connection config, model picker, auth
│   │   └── files/              # Remote file browser (tree view)
│   ├── network/                # HTTP + WebSocket client layer
│   │   ├── gateway.kt         # Hermes gateway connection manager
│   │   ├── streaming.kt       # SSE/WebSocket streaming processor
│   │   └── auth/              # Basic, token, OAuth credential handling
│   ├── data/                   # Local storage (encrypted prefs, session cache)
│   │   └── repository.kt      # Session manager, connection config store
│   └── di/                     # Hilt dependency injection modules
│
├── renderer-wrapper/            # Capacitor project for Track A (optional)
│   ├── bridge/                 # TypeScript window.hermesDesktop bridge
│   │   ├── hermes-desktop-bridge.ts
│   │   └── mobile-platform.ts
│   ├── android/                # Capacitor Android project
│   └── web/                    # Vite build of upstream desktop renderer
│
├── scripts/
│   ├── extract-proto.sh        # Pull protocol types from upstream commit
│   ├── sync-upstream.sh        # Update pinned upstream reference
│   ├── check-compat.sh         # Fail if protocol surface breaks
│   └── release.sh              # Build signed APK + generate metadata
│
├── docs/
│   ├── ARCHITECTURE.md
│   ├── UPSTREAM.md             # Pinned commit, sync notes, breaking changes
│   └── PROTOCOL.md             # Observed API contract (endpoints, schemas, flows)
│
├── gradle/
├── build.gradle.kts            # Root Gradle build
├── README.md
└── CHANGELOG.md

No git submodule. Instead, `scripts/extract-proto.sh` pulls the protocol surface from a pinned upstream commit and generates Kotlin types. This is one-directional (we observe upstream) rather than bidirectional (submodule sync conflicts).

---

## 4. Upstream Resilience & Protocol Extraction

### Observation workflow
1. `scripts/extract-proto.sh <commit>`
   - Fetches upstream source at the specified commit
   - Extracts API endpoint definitions from `apps/shared/src/`
   - Extracts message schemas and types
   - Generates corresponding Kotlin data classes in `proto/`
   - Records the exact upstream commit in docs/UPSTREAM.md

2. `scripts/check-compat.sh`
   - Compares current proto/ against live Hermes instance API responses
   - Catches silent breaking changes before they reach users
   - Runs as a pre-release gate

### Protocol observation strategy
Rather than depending on upstream code structure, we reverse-engineer the actual HTTP + WebSocket protocol by:
- Inspecting network traffic from the Desktop client (or browser devtools against Dashboard)
- Documenting endpoint paths, request/response schemas, auth flows in docs/PROTOCOL.md
- Generating Kotlin types from observed behavior, not from upstream source types

This way we're coupled to the wire protocol, which is inherently more stable than TypeScript internal modules. If they add an endpoint, we don't break. If they change one, we detect it.

### Pinning policy
- Development builds may float on upstream main or recent commits
- Tagged releases of this Android app must record the exact upstream commit hash the protocol was extracted from
- `check-compat.sh` refuses to pass if the live API deviates from expected schemas

---

## 5. Protocol Contract (Critical)

Speak the same gateway protocol as Desktop Dashboard:
- **HTTP endpoints:** REST calls for connection config, session list, skill browsing, auth flows.
- **WebSocket stream:** Agent conversations with streaming tool output, file operations, terminal commands — all delivered as structured messages over WS/SSE.

Required capabilities for v1:
- Connection configuration read/write (remote URL, auth mode, credentials)
- Connection health probe (HTTP endpoint test)
- Authentication flows Desktop supports (basic auth + token/OAuth where applicable)
- Full conversation streaming: message sends, agent responses, tool calls with inline output, file read/write notifications
- Session management: list, switch, create, delete
- Skill listing and metadata retrieval

Document everything in docs/PROTOCOL.md. This is our single source of truth — if the Desktop changes something, we observe it and update the doc, then update our network layer.

### What we DON'T need from upstream
- React components or any UI code
- Electron main-process modules or preload scripts
- Vite build configuration
- nanostores state management
- Any Node.js dependencies for Track B

### Explicitly out of scope for v1
- Local backend process spawning
- Native filesystem ops that assume local Hermes home
- Multi-window management
- Git worktree operations (remote file browsing is different from local git)

---

## 6. UI / UX Requirements

Base principle: **Nothing in this UI comes from upstream.** Every screen, component, and layout decision is ours, optimized for Android phone use.

Native UI requirements:
- Jetpack Compose throughout — no WebView for core chat flow
- Material Design 3 with dark/light theme support
- Connection status visible in a persistent header or FAB (connected/disconnecting/error)
- First-run "Connect to Hermes" wizard as the primary onboarding flow, Tailscale-address defaults
- Hardware back button navigates in-app stack correctly

Chat screen:
- Conversational message list with user bubble and agent response cards
- Tool calls rendered as collapsible cards showing tool name, input (truncated), output (expandable)
- File operations shown inline (e.g., "read_file → [filename]: 42 lines" as a compact card)
- Streaming indicator while agent is processing
- Input bar with send button, model quick-pick, and session switcher FAB

Sessions screen:
- List of active sessions with last message preview and timestamp
- Swipe to delete/archive
- New session dialog with name field

Skills screen:
- Grid/list of available skills with descriptions
- Skill detail on tap

Settings screen:
- Connection configuration (URL, auth method)
- Model picker pulling from server capabilities
- Theme toggle
- Auth credentials editor

Do not:
- Copy Desktop's layout or component structure — only copy their API calls
- Introduce WebView-based rendering for the main chat flow
- Bundle React, Node, or TypeScript in the APK for Track B

---

## 7. Technical Requirements

Stack (Track B — primary):
- Kotlin / Jetpack Compose (no XML layouts)
- OkHttp for HTTP + WebSocket
- Kotlinx.coroutines for async operations
- Hilt for dependency injection
- DataStore/EncryptedSharedPref for credential storage (Android Keystore-backed)
- Target Android 8.0+ (API 26+)
- arm64-v8a primary; x86_64 for emulator

Stack (Track A — optional, fast path):
- Capacitor 7+
- TypeScript bridge
- Upstream Vite build

Networking:
- Full HTTP + WSS support for remote gateways
- Primary expected path is Tailscale but must work over any private network or reverse proxy
- WebSocket close codes and reconnection handling (exponential backoff, visible status)
- Clear user-facing messaging when the network is unreachable

Security:
- Credentials encrypted at rest (Android Keystore, not SharedPreferences plaintext)
- No clear-text logging of tokens or passwords
- Certificate pinning optional but recommended for production
- TLS verification always on

Build & distribution:
- Deterministic release builds via Gradle
- No Google Play Services, Firebase, Crashlytics
- F-Droid metadata prepared from day one
- GitHub Releases as secondary channel

Testing:
- Unit tests for network layer (mock server)
- Unit tests for streaming message parser
- Manual test checklist: connect over Tailscale, chat streaming, tool calls visible, session switch, reconnect after network loss, auth flows, theme switch, back navigation

---

## 8. Milestones

M0 – Skeleton & protocol observation (1–2 weeks)
- Repo layout + Gradle build
- scripts/extract-proto.sh working against current upstream commit
- Basic Kotlin types generated from observed protocol
- Empty Compose app that builds and runs on emulator with Gradle run
- docs/PROTOCOL.md drafted with observed endpoints

M0b – Track A WebView fallback (parallel, optional)
- Capacitor project boots Desktop renderer in WebView
- Empty bridge that satisfies type checks
- Proves the connection pipeline works before Track B is complete

M1 – Connection + Chat (core value, Track B)
- Full remote gateway connection flow
- Working chat with streaming agent responses and tool call cards
- Session list and switching
- Persistent connection config stored encrypted
- Reconnection on network interruption

M2 – Polish & File Operations
- Settings screens that work against remote server
- Model picker from server capabilities
- Remote file browser (tree view of files on the Hermes host)
- Inline file read/write notifications in chat flow
- Error states, theme support, safe areas, back navigation

M3 – Release readiness
- F-Droid metadata + reproducible build notes
- Check-compat script hardened and working as CI gate
- Documentation complete (PROTOCOL.md, ARCHITECTURE.md)
- First public debug APK for testing

Later:
- Local Termux integration for on-device execution
- Push notifications for long-running task completions
- Share targets for sending text/images to agent
- Deeper native features (widget, quick settings tile)

---

## 9. Documentation Deliverables

- README.md — what it is, how to build, relationship to upstream, connection guidance
- docs/UPSTREAM.md — current pin, sync methodology, known divergences
- docs/PROTOCOL.md — observed API contract: endpoints, schemas, auth flows, message types
- docs/ARCHITECTURE.md — this specification summarized with Track A/B rationale
- CHANGELOG.md

---

## 10. Constraints & Philosophy

- **Protocol is our coupling point, not the UI.** Upstream can rewrite their React app and we're unaffected. Only wire-level changes matter.
- **Observation over dependency.** We reverse-engineer the HTTP/WebSocket API, don't import TypeScript source. This is more resilient because protocols stabilize faster than internal module APIs.
- **Remote-first with Tailscale as the default network.** Keeps APK small (no Python runtime), simplifies trust model, F-Droid compatible.
- **Native UI from the start.** No WebView crutch for the primary path. Track A exists as a fast validation that our connection code works.
- **Phone-optimized, not desktop-porting.** Small-screen patterns: single pane, bottom sheets, FABs, swipe actions, haptic feedback on tool completion.
- **Community project, no official status branding.**

---

## 11. Implementation Instruction for the Agent

Start by:
1. Creating the repo structure and Gradle build (no submodule)
2. Implementing `scripts/extract-proto.sh` to observe upstream protocol from a pinned commit
3. Building empty Kotlin proto types from observed API surface
4. Scaffolding Jetpack Compose screens with navigation
5. Implementing OkHttp + WebSocket network layer that connects to remote Hermes gateway
6. Making chat streaming work end-to-end: send message → stream response → render tool calls inline
7. Adding session management and connection persistence

All subsequent work preserves the protocol-over-dependency model. We never import upstream TypeScript; we only observe what flows over the wire.

Prioritize correctness of the remote protocol and native UX quality over feature completeness or Desktop visual parity. The app should feel like an Android app that happens to talk to Hermes, not a browser in a phone.

---

End of specification (v2.0).
```