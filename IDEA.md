# Project Specification: Hermes Dialup — Android Client
(Community downstream of NousResearch/hermes-agent)

Document version: **3.1** (revises v3.0 of 2026-12-12; supersedes v2.0 of 2026-08-10)
Date: 2026-12-12

**Status: PAUSED at milestone B6** (commit `84bae20`, 2026-12-04). No feature work until a resume trigger in section 3 fires.

**Core goal:** get as close to Hermes Desktop as we can on an Android device. **Core principles:** Android only, and openness (MIT, no Google services, F-Droid compatible install, no extra infrastructure).

---

## 1. Goal

A native Android client that brings the Hermes Desktop workspace to a phone, talking to an existing self-hosted Hermes backend over a private network. The phone is a pure client: the agent, tools, files, terminal, Git and models stay on the host the user controls. The UI is native Jetpack Compose, designed for a phone, not a squished desktop renderer.

**Desktop parity is the scope.** Features are phased (section 4), but the file browser, terminal, Git review, skills, routines and the rest of the Desktop workspace are in scope, not deferred to the Webapp.

## 2. Relationship to official Hermes Mobile / Webapp

Nous Research ships an official phone app, **Hermes Mobile** (iOS and Android, closed beta since 2026-10-31, waitlist only as of 2026-12-11, source not published), and an official **Webapp** (`hermes webapp`, port 9120) that serves the Desktop workspace to a browser, including on a phone. The official mobile plugin (`hermes-mobile-app-connector`, installed by default) adds relay-based push notifications and phone-sensor access for the official app.

| | Official Hermes Mobile | Webapp in a phone browser | Hermes Dialup |
|---|---|---|---|
| Platforms | iOS + Android | Any browser | **Android only** |
| Source | Not published (treat as closed) | Part of the MIT agent | **MIT, public** |
| Install | TestFlight / Firebase beta, stores later | URL | **F-Droid compatible repository, GitHub Releases APK** |
| Google services | Firebase distribution; FCM push | None | **None** |
| Extra infrastructure | Push relay | None | **None; no push features** |
| Experience | Native mobile companion | Desktop UI in a browser, not designed for a small touch screen | **Native phone UI aiming at Desktop parity** |

**What Dialup deliberately does differently**

- Android only; iOS is not a target.
- Open: MIT, auditable, forkable, no Google Play Services, Firebase or Crashlytics.
- F-Droid compatible install from our own repository, no store account or waitlist.
- No push features and no notification infrastructure of any kind. Live updates happen in the app while it is open, the way Desktop updates while it is open.
- Self-hosted only: connects to the user's own backend over a private network, with no Nous account required.
- Native phone UI for the Desktop workspace, where the Webapp shows the desktop layout in a browser.

**Out of scope:** iOS, the official app's phone-sensor features (calendar, health, contacts, location, alarms), and any push or background notification delivery.

## 3. Status, resume and drop triggers

Paused at B6. Until resumed, the Webapp over the private network is the available way to reach the Desktop workspace from a phone.

**Resume if any of these happen:**

1. The official app requires a Nous account or Google services for core use.
2. The official app stays closed source.
3. The Webapp proves unusable on a phone for real Desktop-workspace tasks (chat, approvals, files, terminal, battery).
4. Nothing usable is available to us from the official side by the end of January 2027.

**Drop (archive the repo, keep the spec) if any of these happen:**

1. The official Android app is released as open source and is F-Droid compatible, and gives Android users Desktop parity.
2. The Webapp on the phone meets our Desktop-parity needs well enough that a native client adds little.

On resume, re-verify every "to confirm" item in section 5 against the Hermes version then current (v1.0.x as of 2026-12-11), and re-check the official app's status before spending effort.

## 4. Scope and phases (Desktop parity, Android)

**Phase 1 — Core conversation**
- Connect: first-run screen for backend URL and credentials; health check; reconnect with backoff and visible state (B6 work reused).
- Chat: streamed replies, inline collapsible tool cards, thinking/progress, stop, steer.
- Sessions: list, create, open, resume, rename, branch, archive, delete, history; shared with Desktop/CLI sessions where the backend allows.
- Approvals and clarifications answered inline.

**Phase 2 — Workspace**
- File browser: browse host folders and project trees, view, edit text, rename, create folders, upload and download.
- Terminal: host shell in a phone-friendly view, multiple terminals, send selected output to chat.
- Model picker, slash commands, skills and tools/toolsets browsing.

**Phase 3 — Review and management**
- Git review: status, diffs, stage/unstage, commit, branches, worktrees.
- Routines (scheduled jobs), artifacts/library, agents and profiles, settings.
- Attachments: images and files from the phone, including camera photos.

**Phase 4 — Voice and extras**
- Push-to-talk dictation and spoken replies, using the backend's own speech endpoints or on-device engines; no cloud speech service.
- Subagent view, memory view, multi-machine switching, share targets, widget.

**Non-goals:** iOS, push notifications, bundling a Python runtime on the phone, Nous branding, a WebView copy of the Desktop UI.

## 5. Transport recommendation

**Recommendation: target the Desktop/Webapp backend** (the gateway that serves Desktop and the Webapp, port 9120), because Desktop parity needs the surfaces Desktop itself uses. The documented OpenAI-compatible API server (port 8642) covers chat, sessions, tool events and approvals, but it has no file, terminal or Git surface, and its sessions cannot attach to sessions owned by Desktop, CLI or messaging (HTTP 409). Keep the API server's OpenAI-compatible routes as a portable chat fallback.

What the Desktop/Webapp backend offers (from the upstream source on 2026-12-12; not yet tested from a phone):

| Desktop feature | Backend surface |
|---|---|
| Chat, sessions, approvals, models, skills, tools, cron, profiles, projects | JSON-RPC over WebSocket `/api/ws`. Upstream generates an OpenRPC description of it (`apps/shared/src/gateway-contract.openrpc.json`, 268 methods, e.g. `prompt.submit`, `session.*`, `approval.*`, `skills.manage`, `cron.manage`, `projects.tree`). |
| File browser | HTTP `/api/fs/list`, `/api/fs/read-text`, `/api/fs/write-text`, `/api/fs/rename`, `/api/fs/download`, `/api/files/*` |
| Terminal | WebSocket `/api/host-terminal`, opened with a one-use ticket from `/api/webapp/socket-ticket` |
| Git review | HTTP `/api/git/status`, `/api/git/review/*`, branches, worktrees |
| Voice | HTTP `/api/audio/transcribe`, `/api/audio/speak`; streaming voice sockets |
| Auth | Username/password sign-in (`hermes webapp password`) or session token on a trusted private network; one-use socket tickets. No Nous account needed. |

**The Hermes-coupling tradeoff, stated honestly.** The Desktop/Webapp backend is Hermes-specific and not published as a stable public API for third-party clients; upstream can change it in any release. Choosing it for parity means accepting more coupling to Hermes than the API server would. Mitigations:

- Treat the generated OpenRPC contract as the protocol source of truth; pin an upstream version and diff the contract on each upgrade (`check-compat.sh`).
- Put every backend call behind a small interface per feature area (chat, sessions, files, terminal, Git), so a change or a different agent only touches one adapter.
- Use the documented API server for chat where it is enough, and prefer open formats at the edges: OpenAI-compatible chat, MCP for tools, plain-file skills.

**Which parts can use stable open APIs**

| Part | Open API available? |
|---|---|
| Chat streaming, tool display | Yes: OpenAI Chat Completions / Responses formats on the API server. |
| Sessions and history | Partly: the API server's `/api/sessions` is documented but Hermes-specific; sessions can also be cached on the phone. |
| Approvals, stop, steer | No open standard; Hermes-specific on either surface. |
| Files, terminal, Git, routines, profiles | No open standard; Desktop/Webapp backend only. |
| Tools | MCP, where the agent exposes it. |
| Skills | Plain-file Markdown skills. |

**To confirm on resume** (record results in `docs/PROTOCOL.md`):

| Question | How to verify |
|---|---|
| Can a native (non-browser) client sign in with username/password and mint socket tickets for `/api/ws` and `/api/host-terminal`? | Script the sign-in and ticket flow against a test backend over the private network; connect both sockets. |
| Does `/api/ws` expose the full Desktop method set to a remote client, including approvals? | Compare methods callable remotely with the OpenRPC contract; run a turn that needs approval. |
| Are `/api/fs/*` and `/api/git/*` reachable with the same credentials? | List a folder, read a file, fetch Git status. |
| Session sharing with Desktop/CLI chats | Open a Desktop session from the phone and send a turn. |
| Reconnect and replay after the phone changes networks | Drop the socket mid-turn and reconnect. |

## 6. Live updates

No push features and no notification infrastructure. While the app is open it receives live updates over its open connections, like Desktop. When the app is closed or in the background, nothing is delivered; the user sees what happened on the next open, from session history.

## 7. Hermes-only dependencies and replacements

Hermes going closed, or changing its APIs, is treated as a project risk. Keep each dependency behind a small interface.

| Dependency | Used for | Replacement if Hermes went closed |
|---|---|---|
| Desktop/Webapp backend `/api/ws` JSON-RPC | Chat, sessions, approvals, skills, routines, profiles | OpenAI-compatible chat for conversation; another open agent with a remote API, e.g. Block's **Goose**, behind the same adapter. |
| Desktop/Webapp backend file, Git and terminal routes | File browser, Git review, terminal | Standard protocols to the same host: SFTP/SSH for files, an SSH shell for the terminal, Git over SSH. More setup, but no Hermes needed. |
| Hermes API server (`/v1/chat/completions`, `/v1/responses`) | Portable chat fallback | Any OpenAI-compatible server or agent front end. |
| Hermes sessions | Session list and history | Store sessions on the phone (Room) and replay history to a stateless OpenAI endpoint. |
| Hermes skills | Skills browser | Plain-file skills (Markdown skill folders) in the user's own repo. |
| Hermes tools exposed to the model | Agent capabilities | Tools served over **MCP**, which other agents also support. |
| Backend speech endpoints | Push-to-talk, spoken replies | On-device speech engines, or a self-hosted Whisper/TTS server. |
| Private-network access (tailnet) | Reachability | Any private network or VPN the user controls. |

## 8. Existing B1–B6 code

The B1–B6 Kotlin code (shell, connect screen, ticket client, WebSocket/JSON-RPC layer, sessions, chat streaming, reconnect) targets the Desktop gateway WebSocket `/api/ws`. Under this revision that is again the primary transport, so most of it stays relevant. It was written against an upstream pin from 2026-08-18, before the v1.0 Desktop redesign.

| Code | State | Rework on resume |
|---|---|---|
| `ui/`, `nav/`, `theme/`, connection banner, error screen, `ConnectionMonitor` | Reusable | Extend for workspace screens. |
| `data/net/TicketClient.kt`, `GatewayClient.kt`, `Rpc.kt`, `state/GatewayConnectionStore.kt` | Desktop `/api/ws` protocol | Re-verify against the current backend: sign-in, ticket route and method names may have changed; regenerate types from the OpenRPC contract. |
| `data/net/GatewayRepository.kt` | Sessions return empty lists; chat is **mock streaming** | Wire to real RPC calls. |
| `data/config/GatewayConfigRepository.kt` | Defaults to port 9119 and contains a hardcoded private-network address | Confirm the current port (Webapp default 9120) and remove the hardcoded address. |
| New | — | Files, terminal, Git, skills, routines, attachments, voice screens and their adapters. |

`extract-proto.sh` can generate Kotlin types from the upstream OpenRPC contract; `check-compat.sh` should diff that contract against the pinned version.

## 9. Unchanged from v2.0

Stack (Kotlin, Jetpack Compose, OkHttp, Hilt, Room, Android Keystore), minSdk 26, pure FLOSS with no Google Play Services, self-hosted F-Droid repository plus GitHub Releases, APK under 30 MB, phone-first native UI, credentials encrypted at rest, TLS verification on. Design language notes stay in `NOUS_DESIGN_GUIDE.md`. This remains a community project with no official status.

## 10. Milestones on resume

- **R0 — Verify:** run the section 5 checks; pin the upstream version and OpenRPC contract in `docs/UPSTREAM.md`.
- **R1 — Phase 1:** connect, chat, sessions, approvals on the current backend.
- **R2 — Phase 2:** file browser, terminal, model picker, skills.
- **R3 — Phase 3:** Git review, routines, artifacts, attachments.
- **R4 — Phase 4 and release:** voice, extras; signing, F-Droid metadata, APK.

---

End of specification (v3.1).
