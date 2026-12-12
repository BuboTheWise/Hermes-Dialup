# Project Specification: Hermes Dialup — Android Client
(Community downstream of NousResearch/hermes-agent)

Document version: **3.0** (supersedes v2.0, 2026-08-10)
Date: 2026-12-12

**Status: PAUSED at milestone B6** (commit `84bae20`, 2026-12-04). No feature work until a resume trigger in section 3 fires. v3.0 narrows the scope and moves the transport off the internal Desktop protocol, based on what the official Hermes Mobile app and the official Webapp now offer.

---

## 1. Goal

A maintainable, FOSS-only native Android client for talking to an existing, self-hosted Hermes Agent instance over a private network. The phone is a pure client: the agent, tools, files, memory and models stay on the host the user controls.

v1 features: **chat, sessions, approvals, push-to-talk.** Nothing else.

## 2. Relationship to official Hermes Mobile / Webapp

Nous Research ships an official phone app, **Hermes Mobile** (iOS and Android, closed beta since 2026-10-31, waitlist only as of 2026-12-11, source not published), and an official **Webapp** (`hermes webapp`, port 9120) that serves the full Desktop workspace to a phone browser. Hermes also installs an official plugin by default (`hermes-mobile-app-connector`) that sends push notifications through a relay to APNs/FCM and lets the agent use a paired phone's calendar, health, contacts, location and alarms.

**What Dialup deliberately does differently**

| Choice | Why |
|---|---|
| MIT license, source public | Anyone can audit, fork and keep it running. The official app's source and license are not published. |
| No Google services: no Play Services, Firebase, Crashlytics, FCM | Works on de-Googled Android; no third-party push provider in the path. |
| No APNs/FCM push relay | Notifications never pass through Apple, Google or a Nous-operated relay. |
| Distributed from our own F-Droid repository / GitHub Releases APK | No store account, no waitlist, no tester cap. |
| Self-hosted only, bearer key to your own API server | No Nous account or Portal sign-in anywhere in the flow. |
| Small native client on a documented HTTP/SSE API | Low maintenance; resilient to Desktop UI rewrites. |

**What Dialup leaves to the official app or the Webapp**

- iOS.
- File browser, terminal, Git, full Desktop workspace: use the Webapp in the phone browser.
- Phone-sensor tools (calendar, health, contacts, location, alarms) and iOS Live Activities.
- Live voice-call mode. Dialup only does push-to-talk.
- Sharing one live session with Desktop/CLI/messaging chats: the API server refuses sessions owned by another surface (HTTP 409). Dialup uses its own API sessions.

## 3. Status, resume and drop triggers

Paused at B6. Until resumed, the Webapp over the private network is the recommended phone interface.

**Resume (narrowed v1 as in this document) if any of these happen:**

1. The official app requires a Nous account, Google services, or a Nous-operated relay for core use.
2. The official app stays closed source and offers no self-hostable push relay.
3. The Webapp proves unusable on a phone for real tasks (notifications, microphone, approvals, battery).
4. Nothing usable is available to us from the official side by the end of January 2027.

**Drop (archive the repo, keep the spec) if any of these happen:**

1. The official app is released as open source, is F-Droid-friendly or ships a direct APK, and needs no third-party relay.
2. The Webapp on the phone meets our needs well enough that a native client adds little.

On resume, re-verify every "to confirm" item in section 5 against the Hermes version then current (v1.0.x as of 2026-12-11), and re-check the official app's status before spending effort.

## 4. v1 scope (narrowed)

**In scope**

- **Connect:** first-run screen for API server URL (private-network name or IP) and bearer key; health check; reconnect with backoff and visible state (B6 work reused).
- **Chat:** send text, streamed reply, inline collapsible tool cards (name, short argument preview, result preview, state).
- **Sessions:** list, create, open, rename, delete; load history.
- **Approvals:** show a pending approval or clarification request inline, with Approve once / Deny (and Session / Always only if the server offers them); stop a running turn.
- **Push-to-talk:** hold-to-talk button; speech is transcribed on the phone or on the user's own host, then sent as text. Replies can be read aloud with the phone's TTS engine if one is installed. No cloud speech service.
- **Notifications without FCM:** see section 6.

**Later / maybe:** file browser, remote terminal, skills browser, model picker, image attachments, share targets, widget, multi-instance, live voice mode, on-device agent via Termux.

**Non-goals:** iOS, bundling a Python runtime, Nous branding, WebView rendering.

## 5. Transport: OpenAI-compatible API server (replaces the Desktop protocol)

v2 targeted the Desktop client's internal WebSocket (`/api/ws` JSON-RPC, `/api/ws-ticket`, default port 9119). That surface is unpublished, was pinned at a 2026-08-18 commit, and Hermes v1.0 redesigned Desktop and the Webapp. v3 uses the **Hermes API server** (default port 8642), which is documented for external clients and uses bearer auth (`Authorization: Bearer <API_SERVER_KEY>`). Source: [API Server docs](https://hermesagent.com/docs/user-guide/features/api-server).

| Need | Endpoint | Notes |
|---|---|---|
| Health | `GET /health`, `GET /v1/capabilities` | Capabilities advertises feature flags (`session_*`, `run_approval`, tool progress) so the app can degrade gracefully. |
| Sessions | `GET/POST /api/sessions`, `GET/PATCH/DELETE /api/sessions/{id}`, `GET /api/sessions/{id}/messages` | Paginated list; history for loading a session. |
| Chat turn with streaming | `POST /api/sessions/{id}/chat/stream` (SSE) | Documented events: `assistant.delta`, `assistant.commentary`, `tool.started`, `tool.completed`, `tool.failed`, then `run.completed` / `run.failed` / `run.cancelled`. |
| Long turns, approvals | `POST /v1/runs` (with `session_id`), `GET /v1/runs/{id}/events` (SSE), `GET /v1/runs/{id}`, `POST /v1/runs/{id}/approval`, `POST /v1/runs/{id}/clarify`, `POST /v1/runs/{id}/stop` | Run events include `tool.started`, `tool.completed`, `message.delta`, `message.interim`, `approval.request`. Approval body carries `request_id`, `execution_generation`, `choice`. Use an `Idempotency-Key` so a retry after a network drop does not start a second run. |
| Plain chat fallback | `POST /v1/chat/completions` or `POST /v1/responses`, `stream: true` | Standard OpenAI formats; `hermes.tool.progress` named events on chat completions. Most portable across backends. |
| Models / skills (later) | `GET /v1/models`, `GET /v1/skills` | Not needed for v1. |

All SSE streams send a `: keepalive` comment every 10 s of silence; the parser must skip comment lines.

**Optional transport: community WebSocket adapter.** A community plugin listed in the Hermes plugin catalog, `hermes-mobile-adapter` ([repo](https://github.com/geniok1980/hermes-mobile-adapter)), exposes a token-guarded WebSocket for custom apps with text, voice, media and approval cards. It is third-party and Hermes-specific, so it is an option only, never the default.

**Features that need confirmation, and how to verify** (run against a live API server on a private network, with `curl -N`; record results in `docs/PROTOCOL.md`):

| Question | How to verify |
|---|---|
| Does `chat/stream` deliver enough for tool cards (arguments and result previews)? | Start a turn that runs a terminal command; capture the SSE and check `tool.started` / `tool.completed` payloads. Run events document `preview`, `duration`, `error` with results truncated to 500 characters. |
| Does `chat/stream` surface approvals at all, or do approvals need the Runs API? | Ask the agent to do something that requires approval under the host's policy; see whether an `approval.request` event appears on `chat/stream`, and whether the run id needed for `/v1/runs/{id}/approval` is exposed. If not, make Runs the primary turn API. |
| Can the app re-attach to a run's events after a disconnect? | Drop the SSE connection mid-turn, then `GET /v1/runs/{id}` and re-open `/events`; check what is replayed. Event buffers expire after five minutes. |
| Do API sessions appear alongside other Hermes sessions, and is that wanted? | `GET /api/sessions` with and without `source`. |
| Is there any server-side speech endpoint? | Check `/v1/capabilities`. None is documented, so plan for on-device or host-local transcription (e.g. whisper.cpp on the user's host behind its own small endpoint) — to confirm. |
| Does the API server work over the private network as configured (bind address, key)? | Connect from the phone; the key is required on every bind. |

## 6. Notifications (no FCM)

- **Default: polling.** While the app is in the foreground, or on a user-set interval via WorkManager, poll `GET /v1/runs/{id}` and `GET /api/sessions/{id}/messages` for finished turns and pending approvals.
- **Optional: UnifiedPush.** A self-hosted distributor on the user's own infrastructure could deliver a content-free "something finished" ping. This needs a small sender on the Hermes host (for example a hook or cron delivery to the distributor); Hermes has no built-in UnifiedPush support, so this is later / maybe.
- Never FCM, APNs, or the official push relay.

## 7. Hermes-only dependencies and replacements

Hermes going closed, or changing its APIs, is treated as a project risk. Keep each dependency behind a small interface.

| Dependency | Used for | Replacement if Hermes went closed |
|---|---|---|
| Hermes API server (`/v1/chat/completions`, `/v1/responses`) | Chat | Any OpenAI-compatible server or agent front end. |
| Hermes sessions API (`/api/sessions`) | Session list and history | Store sessions on the phone (Room) and replay history to a stateless OpenAI endpoint; or another agent with a sessions API. |
| Hermes Runs API and approval endpoints | Tool events, approvals, stop | OpenAI Responses `function_call` items for tool display; approvals need an agent-specific adapter. Fallback agent: Block's **Goose** (open source). |
| Hermes skills (`/v1/skills`) | Later skills browser | Plain-file skills (Markdown skill folders) kept in the user's own repo. |
| Hermes tools exposed to the model | Agent capabilities | Tools served over **MCP**, which other agents also support. |
| Private-network access (tailnet) | Reachability | Any private network or VPN the user controls. |

## 8. Existing B1–B6 code: what would need rework

The Kotlin code from B1–B6 (shell, connect screen, WebSocket/JSON-RPC layer, sessions, chat streaming, reconnect) builds against the **old Desktop protocol**. Keep the UI and state code; replace the network layer.

| Code | State | Rework on resume |
|---|---|---|
| `ui/`, `nav/`, `theme/`, connection banner, error screen, `ConnectionMonitor` | Reusable | Minor: new states for approvals. |
| `data/net/TicketClient.kt` (`/api/ws-ticket`) | Obsolete | Remove; bearer header instead. |
| `data/net/GatewayClient.kt`, `Rpc.kt`, `state/GatewayConnectionStore.kt` (WebSocket JSON-RPC `/api/ws`) | Old protocol | Replace with an OkHttp HTTP + SSE client. |
| `data/net/GatewayRepository.kt` | Sessions return empty lists; chat is **mock streaming** | Implement against `/api/sessions` and `chat/stream` or Runs. |
| `data/config/GatewayConfigRepository.kt` | Defaults to `ws://` on port 9119 and contains a hardcoded private-network address | Default to the API server port 8642, no hardcoded address (OPSEC and correctness). |
| `data/model/ChatEvent.kt` | Models old event names | Remap to SSE events (`assistant.delta`, `tool.*`, `approval.request`). |
| New | — | Approvals UI, push-to-talk, polling notifications. |

Scripts `extract-proto.sh`, `sync-upstream.sh` and `check-compat.sh` were written for protocol extraction and are still placeholders; repurpose `check-compat.sh` as a capability check against `/v1/capabilities`.

## 9. Unchanged from v2.0

Stack (Kotlin, Jetpack Compose, OkHttp, Hilt, Room, Android Keystore), minSdk 26, pure FLOSS with no Google Play Services, self-hosted F-Droid repository plus GitHub Releases, APK under 30 MB, phone-first native UI, credentials encrypted at rest, TLS verification on. Design language notes stay in `NOUS_DESIGN_GUIDE.md`. This remains a community project with no official status.

## 10. Milestones on resume

- **R0 — Verify:** run the section 5 checks; choose `chat/stream` or Runs as the turn API; re-pin the upstream version in `docs/UPSTREAM.md`.
- **R1 — Transport swap:** HTTP + SSE client, bearer auth, real sessions and streaming chat; remove ticket/WebSocket code.
- **R2 — Approvals and stop.**
- **R3 — Push-to-talk and polling notifications.**
- **R4 — Release:** signing, F-Droid metadata, first APK.

---

End of specification (v3.0).
