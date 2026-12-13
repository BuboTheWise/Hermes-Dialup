# Project Specification: Hermes Dialup — Android Client
(Community downstream of NousResearch/hermes-agent)

Document version: **3.3** (revises v3.2 of 2026-12-12; supersedes v2.0 of 2026-08-10)
Date: 2026-12-12

**Upstream pin:** Hermes Agent **v1.0.2** (commit `750c82d8c6ea29fe0d431cd71d4baef86692eb64`, published 2026-12-11), the latest 1.x release when this revision was written. See [docs/UPSTREAM.md](docs/UPSTREAM.md).

**Status: PAUSED at milestone B6** (commit `84bae20`, 2026-12-04). No feature work until a resume trigger in section 3 fires.

**Core goal:** get as close to Hermes Desktop as we can on an Android device. **Core principles:** Android only, and openness (MIT, no Google services, F-Droid compatible install, no extra infrastructure).

**Required feature (v3.3):** the Hermes **Kanban board** must work in Dialup, as a native screen on the board's REST API, built in Phase 1 (section 11). A small plugin-screen extension point carries it; Kanban is its first and only implementation, and the plugin store, browser and runtime are out of scope.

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
3. The Webapp proves unusable on a phone for real Desktop-workspace tasks (chat, approvals, the Kanban board, files, terminal, battery).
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
| **Kanban board** (Desktop plugin, off by default there): boards, columns, task cards, details, comments, create, move, edit, live refresh | **P1, required** | Plugin REST API `/api/plugins/kanban/*` plus its `/events` socket, not the gateway socket; native screen, section 11 |
| Kanban extras: task log tail and runs, dependency links, attachments, bulk actions, board create/rename/archive, delete task | P3 | Same API, section 11.5 |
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
| Desktop plugin SDK (ESM plugins in the app), plugin store, browser, install and update | Out | Replaced by a small compile-time **plugin screen** extension point that maps to a server plugin's `/api/plugins/<name>` namespace (section 11.8); Kanban is its only implementation. Server-side `plugin.<id>.*` RPC and `plugin.card` events remain optional P4 |
| Other Desktop plugins (anything but Kanban) | Out | Each would need its own spec entry and a compiled-in screen |
| Push and notifications: Webapp service-worker notifications, `notification.show`, Hermes Mobile relay | Out | **No push features.** Live updates only while the app is open |

### 4.3 Phases

**Phase 1 — Core conversation**
- Connect: first-run screen for backend URL and sign-in; health check (`/api/status`); reconnect with backoff and visible state (B6 work reused).
- Chat: streamed replies, inline collapsible tool cards, reasoning and todo views, stop, steer, queued input.
- Sessions: list with search, create, open, resume, history; sessions are shared with Desktop and CLI; reconnect replays missed events (`client.hello`).
- Approvals and clarifications answered inline.
- Simple-mode layout as the phone default.
- **Kanban board** (section 11): board picker, columns and cards, task details and comments, create, move, edit, archive, live refresh while open. It needs only sign-in and the plugin REST API, so it does not wait for the chat screens; a development team may build it in parallel with the rest of Phase 1.

**Phase 2 — Workspace**
- Files: project tree, view, edit text, rename, create folders, upload and download.
- Terminal: host shell in a phone-friendly view, several terminals, agent terminal output, send selection to chat.
- Model picker, slash commands, path completion, skills and tools browsing, rewind/edit/regenerate, sudo/secret prompts.

**Phase 3 — Review and management**
- Git review (Uncommitted, Branch, Last turn), stage/revert/commit, branches, worktrees.
- Routines, Inbox, Artifacts/Library, Agents and profiles, Capabilities management (skills, MCP, plugins), Settings and providers.
- Attachments: images and files from the phone, including camera photos.
- Kanban extras: task log tail and run detail, dependency links, attachments, bulk actions, delete, board create/rename/archive (section 11.5).

**Phase 4 — Voice and extras**
- Push-to-talk dictation and spoken replies via the backend's speech routes or on-device engines; no cloud speech service.
- Subagent view, group chats, Command Center, multiple machines, messaging/webhooks pages, export/import, language switcher, share target, widget.

**Non-goals:** iOS, push notifications, bundling a Python runtime on the phone, Nous branding, Nous accounts or Hermes Cloud, a WebView copy of the Desktop UI, a general plugin ecosystem (store, browser, install, third-party plugin code or JS runtimes; section 11.8).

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
| Kanban board | HTTP `/api/plugins/kanban/*` (boards, board snapshot, tasks, comments) and WebSocket `/api/plugins/kanban/events`; a bundled plugin API, not part of the gateway socket. Section 11 |
| Plugin availability | HTTP `GET /api/dashboard/plugins` (manifest list with `has_api`) |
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

Plugin sockets (the Kanban `/events` stream) use a separate one-use ticket, `POST /api/webapp/socket-ticket?socket=plugin&plugin=<name>` with the bearer, offered as the WebSocket subprotocol `hermes-plugin-ticket.<ticket>` (section 11.3). Plugin REST routes accept the same bearer as the other `/api/*` routes.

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
| Kanban: bearer on `/api/plugins/kanban/*`, plugin-ticket and `?token=` on `/events`, plugin list endpoint, OpenAPI availability, `GET /board` cost | See the list in section 11.11. |

## 6. Live updates

No push features and no notification infrastructure. While the app is open it receives live updates over its open connections, like Desktop. When the app is closed or in the background, nothing is delivered; the user sees what happened on the next open, from session history and `client.hello` replay. The Webapp's service-worker notifications, the `notification.show` event as an OS notification, and the Hermes Mobile relay are all out of scope.

The Kanban screen follows the same rule: its `/events` socket (and the polling fallback) run only while that screen is open; nothing is delivered in the background (section 11.7).

## 7. Hermes-only dependencies and replacements

Hermes going closed, or changing its APIs, is treated as a project risk. Keep each dependency behind a small interface.

| Dependency | Used for | Replacement if Hermes went closed |
|---|---|---|
| Gateway `/api/ws` JSON-RPC (`hermes-gateway-v1`) | Chat, sessions, approvals, skills, routines, profiles | OpenAI-compatible chat for conversation; another open agent with a remote API, e.g. Block's **Goose**, behind the same adapter. |
| Native sign-in (`/auth/native/*`) and socket tickets | Authentication | Bearer token or mTLS in front of any replacement backend; the sign-in screen is the only part that changes. |
| Gateway file, Git and terminal routes | File browser, Git review, terminal | Standard protocols to the same host: SFTP/SSH for files, an SSH shell for the terminal, Git over SSH. More setup, but no Hermes needed. |
| Hermes API server (`/v1/chat/completions`, `/v1/responses`) | Portable chat fallback | Any OpenAI-compatible server or agent front end. |
| Kanban plugin API (`/api/plugins/kanban/*`, `/events`) | Kanban board | Behind a `KanbanRepository` interface. The data is a plain SQLite file with a JSON CLI (`hermes kanban list --json`) and board export, so a read-only CLI tier and any replacement board backend need only a new repository implementation; browser hand-off to `/kanban` is the last resort (section 11.9). |
| Plugin list (`/api/dashboard/plugins`) | Deciding whether a plugin screen is offered | Probe the plugin's own route; or treat the screen as available and handle `404 Plugin not found`. |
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
| New | — | Native sign-in, **Kanban screen and the plugin-screen extension point (section 11)**, files, terminal, Git, skills, routines, inbox, agents, attachments, voice screens and their adapters. |

`extract-proto.sh` can generate Kotlin types from the upstream OpenRPC contract; `check-compat.sh` should diff that contract against the pinned version.

## 9. Unchanged from v2.0

Stack (Kotlin, Jetpack Compose, OkHttp, Hilt, Room, Android Keystore), minSdk 26, pure FLOSS with no Google Play Services, self-hosted F-Droid repository plus GitHub Releases, APK under 30 MB, phone-first native UI, credentials encrypted at rest, TLS verification on. Design language notes stay in `NOUS_DESIGN_GUIDE.md`. This remains a community project with no official status.

## 10. Milestones on resume

- **R0 — Verify:** run the section 5.5 checks, including the Kanban items in 11.11; pin the upstream version and OpenRPC contract in `docs/UPSTREAM.md`; decide the loopback-redirect approach on Android.
- **R1 — Phase 1:** native sign-in, connect, chat, sessions, approvals, replay on the current backend; and the **Kanban board** (section 11: `PluginApi`, `KanbanRepository`, minimum feature set 11.7, acceptance criteria 11.10). Kanban depends only on sign-in and HTTP, so it can ship as soon as R1's sign-in works, before chat is finished.
- **R2 — Phase 2:** files, terminal, model picker, slash commands, skills browse, rewind/edit.
- **R3 — Phase 3:** Git review, routines, inbox, agents, artifacts, capabilities management, attachments, Kanban extras.
- **R4 — Phase 4 and release:** voice, extras; signing, F-Droid metadata, APK.

---

## 11. Kanban board and the plugin extension point (new in v3.3)

**Requirement (2026-12-12): the Hermes Kanban board must work in Dialup, if reasonably possible.** The board is where multi-agent work is created, assigned and watched, so phone access to it is treated as core, not optional. Kanban is the first and only required plugin screen. A small extension point is specified so a later plugin screen has a place to go, but this project does not copy Hermes's plugin store, browser or runtime (11.8).

Source of everything below: upstream `hermes-agent` at current main ([fa5918bf](https://github.com/NousResearch/hermes-agent/commit/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710)), read from code only; **nothing here has been run from a phone** (checks in 11.11). The files cited also exist at the spec pin v1.0.2 (`750c82d8`, line numbers shift by about 80). Line references below are to fa5918bf.

### 11.1 What the board is on the server

| Fact | Evidence |
|---|---|
| The board's REST and live-event backend is a **bundled plugin API**, `plugins/kanban/dashboard/plugin_api.py` (1927 lines, 47 HTTP routes and one WebSocket), a FastAPI router mounted at `/api/plugins/kanban/`. Every handler is a thin wrapper over core `hermes_cli.kanban_db`, the same code the CLI and the gateway `/kanban` command use. | [plugin_api.py L1-L8, L44](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1-L8); manifest `plugins/kanban/dashboard/manifest.json` (`"api": "plugin_api.py"`) |
| The data is the SQLite file `kanban.db` in the Hermes home (one DB per board). | Parent facts; `kbc.connect(board=…)`, [L132-L139](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L132-L139) |
| Hermes Desktop's board is a **client of the same router**: the Desktop plugin says it reuses "the existing `plugins/kanban/dashboard/plugin_api.py` REST router through `ctx.rest` (namespace-scoped to `/api/plugins/kanban`). No new backend, no core edits." | [apps/desktop/src/plugins/kanban/plugin.tsx L1-L10](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/apps/desktop/src/plugins/kanban/plugin.tsx#L1-L10) |
| The Desktop plugin ships **off by default** (`defaultEnabled: false`, a Desktop/Webapp client setting). That flag does **not** gate the server API. | [plugin.tsx L8-L10, L85](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/apps/desktop/src/plugins/kanban/plugin.tsx#L85) |

### 11.2 Does it survive the dashboard removal? (judgement: very likely)

What upstream is deprecating is the **old dashboard command and its React SPA**, `hermes dashboard` and the `web/` folder (a Vite app with its own `web/src/plugins/` loader). The deprecation text says "the gateway's Webapp (`hermes webapp`) and Hermes Desktop replace it" ([hermes_cli/subcommands/dashboard.py L17-L24](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/subcommands/dashboard.py#L17-L24)).

- **The kanban backend is not in `web/`.** It lives in `plugins/kanban/` and imports only core modules (`hermes_cli.kanban_db`, `kanban_workflow`, …). The old SPA's bundled kanban tab (`plugins/kanban/dashboard/dist`) dies with the old SPA; the router does not.
- **The Webapp reuses the dashboard's server module, not the SPA.** `hermes_cli/webapp.py` states the browser surface "shares Hermes' hardened dashboard server" and "never creates a second HTTP/WebSocket stack" ([L1-L8](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/webapp.py#L1-L8)); the gateway's listener on port 9120 mounts that same app ([gateway/webapp_listener.py L1-L12](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/gateway/webapp_listener.py#L1-L12)). The plugin routes are mounted by that shared app (`_mount_plugin_api_routes`, [web_server_dashboard.py L1305-L1332](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server_dashboard.py#L1305-L1332); called at [web_server.py L898](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server.py#L898)), and the new Desktop/Webapp board depends on them.
- **Judgement:** the router and the `/api/plugins/kanban/` namespace are very likely to outlive `hermes dashboard`, because removing them would break Desktop's own board. The realistic ways it changes are a rename or reshaping of the namespace, or a move of the board onto the gateway's JSON-RPC (a `plugin.<id>.*` method family, `plugin-rpc-v1`). Both are handled by the adapter and fallback in 11.7. Nobody upstream has announced either; this is our estimate, not a promise.

### 11.3 Is it served on port 9120, behind the sign-in Dialup already uses? (yes, per code)

- **Reachability.** The Webapp listener and the plugin router are the same FastAPI app. The runtime gate sits on the app: every `/api/plugins/<name>/…` request is checked ([web_server.py L429-L458](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server.py#L429-L458)). It is **not** limited to the old dashboard port.
- **HTTP auth.** `/api/*` routes demand a bearer or session cookie ([dashboard_auth/middleware.py L335-L344](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/dashboard_auth/middleware.py#L335-L344)). The native RFC 8252 bearer from section 5.3 is verified by `verify_bearer` on every such route, with `Authorization: Bearer <access_token>`. The plugin routes carry no extra auth of their own, so they accept the same token as `/api/fs/*` and the rest (confirm in 11.11).
- **Live events socket auth.** `/api/plugins/kanban/events` is a WebSocket that authorises with the dashboard's canonical check ([plugin_api.py L93-L99, L1882-L1887](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1882-L1887)): `?ticket=`, `?token=` or a plugin ticket. A non-browser client with no `Origin` header may present either of:
  1. **Preferred:** a one-use **plugin ticket**: `POST /api/webapp/socket-ticket?socket=plugin&plugin=kanban` (bearer), then dial with subprotocols `hermes-plugin-v1, hermes-plugin-ticket.<ticket>` ([webapp.py L332-L363](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_routers/webapp.py#L332-L363); [web_server_dashboard.py L1086-L1101](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server_dashboard.py#L1086-L1101)). A ticket is single use, 30 s, and opens only that plugin socket, so it is not logged as a long-lived secret.
  2. **Fallback:** the bearer access token as `?token=`; accepted on the Webapp only when it is a token the listener gave a native app ([web_server_chat.py L204-L228](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server_chat.py#L204-L228)). A token in a URL can end up in proxy logs, so use this only if the ticket route refuses.
- **Gaps and risks.** (a) Neither socket path has been tried from a non-browser client. (b) The plugin gate also refuses a request outright with `404 {"detail": "Plugin not found"}` for a plugin that is disabled ([web_server.py L429-L458](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server.py#L429-L458)); that 404 appears only after authentication, so it is also a safe "not enabled" signal. (c) Writes are attributed to the signed-in user's display name, never an e-mail address; with the deployment session token the client-supplied `author` is kept ([plugin_api.py L56-L88](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L56-L88)), so Dialup sends the user's chosen name there.

### 11.4 Server-side enablement

- The router is mounted only if the plugin passes the trust gate: a **bundled** plugin like kanban is on unless it appears in `plugins.disabled`; a user-installed one must be in `plugins.enabled` ([web_server_dashboard.py L1000-L1020](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server_dashboard.py#L1000-L1020)). Nothing else has to be switched on. Desktop's off-by-default switch is client-side and unrelated.
- **Manifest check** (the extension point's enable test): `GET /api/dashboard/plugins` returns the discovered dashboard plugins that are not user-hidden and not refused by consent, each with `name`, `label`, `version`, `has_api`, `source` ([dashboard_ui.py L111-L122](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_routers/dashboard_ui.py#L111-L122); entry fields at [web_server_dashboard.py L618-L632](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/web_server_dashboard.py#L618-L632)). A plugin screen is **available** when an entry with its id and `has_api: true` is present. If the list call itself fails (older or changed backend), probe the plugin's own cheapest route (`GET /api/plugins/kanban/boards`): 200 means available, 404 `Plugin not found` means not enabled.
- Dialup cannot and does not enable plugins. When unavailable it says so and tells the user to enable the plugin on the host.

### 11.5 REST contract (what Dialup calls)

All routes are under `/api/plugins/kanban` and accept `?board=<slug>` (omit = the host's active board). Always send `board` explicitly: the server's "current board" is shared state with the CLI. 4xx bodies are `{"detail": "<message>"}` and are shown to the user as-is. Routes: [plugin_api.py](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py).

| Need | Call | Body → response (abridged) | Phase |
|---|---|---|---|
| List boards | `GET /boards` ([L1489](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1489)) | → `{boards: [{slug, name, description, icon, color, is_current, total, counts{status:n}, default_workdir, project_name…}], current}` | P1 |
| Columns and legal moves | `GET /workflow` ([L1705](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1705)) | → ordered columns (`triage, todo, scheduled, ready, running, blocked, review, done`, each with label, icon, `drag_target`) and the allowed manual transitions, from `kanban_workflow.DEFAULT_WORKFLOW` ([kanban_workflow.py L114-L138](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/kanban_workflow.py#L114-L138)). Use it to build the UI instead of hard-coding. | P1 |
| Board snapshot | `GET /board?board=&include_archived=&tenant=` ([L404](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L404), builder [L335-L398](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L335-L398)) | → `{columns: [{name, tasks: [Task + link_counts, comment_count, progress{done,total}, latest_summary (200-char preview), current_run_started_at, warnings, diagnostics]}], tenants, assignees, latest_event_id, now}` | P1 |
| Task detail | `GET /tasks/{id}?board=` ([L424](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L424)) | → `{task, comments[{id, author, body, created_at}], events[], attachments[], links{parents, children}, link_tasks[], child_results[], runs[]}` | P1 |
| Create | `POST /tasks` ([L480](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L480)) | `{title, body?, assignee?, priority?, tenant?, triage?, parents?[]}` → `{task, warning?}`; show `warning` (no dispatcher running) | P1 |
| Move / edit | `PATCH /tasks/{id}` ([L739](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L739)) | `{status?, assignee?, priority?, title?, body?, result?, block_reason?, summary?}` → `{task}`. `400` for a refused verb (`running` cannot be set by hand), `409` with a message naming the parent tasks that block a move to `ready`/`done`/`review` | P1 |
| Comment | `POST /tasks/{id}/comments` ([L849](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L849)) | `{body, author?}` → `{ok: true}` | P1 |
| Assignee picker | `GET /assignees` ([L1295](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1295)) | → `{assignees: [{name, …}]}` | P1 |
| Live events | `WS /events?board=<slug>&since=<id>` ([L1882](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1882)) | server frames `{events: [{id, task_id, run_id, kind, payload, created_at}], cursor}` (up to 200 per frame, 0.3 s server poll, [L1780](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1780), [L1839-L1853](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L1839-L1853)); client messages are ignored. Board is pinned at connect; open a new socket on board change. Without `since` it starts at the tail; `since=0` replays everything. An archived or deleted board closes the socket with 1008. | P1 |
| Archive, delete task | `PATCH /tasks/{id} {status:"archived"}`; `DELETE /tasks/{id}` ([L766](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L766)) | `{deleted: true, task_id}` | P1 archive, P3 delete |
| Task log tail, runs | `GET /tasks/{id}/log?tail=`, `GET /runs/{id}` | worker log text, run record | P3 |
| Links | `POST /links`, `DELETE /links?parent_id=&child_id=` | parent/child dependency edit | P3 |
| Bulk, dispatch nudge, reclaim, reassign, specify, diagnostics, stats | `POST /tasks/bulk`, `POST /dispatch`, … | orchestration helpers | P3 (as wanted) |
| Attachments | `GET/POST /tasks/{id}/attachments`, `GET /attachments/{id}` | multipart upload, 25 MB cap ([kanban_db.py L137](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/hermes_cli/kanban_db.py#L137)) | P3 |
| Board admin | `POST/PATCH/DELETE /boards…` | create, rename, archive a board | P3 |

**Not used and never to be used by Dialup:** `POST /boards/{slug}/switch` (changes the host's shared active board), board `export`/`import` (host file paths), `home-subscribe` (messaging channels), model overrides, orchestration settings and profile editing, which are host administration.

The `stored_path` and worker-log `path` fields are absolute host paths; the app does not display or store them.

### 11.6 Multi-board

Boards are a first-class part of the API: `GET /boards` lists them with counts, and every other route takes `?board=` ([L46, L107-L121](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/plugins/kanban/dashboard/plugin_api.py#L107-L121); unknown slug gives 404, archived 404, malformed 400). Desktop picks the board client-side (a stored slug) and only calls `/boards/{slug}/switch` to keep the CLI in step; Dialup does the same minus the switch call. The board picker is a top-bar dropdown showing each board's name and live-card total; the last-used slug is stored on the phone per connection.

### 11.7 Recommended approach: native Kanban screen on the REST API (not a WebView)

| | Native screen on the REST API (chosen) | WebView of the Webapp's `/kanban` |
|---|---|---|
| Value for effort | About 15 calls and a few screens; no new runtime | Least code on day one |
| Closeness to Desktop | Same data, same columns, same moves; a phone layout | Desktop layout in a small viewport; the Webapp's menu bug (upstream [#166985](https://github.com/NousResearch/hermes-agent/issues/166985), fix [#167887](https://github.com/NousResearch/hermes-agent/pull/167887) still open) hides the board until the URL is typed |
| Sign-in | Reuses the native bearer (5.3) | Needs the browser login inside the WebView, separate from the native sign-in; browser-login tokens do not work as bearers (5.3) |
| Server prerequisites | Plugin API only | Webapp bundle built and not stale, plus the client-side "Desktop: Kanban" switch turned on inside the page |
| F-Droid / no Google | Pure Kotlin, OkHttp | A system WebView is fine technically, but it embeds the Desktop UI, which section 4.3 already lists as a non-goal |
| Survives backend change | One adapter to change; can fall back | Breaks whenever the Webapp bundle changes |

**Decision: native.** It reuses the sign-in and HTTP stack Dialup already needs, matches Desktop's behaviour because it calls the same router, and is the shape that can be repointed when the backend moves. As a zero-code **escape hatch**, an "Open in browser" action hands the host's `/kanban` page to the phone's browser (an external intent, not an embedded WebView). It is also the first fallback tier.

**Architecture.** A `KanbanRepository` interface (boards, board snapshot, task, create, update, comment, subscribe to changes) with one implementation, `HermesKanbanRestRepository`. Screens depend on the interface only. DTOs are tolerant: unknown JSON fields are ignored, missing optional fields get defaults, and an unknown column name or status is shown as-is rather than crashing, because the server can add statuses. The column set and legal moves come from `GET /workflow`.

**Minimum feature set (P1), matching Desktop's board:**

1. Board picker (11.6).
2. Board view: one column at a time with a column strip (swipe or tap), counts per column, archived toggle. A card shows title, assignee, priority, comment count, child progress `N/M`, warning badge, and a run clock for running tasks.
3. Task details screen: description, result or latest summary, comments thread, event history, linked parents and children, runs list.
4. Create a task (title, description, assignee from the picker, priority, "send to triage").
5. Move a task between columns ("Move to…" menu limited to the workflow's allowed targets; no drag and drop on a phone) and edit title, description, priority, assignee. Refusals (400, 409) show the server's message.
6. Add a comment; archive a task.
7. Live refresh while the screen is open: events socket (11.3) invalidating the snapshot and any open detail; reconnect with the saved cursor via `since`; a coalesced re-fetch at most every 2 s; no background delivery, no notifications (section 6).
8. A fallback poll when no socket can be opened: re-fetch the board every 15 s while the screen is visible (Desktop's own safety poll is 60 s with the socket up, [board.tsx L1105-L1115](https://github.com/NousResearch/hermes-agent/blob/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710/apps/desktop/src/plugins/kanban/board.tsx#L1105-L1115); the board query is heavier than a chat call, so the fallback stays slow).

Later (P3): task log tail and run detail, dependency edit, attachments, bulk actions, delete, board create/rename/archive, a stats strip.

### 11.8 The plugin extension point (small, and where it stops)

A plugin screen is a Kotlin class compiled into the app that talks to one server plugin's REST namespace. Nothing is downloaded or executed from the server.

```
interface PluginScreen {
    val pluginId: String              // the server namespace: /api/plugins/<pluginId>
    val title: String                 // drawer entry label
    val minVersion: String?           // lowest server plugin version the screen was written for
    @Composable fun Screen(api: PluginApi, onBack: () -> Unit)
}
// Built-in registry, a plain list in code. v3.3 registers exactly one: KanbanScreen("kanban").
// PluginApi: an OkHttp wrapper scoped to /api/plugins/<pluginId>: bearer, one refresh-and-retry on
//   401 (5.3), JSON helpers, error mapping (404 "Plugin not found" -> NotEnabled, 409/400 -> UserMessage),
//   plus openSocket(path, query): mints a plugin ticket (11.3) and returns a Flow of text frames.
```

- **Discovery:** after sign-in, read `GET /api/dashboard/plugins` once per connection and on pull-to-refresh. A registered screen shows in the navigation drawer only when its `pluginId` is listed with `has_api: true` (and its version is at least `minVersion`, else a "needs a newer Hermes" note). A listed plugin that no registered screen knows is **ignored** (not shown); an unlisted one is hidden, not an error. Gating uses the plugin list only for UI; the server stays the authority (a 404 at call time is shown as "not enabled on the host").
- **Where it stops (explicitly out of scope):**
  - No plugin store, catalog, marketplace, install, update, enable/disable or removal. Plugin management stays on the host (Capabilities on Desktop or the host's config). Dialup does not call `/api/dashboard/plugins/hub`, `catalog`, `auto-update` or `visibility`.
  - No loading of any plugin UI code: not Desktop's ESM plugins (`/api/desktop-plugins/*`), not the old dashboard bundles, not WebView-hosted plugin pages, no JS engine, no dynamic classloading, no signed-plugin scheme.
  - No plugin SDK, no third-party plugin registration: the registry is compile-time. Adding a plugin screen means a code change and a release, reviewed like any other.
  - No other plugins in this version, including the ones Desktop ships off by default; each would need its own spec entry.
  - Server-side RPC methods and card events of plugins (`plugin.<id>.*`, `plugin.card`, section 4.2) remain optional P4 work and are not part of this extension point.
  - Plugin sockets are supported only as the ticketed `/api/plugins/<id>/…` WebSocket kanban needs.
  - No secondary-profile plugin hosting: the screen acts for the connection's own profile.

### 11.9 If the backend changes or moves (fallback tiers)

The screen picks the best tier that works and shows which one it is on.

| Tier | Condition | Behaviour |
|---|---|---|
| 1 | REST and events socket both work | Full feature set |
| 2 | REST works, socket refused or unavailable | Full feature set with the 15 s visible-only poll (11.7 item 8) |
| 3 | REST namespace missing or reshaped (404 on `/boards` while the server is up, or DTO parse failures) and the host terminal is available (P2) | **Read-only** board: run the documented host CLI `hermes kanban list --json` through the host-terminal channel and show tasks grouped by status; no writes |
| 4 | Nothing works | "Kanban isn't available over this connection" with **Open in browser** (the Webapp's `/kanban` page) and, if the plugin list says the plugin exists, a "needs an update of Dialup" note |

The CLI is a second, independent open interface to the same data, and is also the documented export path (`hermes kanban boards export`). Because the data is a plain SQLite file with a JSON-capable CLI, a replacement backend only has to implement `KanbanRepository`. Dialup does not ship its own board server and does not read `kanban.db` directly.

If upstream moves the board onto the gateway socket, the change is a second `KanbanRepository` implementation (mapped from the OpenRPC contract) selected by `runtime.describe`; the screens do not change. The app records which Hermes version each tier was last verified against in `docs/PROTOCOL.md`.

### 11.10 Acceptance criteria

1. Against a Hermes host with the Webapp on port 9120 and the kanban plugin not disabled, a user signed in with the native flow sees the Kanban entry in the drawer; with the plugin disabled the entry is absent or shows "not enabled on the host", and the app does not crash.
2. The board picker lists every non-archived board with its live-card total; switching boards loads that board's columns without changing the host's active board.
3. A board of 200 or more tasks loads and scrolls without dropped frames on a mid-range device (arm64, API 26+), and a cold open reaches the first column in under 3 s on the private network.
4. Create a task (with an assignee), move it ready to blocked to ready, edit title, description and priority, comment, and archive it; each result is visible in Desktop within 5 s, and a change made in Desktop appears on the phone within 5 s while the screen is open.
5. A refused move (for example to `ready` with an unfinished parent, or to `running`) shows the server's message and leaves the card where it was.
6. The events socket reconnects after a network change using the saved cursor, with no missed or duplicated updates; with the socket blocked, tier 2 polling takes over and the screen says so.
7. Comments from a signed-in user carry that user's display name, not an e-mail address and not "dashboard".
8. When the kanban routes return 404 or unparseable data, the tier 3 or 4 screen appears; no stack traces, no empty screen.
9. No Google services, no WebView, no analytics, no push; the APK size budget (section 9) still holds; no kanban data is sent anywhere but the user's own host.
10. Unit tests run the client against recorded fixtures of every call in 11.5; a contract check (next section) fails the build when upstream changes a field the app reads.

### 11.11 To confirm on resume (add to the section 5.5 list and record in `docs/PROTOCOL.md`)

| Question | How to verify |
|---|---|
| Does the native bearer authenticate `/api/plugins/kanban/*` over HTTP on port 9120? | `GET /api/dashboard/plugins` then `GET /api/plugins/kanban/boards` with `Authorization: Bearer`. |
| Does a non-browser client get in on `/events` with a `socket=plugin` ticket in the subprotocol? Does `?token=` work as the fallback? | Mint the ticket, dial with `hermes-plugin-v1, hermes-plugin-ticket.<t>` and no `Origin`; make a change in Desktop and watch the frame. |
| Is `GET /api/dashboard/plugins` reachable on the Webapp surface with the bearer, and does it list `kanban` with `has_api: true`? | Call it against a default install and one with kanban in `plugins.disabled`. |
| Is there a machine-readable contract for the plugin router (the app's FastAPI `/openapi.json` if exposed, else none)? | Request it; if present, generate DTOs and the contract check from it, else hand-write DTOs and keep fixtures. |
| Is `GET /workflow`'s JSON shape stable (`Workflow.to_dict()`)? | Capture it as a fixture. |
| Cost of `GET /board` on a large board (it computes diagnostics for every task) | Time it with 500 tasks; set the fallback poll interval from the result. |
| Where did the Webapp's missing-menu bug (#166985) land, and does it affect anything the app uses? | Re-check the issue and PR on resume. |

### 11.12 Risks

| Risk | Impact | Mitigation |
|---|---|---|
| The kanban REST/WebSocket API is Hermes-specific, has no committed versioned contract that we found (the gateway has an OpenRPC file; this router has none), and is used by upstream's own UI only | A server update can change a field | Tolerant DTOs, `minVersion`, fixtures, the tiers in 11.9, and one adapter interface |
| Upstream renames or relocates the namespace, or replaces it with gateway RPC | Feature stops until updated | 11.9 tiers; the browser escape hatch keeps the board reachable |
| Socket auth for non-browser clients is read from code, not tested | No live updates until fixed | Tier 2 polling; ticket first, token second |
| `GET /board` is heavy (diagnostics for the whole board) | Battery and server load | Socket-invalidated refresh only; visible-screen polling at 15 s; no background work |
| A task's `workspace_path`, `stored_path` and log paths are host paths | Leaks of host layout into screenshots or bug reports | Not displayed; redacted in app logs |
| Writes act as the signed-in user, and a shared deployment token has no individual identity | Weak attribution | Show the name sent; document it |
| Hermes-only dependency (known project risk) | See section 7 | Table row added; CLI and export are open fallbacks; the board data stays a plain SQLite file |

---

End of specification (v3.3).
