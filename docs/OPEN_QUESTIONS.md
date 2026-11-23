# Hermes-Dialup Open Questions (Pre-Decomposition)

This document captures the key decisions that should be resolved before atomic task decomposition begins.

## v1 Scope
- What is the minimum viable set of remote connect features for v1? (chat + tool cards? sessions? file browser? terminal?)
- Is the goal full feature parity with the desktop remote connect, or a mobile-optimized subset?
- Will the app support multiple remote Hermes instances, or single-instance only in v1?

## Protocol & Upstream
- How stable is the current gateway protocol? How often do breaking changes occur?
- What is the process for handling upstream protocol changes?

## Distribution & F-Droid
- Who will host and maintain the self-hosted F-Droid repository?
- What signing model will be used for reproducible builds?
- Will the app support in-app updates, or rely solely on F-Droid repo updates?

## Technical
- Does Hermes-Dialup require any server-side changes to the Hermes gateway, or is it purely a client?
- What is the expected offline behavior (if any) for v1?

## Non-Functional
- What is the target APK size for v1?
- Are there any specific performance targets for first-token latency or reconnection time on Tailscale?

_Last updated: 2026-11-23_
