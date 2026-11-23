# Hermes Dialup

A community-maintained Android client for [Hermes Agent](https://github.com/NousResearch/hermes-agent). Connects to a remote Hermes backend over a private network (Tailscale recommended) and provides full agent functionality through a native Jetpack Compose UI designed for phones.

**This is NOT an official Nous Research project.**

## Current State (2026-11-23)

The project has substantial design documentation but is **not yet ready for atomic task decomposition**.

Key open questions remain (see [docs/OPEN_QUESTIONS.md](docs/OPEN_QUESTIONS.md)). Decomposition will be more effective once these are resolved.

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

- [IDEA.md](IDEA.md) — Full project specification
- [docs/OPEN_QUESTIONS.md](docs/OPEN_QUESTIONS.md) — Key decisions needed before decomposition
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Package structure and tech stack
- [docs/PROTOCOL.md](docs/PROTOCOL.md) — Observed API contract
- [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) — Functional + non-functional requirements
- [docs/WORK_PLAN.md](docs/WORK_PLAN.md) — Current phased work breakdown

## License

MIT — pure FLOSS, suitable for F-Droid submission.
