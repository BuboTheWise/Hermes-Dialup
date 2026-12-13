# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

### Changed (spec v3.3, 2026-12-12)
- **Kanban board is a required feature.** New IDEA.md section 11: the board's backend is the bundled `plugins/kanban` plugin API (`/api/plugins/kanban/*` plus an `/events` socket), reused by Desktop's own board, served by the same app as the Webapp on port 9120 and reachable with the existing native bearer. Mapped every route, the multi-board model, live updates, auth for the socket, server-side enablement and how likely it is to outlive the deprecated dashboard.
- Approach: a native Kotlin Kanban screen on the REST API (not a WebView), with a `KanbanRepository` adapter, a minimum Desktop-matching feature set in Phase 1 (boards, columns, cards, details, comments, create/move/edit, live refresh), extras in Phase 3, acceptance criteria, risks and a four-tier fallback (full, polling, read-only via `hermes kanban list --json`, open in browser).
- **Plugin extension point, deliberately small:** a compile-time `PluginScreen` mapped to a server plugin's `/api/plugins/<name>` namespace, gated by the `GET /api/dashboard/plugins` manifest list. Kanban is the only implementation. Out of scope: plugin store, browsing, install/update/enable, loading any plugin UI code, a general plugin SDK, other plugins.
- Feature map (4.2), phases (4.3), non-goals, transport table (5.2), live updates (6), Hermes-only dependencies (7), milestones (10) and the resume triggers updated. Still no push features. Dev remains paused at B6.

### Changed (OPSEC cleanup and consistency, 2026-12-12)
- Removed the hardcoded private-network default URL from the gateway config; the default is now empty and the user enters their own backend URL.
- Replaced host/profile names in the work plan with generic role names, and a home-relative path in the B5 summary with a repository-relative one.
- Consistency: open-questions header and architecture ticket note aligned with spec v3.2.

### Changed (spec v3.2, 2026-12-12)
- Re-assessed against Hermes Desktop 1.x; pinned to Hermes Agent v1.0.2 (commit `750c82d8c6ea29fe0d431cd71d4baef86692eb64`).
- Parity list rebuilt from the 1.x UI (Chats with Simple/Advanced modes, Agents and Bot Chat, group chats, Inbox, Routines, Capabilities, Library, Command Center, Machines) with a feature-to-phase map and explicit out-of-scope reasons (IDEA.md 4.2).
- Transport: gateway-hosted Webapp on port 9120; standalone `hermes serve` (9119) is deprecated. Socket protocol is `hermes-gateway-v1` with `runtime.describe`, `client.hello` replay and server-to-client requests.
- Auth: documented the RFC 8252 native sign-in (`/auth/native/*`, bearer, `/api/auth/ws-ticket`); removed the old `/api/ws-ticket` assumption.
- Corrected the coupling statement: the gateway protocol is documented upstream and has a versioned OpenRPC contract, but no compatibility promise was found.
- B1–B6 rework list rewritten against 1.x; UPSTREAM pin updated. Still no push features.

### Changed (spec v3.1, 2026-12-12)
- Core goal restated: get as close to Hermes Desktop as possible on Android. File browser, terminal, Git review and other workspace features are back in scope, phased.
- Android only; openness (MIT, no Google services, F-Droid compatible install) stated as the second core principle.
- Removed all push features, including polling and UnifiedPush notifications.
- Transport: Desktop/Webapp backend is primary again; the OpenAI-compatible API server is a portable chat fallback. Coupling tradeoff stated.
- Reframed the relationship to the official Hermes Mobile app and Webapp; resume and drop triggers updated.

### Changed (spec v3.0, 2026-12-12)
- Status set to paused at B6, with resume and drop triggers.
- Added relationship to the official Hermes Mobile app and Webapp.
- Transport moved from the internal Desktop WebSocket protocol to the documented API server (OpenAI-compatible routes, sessions API, Runs API); community WebSocket adapter listed as an option.
- v1 narrowed to chat, sessions, approvals and push-to-talk; file browser and terminal moved to later / maybe.
- Notifications via polling or optional UnifiedPush; no FCM.
- Added Hermes-only dependencies and replacements, and a rework list for the B1-B6 code.

### Planned
- M0: Repo scaffolding, Gradle build, protocol extraction scripts
- M1: Remote gateway connection, chat streaming, session management
- M2: Settings screens, file browser, theme support
- M3: F-Droid metadata, check-compat CI gate, first public debug APK
