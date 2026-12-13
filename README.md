# Hermes Dialup

A community-maintained Android client for [Hermes Agent](https://github.com/NousResearch/hermes-agent). Connects to a remote Hermes backend over a private network and aims to bring the Hermes Desktop workspace to an Android phone through a native Jetpack Compose UI.

**This is NOT an official Nous Research project.**

## Current State (2026-12-12): PAUSED at B6

Implementation reached B6 (reconnect and error states) on 2026-12-04. That code targets the pre-1.0 Desktop gateway protocol. Spec v3.3 ([IDEA.md](IDEA.md)) adds the Hermes Kanban board as a required feature (native screen on the board's REST API, section 11) to the v3.2 re-assessment against Hermes Desktop 1.x (pinned to Hermes Agent v1.0.2): the goal is Desktop parity on Android, the transport is the 1.x gateway-hosted Webapp backend (port 9120, `/api/ws`, native bearer sign-in), and there are no push features. Until development resumes, the official Hermes Webapp in a phone browser is the available way to reach the Desktop workspace from a phone. Resume and drop triggers are in IDEA.md section 3.

## Vision

Get as close to Hermes Desktop as we can on an Android device: chat, sessions, approvals, the Kanban board, file browser, terminal, Git review and the rest of the Desktop workspace, in a native phone UI. Android only, MIT licensed, no Google services, installed from an F-Droid compatible repository, with no push features or extra infrastructure.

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

1. Serve the Hermes Webapp backend on your server (`hermes webapp --host <private-address> --no-open`, default port 9120) with username/password sign-in (`hermes webapp password`) or a deployment session token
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
