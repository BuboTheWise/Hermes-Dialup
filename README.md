# Hermes Dialup

A community-maintained Android client for [Hermes Agent](https://github.com/NousResearch/hermes-agent). Connects to a remote Hermes backend over a private network through the documented OpenAI-compatible API server, with a native Jetpack Compose UI designed for phones. v1 scope: chat, sessions, approvals, push-to-talk.

**This is NOT an official Nous Research project.**

## Current State (2026-12-12): PAUSED at B6

Implementation reached B6 (reconnect and error states) on 2026-12-04. That code targets the old internal Desktop protocol (`/api/ws`). Spec v3.0 ([IDEA.md](IDEA.md)) narrows the scope and rebases the transport on the Hermes API server. Until development resumes, the official Hermes Webapp in a phone browser is the recommended phone interface. Resume and drop triggers are in IDEA.md section 3.

## Vision

A small, FOSS, no-Google native Android client for chat, sessions, approvals and push-to-talk with your own Hermes Agent. It speaks the documented API server surface, not the Desktop protocol. File browsing, the terminal and the full workspace are left to the official Webapp.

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

1. Enable the Hermes API server (default port 8642) with an `API_SERVER_KEY` on your server
2. Connect phone and server over a private network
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
