# Upstream Pin

This document records the pinned Hermes Agent upstream commit and sync methodology.

## Current Pin

| Field | Value |
|-------|-------|
| Repository | NousResearch/hermes-agent |
| Pinned Commit | `979ca57a5` (Merge pull request #86 from kshitij4poor/fix/handoff-cleanup-race, Aug 18) |
| Last Synced | 2026-08-18 |

## Sync Methodology

1. Identify upstream release/commit to synchronize against
2. Run `../scripts/sync-upstream.sh <commit>`
3. Run `../scripts/extract-proto.sh <commit>` to generate Kotlin types
4. Update this file with new pin + date
5. Run `../scripts/check-compat.sh` against live instance

## v3.0 note (2026-12-12)

The pin above is from 2026-08-18 and covers the internal Desktop protocol, which v3.0 no longer targets. On resume, pin the current Hermes release (v1.0.x as of 2026-12-11) and record the API server capabilities observed from `/v1/capabilities`.

## Known Divergences

*None yet — baseline not established.*
