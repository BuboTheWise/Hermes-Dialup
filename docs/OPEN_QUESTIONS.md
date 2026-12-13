# v3.3 note (2026-12-12)

The Kanban board is now a required feature (IDEA.md section 11); its open verification items are in 11.11. Plugins in general are limited to a small compile-time extension point (11.8).

---

# v3.2 note (2026-12-12)

Development is paused at B6; see [IDEA.md](../IDEA.md) section 3 for resume and drop triggers. Open verification items for the Desktop/Webapp backend transport are listed in IDEA.md section 5.5 and [PROTOCOL.md](PROTOCOL.md).

---

# Hermes-Dialup Open Questions (Resolved)

**Status:** Most questions resolved 2026-11-23 based on scope clarifications.

## v1 Scope (Resolved)
- **Minimum viable feature set**: Match the existing Hermes desktop "remote connect" experience as closely as possible, using native Android UI components. Focus on chat, tool output streaming, session management, and basic file operations.
- **Feature parity vs subset**: Mobile-optimized subset. Not a 1:1 port of the desktop UI — use native patterns where they make sense on a phone.
- **Multiple instances**: Single remote Hermes instance per app install in v1. Multi-instance support can be added later.

## Protocol & Upstream (Resolved)
- The app connects to a Hermes instance started with the appropriate remote connect switches.
- No server-side changes are required — the app is a pure client speaking the existing gateway protocol.
- Upstream protocol changes will be handled by pinning a commit and updating as needed.

## Distribution & F-Droid (Resolved)
- Self-hosted F-Droid repository only (installed as an "additional source").
- Not submitted to the main F-Droid index or Google Play Store.
- Reproducible builds required. Signing and repository metadata will be provided.
- Hosting and maintenance of the F-Droid repo is out of scope for v1 (owner responsibility).

## Technical (Resolved)
- No server-side changes needed.
- Offline behavior: Basic offline screen + reconnect. Full offline use of cached sessions is out of scope for v1.

## Non-Functional (Resolved)
- Target APK size: Under 30 MB.
- First-token latency target: Within 2–3 seconds on a stable private network connection.

## Remaining Open Items
- Exact list of remote connect features that must be supported in v1 (chat + tool cards + sessions is assumed; file browser and terminal are likely but not confirmed).
- Who will host the self-hosted F-Droid repository long-term.

_Last updated: 2026-11-23_
