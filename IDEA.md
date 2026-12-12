# Project Specification: Hermes Dialup — Android Client
(Community downstream of NousResearch/hermes-agent)

Document version: **3.2** (revises v3.1 of 2026-12-12; supersedes v2.0 of 2026-08-10)
Date: 2026-12-12

**Upstream pin:** Hermes Agent **v1.0.2** (commit `750c82d8c6ea29fe0d431cd71d4baef86692eb64`, published 2026-12-11), the latest 1.x release when this revision was written. See [docs/UPSTREAM.md](docs/UPSTREAM.md).

**Status: PAUSED at milestone B6** (commit `84bae20`, 2026-12-04). No feature work until a resume trigger in section 3 fires.

**Core goal:** get as close to Hermes Desktop as we can on an Android device. **Core principles:** Android only, and openness (MIT, no Google services, F-Droid compatible install, no extra infrastructure).

---

## 1. Goal

A native Android client that brings the Hermes Desktop workspace to a phone, talking to an existing self-hosted Hermes backend over a private network. The phone is a pure client: the agent, tools, files, terminal, Git and models stay on the host the user controls. The UI is native Jetpack Compose, designed for a phone, not a squished desktop renderer.

**Desktop parity is the scope, and "Desktop" means Hermes Desktop 1.x** (the "Olympus" release line, v1.0.0 of 2026-12-08 and later), not the pre-1.0 app the v2.0 spec was written against. Features are phased (section 4), and every 1.x feature is mapped to a phase or to an explicit out-of-scope reason (section 4.2).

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
- Self-hosted only: connects to the user's own backend over a private network, with no Nous account required (no Hermes Cloud, no Nous sign-in).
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

On resume, re-verify every "to confirm" item in section 5.5 against the Hermes version then current (v1.0.2 as of 2026-12-12), re-diff the OpenRPC contract against the pin, and re-check the official app's status before spending effort.

## 4. Scope and phases (Desktop 1.x parity, Android)

### 4.1 How Desktop 1.x is organised (what we are matching)

Desktop 1.x (and the Webapp, which serves the same UI) is a workspace app, not just a chat window:

- **Left sidebar, "Chats":** sessions grouped by machine and project, with an agent rail, search, pinning and archiving. Agents appear as cards with their own Bot Chat and side chats; Group chats sit above them. A **Simple** interface mode shows chat-first and hides the terminal, file browser, review pane and technical tool views; **Advanced** shows everything.
- **Main area:** the transcript and composer for one session, with a right-hand side of tabs: Overview, Files (project tree), Review (Git), Terminal, preview/artifacts.
- **Pages (routes):** `/settings`, `/command-center`, `/connections`, `/capabilities` (skills, tools, MCP, plugins), `/messaging`, `/webhooks`, `/artifacts`, `/cron` (Routines), `/inbox`, `/profiles`, `/agents`, `/starmap` (Memory graph), `/session-import` ([routes.ts](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/apps/desktop/src/app/routes.ts)).
- **Machines:** one app can hold many saved connections (local, remote, cloud, SSH) and shows the union of their agents.

**Phone translation.** Dialup adopts Simple mode as its default shape (sessions, chat, approvals), and reaches the Advanced surfaces (files, terminal, review, routines and so on) as full-screen destinations from the session screen and a navigation drawer instead of docked panes. Tabs, multi-window, floating panes and the layout editor have no phone equivalent.

### 4.2 Feature map: Desktop 1.x to Dialup

Source for the 1.x feature list: [Desktop docs](https://hermesagent.com/docs/user-guide/desktop) and the [routes](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/apps/desktop/src/app/routes.ts) at the pin. P1–P4 are the phases below; "Out" has a reason.

| Desktop 1.x feature | Dialup | Note |
|---|---|---|
| Chats: streamed replies, tool cards, reasoning blocks, todo list, stop, steer, queued input | P1 | Events: `message.*`, `tool.*`, `reasoning.*`, `todo.updated` |
| Approvals, clarify questions | P1 | Server requests `approval`, `clarify` |
| Sudo and secret prompts | P2 | Server requests `sudo`, `secret`; needed once terminal-class tools run |
| Session list, search, resume, open Desktop/CLI sessions, replay after reconnect | P1 | `session.list` (picker mode, cursor paging), `session.resume`, `client.hello` |
| Rename, archive, delete, pin, branch sessions | P1/P2 | Via `session.mutate` on the shared gateway; to confirm |
| Rewind, edit, regenerate a turn | P2 | `prompt.submit` with truncate flags, see the programmatic-integration docs |
| Slash commands, path completion, model picker | P2 | `commands.catalog`, `complete.slash`, `complete.path` |
| Image and file attachments, camera | P3 | `image.attach_bytes`, `file.attach` |
| Files: project tree, view, edit, upload, download | P2 | HTTP `/api/fs/*`, `/api/files/*`; `projects.tree` |
| Terminal (host shell, agent terminal stream) | P2 | `/api/host-terminal` WebSocket; `agent.terminal.output` |
| Review pane (Git): Uncommitted / Branch / Last turn, stage, revert, commit, branches, worktrees | P3 | HTTP `/api/git/*` |
| Create PR via `gh` on the host, generate commit message | P3 (stretch) | Runs on the host, not the phone |
| Routines (cron): list, run history, pause, resume, edit, delete | P3 | `cron.manage`, `cron.changed` |
| Agents: roster, per-agent Bot Chat, profiles switching | P3 | `profiles.*`, Bot Mode |
| Inbox | P3 | `inbox.list`, `inbox.read` |
| Artifacts / Library gallery | P3 | Download through the owning session's machine |
| Capabilities: skills browse/install/toggle, tools, toolsets | P2 (browse), P3 (manage) | `skills.manage`, `tools.list`, `toolsets.list` |
| Capabilities: MCP servers, plugins | P3 | `mcp.servers.*`, `plugins.manage` |
| Settings: config fields, reasoning display, language | P3 | `config.get`, `config.set` |
| Providers, API keys, custom endpoints | P3 | Browser-based provider OAuth is opened in the phone browser |
| Voice: push-to-talk, spoken replies | P4 | `/api/audio/*`, `voice.*` events; no cloud speech |
| Subagent roster and spawn tree view | P4 | `subagent.*` events, `spawn_tree.*` |
| Group chats (rooms where several agents deliberate) | P4 | `groups.*` |
| Command Center (orchestration, maintenance) | P4 (read-mostly) | |
| Machines: multiple saved connections, union agent roster | P1 one connection, P4 many | |
| Messaging channels and Webhooks setup pages | P4 | Host administration; low value on a phone |
| Memory graph (Starmap) | P4 (read-only) or Out | Visual; decide on resume |
| Export / import an agent file, backups | P4 | File moves between phone and host |
| UI language switcher | P4 | English first, Android resources after |
| Share target (send text/files to Hermes), home widget | P4 | Phone-native additions with no Desktop twin |
| Quick Entry hotkey, HUD mode, tray/minimize, global shortcuts | Out | Desktop OS integrations |
| Tabs, multi-window, pop-out, layout editor, command palette, rebindable keys, zoom | Out | Desktop windowing; Dialup uses phone navigation and search instead |
| Computer use / display lease / VNC (`display.*`), in-app browser and preview bridges (`preview.*`, `window.read`, `device.*`, `terminal.read`) | Out | Bridges into the Desktop machine's own screen; Dialup does not advertise server-request support for them |
| Credential vault prompts (`vault.*`) | Out for now | Sensitive; revisit after P3 |
| Local Models (on-device llama.cpp runtime) | Out | Host-side feature; models stay on the host |
| Pets, themes/skins, design system | Out for v1 | Cosmetic; Dialup follows Android theming |
| Hermes Cloud connections, subscription/billing/free-tier, shared usage metrics (`shared_metrics.*`, `subscription.*`, `free_tier.*`) | Out | Nous accounts and telemetry conflict with self-hosting and openness; Dialup sends no telemetry |
| SSH connection kind | Out | Not needed; direct URL over a private network |
| Desktop plugin SDK (ESM plugins in the app) | Out | Server-side `plugin.<id>.*` RPC and `plugin.card` events are optional P4 |
| Push and notifications: Webapp service-worker notifications, `notification.show`, Hermes Mobile relay | Out | **No push features.** Live updates only while the app is open |

### 4.3 Phases

**Phase 1 — Core conversation**
- Connect: first-run screen for backend URL and sign-in; health check (`/api/status`); reconnect with backoff and visible state (B6 work reused).
- Chat: streamed replies, inline collapsible tool cards, reasoning and todo views, stop, steer, queued input.
- Sessions: list with search, create, open, resume, history; sessions are shared with Desktop and CLI; reconnect replays missed events (`client.hello`).
- Approvals and clarifications answered inline.
- Simple-mode layout as the phone default.

**Phase 2 — Workspace**
- Files: project tree, view, edit text, rename, create folders, upload and download.
- Terminal: host shell in a phone-friendly view, several terminals, agent terminal output, send selection to chat.
- Model picker, slash commands, path completion, skills and tools browsing, rewind/edit/regenerate, sudo/secret prompts.

**Phase 3 — Review and management**
- Git review (Uncommitted, Branch, Last turn), stage/revert/commit, branches, worktrees.
- Routines, Inbox, Artifacts/Library, Agents and profiles, Capabilities management (skills, MCP, plugins), Settings and providers.
- Attachments: images and files from the phone, including camera photos.

**Phase 4 — Voice and extras**
- Push-to-talk dictation and spoken replies via the backend's speech routes or on-device engines; no cloud speech service.
- Subagent view, group chats, Command Center, multiple machines, messaging/webhooks pages, export/import, language switcher, share target, widget.

**Non-goals:** iOS, push notifications, bundling a Python runtime on the phone, Nous branding, Nous accounts or Hermes Cloud, a WebView copy of the Desktop UI.

## 5. Transport and authentication

### 5.1 Recommendation

**Target the gateway-hosted Webapp backend** (the Hermes gateway with its Webapp listener, default port **9120**), because it serves everything Desktop 1.x uses: the `hermes-gateway-v1` JSON-RPC socket plus the file, Git, terminal and audio HTTP routes. The old standalone `hermes serve` / dashboard on port 9119, which the B1–B6 code targeted, is **deprecated** in 1.x ([Desktop docs](https://hermesagent.com/docs/user-guide/desktop), troubleshooting and remote-backend sections). The OpenAI-compatible API server (port 8642) remains a portable chat fallback; it has no file, terminal or Git surface and cannot attach to sessions owned by other surfaces ([API server docs](https://hermesagent.com/docs/user-guide/features/api-server)).

### 5.2 Surfaces (from upstream source at the pin; not yet tested from a phone)

| Desktop feature | Backend surface |
|---|---|
| Chat, sessions, approvals, models, skills, tools, cron, profiles, projects, groups, inbox | JSON-RPC over WebSocket `/api/ws`, subprotocol `hermes-gateway-v1`, one-use ticket in the URL. Generated contract: [gateway-contract.openrpc.json](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/apps/shared/src/gateway-contract.openrpc.json) (OpenRPC 1.3.2, `info.version` "1", 268 methods, 59 with their own canonical wire models, 20 server-to-client request types, 80 notification types). |
| File browser | HTTP `/api/fs/list`, `/api/fs/read-text`, `/api/fs/write-text`, `/api/fs/rename`, `/api/fs/download`, `/api/files/*` |
| Terminal | WebSocket `/api/host-terminal`, ticket from `POST /api/webapp/socket-ticket?socket=host-terminal` |
| Git review | HTTP `/api/git/status`, `/api/git/review/*`, branches, worktrees |
| Voice | HTTP `/api/audio/transcribe`, `/api/audio/speak`; voice events on the socket |
| Auth | Section 5.3 |

**How the socket behaves in 1.x** ([tui_gateway/AGENTS.md](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/tui_gateway/AGENTS.md), [programmatic-integration docs](https://hermesagent.com/docs/developer-guide/programmatic-integration)):

- The socket sends `gateway.ready`, and the client negotiates the wire from it. A client sends `client.capabilities` (including whether it can answer server-to-client requests), reads `runtime.describe` (capabilities, `session_create` sources and parameters) **before** `session.create`, and on reconnect sends one `client.hello` carrying per-session watermarks to get all missed events plus open approvals in one reply.
- Session methods (`session.*`, `prompt.*`, `message.*`, `approval.*`, `cron.*`, `config.*`, `inbox.*`, `groups.*`, …) are served by the **session authority**. Other methods reach an older handler only for a ticket with the full interactive grant, and some (for example `session.delete`, `session.title`, `session.close`) are refused with `-32601` on the shared gateway. Rule from upstream: treat `-32601` as "not available here".
- `session.create` takes a `source` policy label and an optional `client {name, version}` attribution label ("my-client" style); Hermes grants nothing because of it. Dialup should send `client: {name: "hermes-dialup"}` if the owner lists `client` in `session_create.parameters`.
- Several clients can attach to one live session at once; Desktop and phone see the same stream.
- Plugins can add `plugin.<id>.*` methods; an owner that supports them lists `plugin-rpc-v1` in `runtime.describe`.

### 5.3 Authentication (answers the v3.1 open question)

Upstream source shows a non-browser client **can** sign in. The gateway implements RFC 8252 (OAuth for native apps) for exactly this ([routes.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/dashboard_auth/routes.py), [native_flow.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/dashboard_auth/native_flow.py)):

1. Phone makes a PKCE pair and opens `GET /auth/native/authorize?code_challenge=…&code_challenge_method=S256&redirect_uri=http://127.0.0.1:<port>/…&state=…` (loopback IP literal, not `localhost`). For the built-in username/password provider it redirects to the backend's `/login` form.
2. After sign-in the backend redirects to the loopback URI with a one-time code (valid 120 s).
3. Phone redeems it at `POST /auth/native/token {code, code_verifier}` and gets `{access_token, refresh_token, token_type: "Bearer", expires_at, provider, user_id}` in JSON, no cookie. `POST /auth/native/refresh {refresh_token}` rotates it.
4. With the bearer, the phone mints a 30 s single-use socket ticket: `POST /api/auth/ws-ticket` → `{ticket, ttl_seconds}`, then opens `/api/ws` with the ticket. A new ticket is minted for every (re)connect.

On a Webapp behind the sign-in gate, tokens from a browser login do not work as bearers; only tokens this listener gave a native app, or the deployment session token ([webapp_sign_in.py](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/hermes_cli/webapp_sign_in.py)). So Dialup must use the native flow, not copy a browser cookie.

Provider options for the user's backend ([Webapp auth docs](https://hermesagent.com/docs/user-guide/features/webapp-auth)): username/password (`hermes webapp password`, simplest for a private network), the deployment session token (`HERMES_DASHBOARD_SESSION_TOKEN`, a static secret accepted as a bearer, no refresh), self-hosted OIDC, or Nous OAuth. Dialup supports the first three; Nous OAuth is not a requirement. Whether the app can run the loopback redirect (a tiny in-app listener on `127.0.0.1`, or intercepting the redirect inside a WebView/Custom Tab) is an Android design item for R0.

Old assumption removed: the B1–B6 ticket route `POST /api/ws-ticket` and `?token=` URL do not exist in 1.x; the ticket route is `/api/auth/ws-ticket` and the URL parameter is `ticket`.

### 5.4 The Hermes-coupling tradeoff, stated honestly

This is still Hermes-specific, but less of a moving target than v3.1 said. In 1.x the gateway protocol is **documented** as one of three supported ways to drive Hermes from external programs (ACP, TUI gateway JSON-RPC, API server), the wire contract is generated from typed models into a versioned OpenRPC file (`info.version` "1", `additionalProperties: false` on params), features are discoverable at runtime (`runtime.describe`, `gateway.capabilities`), and upstream tells clients to build on what the gateway serves and treat `-32601` as "not available". What we did **not** find is a compatibility or deprecation promise: the same docs say some methods have "no owner decision yet", a stricter rule for deep truncation arrives "next release". So coupling remains a risk. Mitigations:

- Treat the generated OpenRPC contract as the protocol source of truth; pin the release and commit and diff the contract on each upgrade (`check-compat.sh`).
- Gate every optional feature on `runtime.describe` capabilities and handle `-32601` by hiding the feature, never crashing.
- Put every backend call behind a small interface per feature area (chat, sessions, files, terminal, Git), so a change or a different agent only touches one adapter.
- Use the API server for chat where it is enough, and prefer open formats at the edges: OpenAI-compatible chat, MCP for tools, plain-file skills.

**Which parts can use stable open APIs**

| Part | Open API available? |
|---|---|
| Chat streaming, tool display | Yes: OpenAI Chat Completions / Responses formats on the API server. |
| Sessions and history | Partly: the API server's `/api/sessions` is documented but Hermes-specific; sessions can also be cached on the phone. |
| Approvals, stop, steer | No open standard; Hermes-specific on either surface. |
| Files, terminal, Git, routines, profiles | No open standard; Desktop/Webapp backend only. |
| Tools | MCP, where the agent exposes it. |
| Skills | Plain-file Markdown skills. |

### 5.5 To confirm on resume (record results in `docs/PROTOCOL.md`)

| Question | How to verify |
|---|---|
| Does the native bearer flow (5.3) work end to end with a username/password backend over the private network? | Script steps 1–4 against a test backend; open `/api/ws` with the ticket. |
| Does a ticket from `/api/auth/ws-ticket` carry the full interactive grant, or only the canonical session methods? | Call a non-canonical method (for example `projects.tree`, `skills.manage`) and an account-wide one; note which return `-32601`. |
| Do `/api/fs/*`, `/api/git/*`, `/api/audio/*` accept the native bearer (header), or only a browser cookie? Which ticket route does `/api/host-terminal` accept for a bearer client? | List a folder, fetch Git status, open the terminal socket. |
| How are rename, archive, delete, pin and branch done on the shared gateway? | Check `session.mutate` params in the OpenRPC contract and try each. |
| Session sharing with Desktop/CLI chats | Open a Desktop session from the phone and send a turn. |
| Reconnect and replay after the phone changes networks | Drop the socket mid-turn, reconnect, send `client.hello`, confirm no duplicates or gaps. |
| Does a bearer from the password provider survive a backend restart? | Restart the gateway and refresh (upstream records native token digests across restarts). |

## 6. Live updates

No push features and no notification infrastructure. While the app is open it receives live updates over its open connections, like Desktop. When the app is closed or in the background, nothing is delivered; the user sees what happened on the next open, from session history and `client.hello` replay. The Webapp's service-worker notifications, the `notification.show` event as an OS notification, and the Hermes Mobile relay are all out of scope.

## 7. Hermes-only dependencies and replacements

Hermes going closed, or changing its APIs, is treated as a project risk. Keep each dependency behind a small interface.

| Dependency | Used for | Replacement if Hermes went closed |
|---|---|---|
| Gateway `/api/ws` JSON-RPC (`hermes-gateway-v1`) | Chat, sessions, approvals, skills, routines, profiles | OpenAI-compatible chat for conversation; another open agent with a remote API, e.g. Block's **Goose**, behind the same adapter. |
| Native sign-in (`/auth/native/*`) and socket tickets | Authentication | Bearer token or mTLS in front of any replacement backend; the sign-in screen is the only part that changes. |
| Gateway file, Git and terminal routes | File browser, Git review, terminal | Standard protocols to the same host: SFTP/SSH for files, an SSH shell for the terminal, Git over SSH. More setup, but no Hermes needed. |
| Hermes API server (`/v1/chat/completions`, `/v1/responses`) | Portable chat fallback | Any OpenAI-compatible server or agent front end. |
| Hermes sessions | Session list and history | Store sessions on the phone (Room) and replay history to a stateless OpenAI endpoint. |
| Hermes skills | Skills browser | Plain-file skills (Markdown skill folders) in the user's own repo. |
| Hermes tools exposed to the model | Agent capabilities | Tools served over **MCP**, which other agents also support. |
| Backend speech endpoints | Push-to-talk, spoken replies | On-device speech engines, or a self-hosted Whisper/TTS server. |
| Private-network access (tailnet) | Reachability | Any private network or VPN the user controls. |

## 8. Existing B1–B6 code against Hermes 1.x

The B1–B6 Kotlin code (shell, connect screen, ticket client, WebSocket/JSON-RPC layer, sessions, chat streaming, reconnect) was written against upstream `979ca57a5` of 2026-08-18, before the 1.0 redesign. What is wrong or stale:

| Code | State | Rework on resume |
|---|---|---|
| `ui/`, `nav/`, `theme/`, connection banner, error screen, `ConnectionMonitor` | Reusable | Extend for workspace screens; add Simple-mode session list and drawer navigation. |
| `data/net/TicketClient.kt` | Calls `POST {httpUrl}/api/ws-ticket` with no sign-in | **Replace**: native RFC 8252 sign-in (5.3), bearer storage in Android Keystore, `POST /api/auth/ws-ticket`, token refresh. |
| `data/net/GatewayClient.kt`, `Rpc.kt` | Connects to `wsUrl?ticket=…`; v2.0 method and event names | Offer the `hermes-gateway-v1` subprotocol; handle `gateway.ready`; send `client.capabilities` and `runtime.describe` before `session.create`; add `client.hello` replay; answer server requests; regenerate types from the pinned OpenRPC contract. |
| `data/net/state/GatewayConnectionStore.kt` | Builds `$gatewayUrl/api/ws?token=…&profile=default` | Use the ticket from 5.3; profile selection goes through the profile-aware connection, not a query default. |
| `data/net/GatewayRepository.kt` | Sessions return empty lists; chat is **mock streaming** | Wire to real `session.list`, `session.resume`, `prompt.submit` and the 1.x event stream. |
| `data/config/GatewayConfigRepository.kt` | Default URL is empty (no prefilled host); the deprecated port 9119 was removed in the OPSEC cleanup | Add saved sign-in settings (backend URL, provider) and default new connections to port 9120 in the connect screen. |
| New | — | Native sign-in, files, terminal, Git, skills, routines, inbox, agents, attachments, voice screens and their adapters. |

`extract-proto.sh` can generate Kotlin types from the upstream OpenRPC contract; `check-compat.sh` should diff that contract against the pinned version.

## 9. Unchanged from v2.0

Stack (Kotlin, Jetpack Compose, OkHttp, Hilt, Room, Android Keystore), minSdk 26, pure FLOSS with no Google Play Services, self-hosted F-Droid repository plus GitHub Releases, APK under 30 MB, phone-first native UI, credentials encrypted at rest, TLS verification on. Design language notes stay in `NOUS_DESIGN_GUIDE.md`. This remains a community project with no official status.

## 10. Milestones on resume

- **R0 — Verify:** run the section 5.5 checks; pin the upstream version and OpenRPC contract in `docs/UPSTREAM.md`; decide the loopback-redirect approach on Android.
- **R1 — Phase 1:** native sign-in, connect, chat, sessions, approvals, replay on the current backend.
- **R2 — Phase 2:** files, terminal, model picker, slash commands, skills browse, rewind/edit.
- **R3 — Phase 3:** Git review, routines, inbox, agents, artifacts, capabilities management, attachments.
- **R4 — Phase 4 and release:** voice, extras; signing, F-Droid metadata, APK.

---

End of specification (v3.2).
