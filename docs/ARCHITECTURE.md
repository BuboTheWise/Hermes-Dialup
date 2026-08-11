# Hermes Dialup — Architecture

This document summarizes the design decisions and rationale for Track A / Track B. See [IDEA.md](../IDEA.md) for the full specification.

## Two Tracks, One Protocol

Both tracks speak to the same Hermes gateway (HTTP + WebSocket). The difference is purely in presentation:

- **Track A (WebView wrapper):** Capacitor shell that boots the upstream Desktop React renderer. Fast validation that our bridge/connection pipeline works. Abandonable once native UI lands.
- **Track B (Native Android):** Direct HTTP/WebSocket client in Kotlin, Jetpack Compose UI. Phone-optimized, no WebView dependency for core chat flow. This is the real product.

## Why Protocol Observation Over Dependency?

Rather than importing upstream TypeScript modules, we reverse-engineer the actual HTTP + WebSocket protocol:

1. Inspect network traffic from Desktop client
2. Document endpoints, schemas, auth flows in [PROTOCOL.md](PROTOCOL.md)
3. Generate Kotlin types from observed behavior

Wire protocols stabilize faster than internal module APIs. If upstream adds an endpoint, we don't break. If they change one, we detect it via `check-compat.sh`.

## Resilience Matrix

| Upstream Change | Track A | Track B |
|----------------|---------|---------|
| React UI rewrite | Breaks (depends on renderer) | Unaffected |
| API endpoint change | May break if bridge mismatches | Detected by compat script |
| Electron preload change | Likely breaks | Unaffected |
| Auth flow change | Both need update | Both need update |

## Runtime Model

Phone is a pure client. All agent execution, tools, filesystem, memory, skills run on the remote Hermes host. Tailscale is the recommended network path.
