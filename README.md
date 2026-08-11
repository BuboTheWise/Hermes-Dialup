# Hermes Dialup

A community-maintained Android client for [Hermes Agent](https://github.com/NousResearch/hermes-agent). Connects to a remote Hermes backend over a private network (Tailscale recommended) and provides full agent functionality through a native Jetpack Compose UI designed for phones.

**This is NOT an official Nous Research project.**

## Vision

A phone that does what the desktop does: real-time agent conversations with streaming tool output, session management, file operations, skill browsing — all rendered as a native Android app, not a WebView of the desktop renderer. The app speaks the same gateway protocol as the Desktop client but owns all presentation.

## Architecture

Two development tracks, same gateway protocol:

| Track | Approach | Purpose |
|-------|----------|---------|
| **A – WebView wrapper** (Capacitor) | Boots upstream Desktop renderer in Capacitor WebView | Fast path / MVP fallback. Proves the bridge pipeline works. Abandonable once Track B lands. |
| **B – Native Android UI** (Kotlin/Compose) | Direct HTTP + WebSocket client, Jetpack Compose UI | The real product. Phone-optimized chat, sessions, skills, settings — designed for Android from scratch. |

Key principle: **we observe the protocol, we don't depend on the renderer**. If upstream rewrites their React app, Track B is unaffected. Only wire-level changes matter.

## Quick Start

```bash
# Clone and build
./gradlew :app:assembleDebug

# Extract protocol types from a pinned upstream commit
./scripts/extract-proto.sh <commit>

# Check compatibility against live Hermes instance
./scripts/check-compat.sh
```

## Connection

1. Run `hermes serve` on your server
2. Connect phone and server over Tailscale (or equivalent private network)
3. First-run wizard: point the app at your server's MagicDNS name or IP

## Building & Distribution

- **No Google Play Services, Firebase, or Crashlytics** — pure FLOSS, F-Droid compatible
- Target Android 8.0+ (API 26+), arm64-v8a primary
- Deterministic release builds via Gradle; GitHub Releases as secondary channel

## Stack

Kotlin · Jetpack Compose · OkHttp + Kotlinx WebSocket · Hilt · Android Keystore · MIT License

## Documentation

- [IDEA.md](IDEA.md) — Full project specification (architecture, milestones, protocol contract)
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Track A/B rationale and design decisions
- [docs/PROTOCOL.md](docs/PROTOCOL.md) — Observed API contract: endpoints, schemas, auth flows, message types
- [docs/UPSTREAM.md](docs/UPSTREAM.md) — Pinned upstream commit, sync methodology, known divergences

## License

MIT — pure FLOSS, suitable for F-Droid submission.
