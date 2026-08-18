# Hermes Dialup

A community-maintained Android client for [Hermes Agent](https://github.com/NousResearch/hermes-agent). Connects to a remote Hermes backend over a private network (Tailscale recommended) and provides full agent functionality through a native Jetpack Compose UI designed for phones.

**This is NOT an official Nous Research project.**

## Vision

A phone that does what the desktop does: real-time agent conversations with streaming tool output, session management, file operations, skill browsing — all rendered as a native Android app. The app speaks the same gateway protocol as the Desktop client but owns all presentation. **Only wire-level protocol changes matter — upstream UI rewrites don't affect us.**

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

Kotlin · Jetpack Compose · OkHttp + Kotlinx WebSocket · Hilt · Room · Android Keystore · MIT License

## Documentation

- [IDEA.md](IDEA.md) — Full project specification (architecture, milestones, protocol contract)
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Package structure, tech stack, data flows, retro design palette
- [docs/PROTOCOL.md](docs/PROTOCOL.md) — Observed API contract: 28 HTTP routes, JSON-RPC methods, auth flow
- [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) — Functional + non-functional requirements
- [docs/WORK_PLAN.md](docs/WORK_PLAN.md) — Phased work breakdown with estimates and milestones
- [docs/UPSTREAM.md](docs/UPSTREAM.md) — Pinned upstream commit, sync methodology
- [docs/DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md) — Room ORM entities for offline cache
- [docs/TESTING_STRATEGY.md](docs/TESTING_STRATEGY.md) — Unit/integration/E2E testing approach

## License

MIT — pure FLOSS, suitable for F-Droid submission.
