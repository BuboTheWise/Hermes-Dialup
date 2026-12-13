# Upstream Pin

This document records the pinned Hermes Agent upstream commit and sync methodology.

## Spec pin (v3.2, 2026-12-12)

| Field | Value |
|-------|-------|
| Release | [v1.0.2](https://github.com/NousResearch/hermes-agent/releases/tag/v1.0.2), published 2026-12-11, latest 1.x at the time |
| Commit | [`750c82d8c6ea29fe0d431cd71d4baef86692eb64`](https://github.com/NousResearch/hermes-agent/commit/750c82d8c6ea29fe0d431cd71d4baef86692eb64) |
| Earlier 1.x releases | [v1.0.0](https://github.com/NousResearch/hermes-agent/releases/tag/v1.0.0) (2026-12-08, "Olympus"), [v1.0.1](https://github.com/NousResearch/hermes-agent/releases/tag/v1.0.1); [v1.0.0...v1.0.2](https://github.com/NousResearch/hermes-agent/compare/v1.0.0...v1.0.2) |
| Gateway contract | [apps/shared/src/gateway-contract.openrpc.json](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/apps/shared/src/gateway-contract.openrpc.json): OpenRPC 1.3.2, `info.version` "1", 268 methods, 59 canonical |
| License | MIT ([LICENSE](https://github.com/NousResearch/hermes-agent/blob/750c82d8c6ea29fe0d431cd71d4baef86692eb64/LICENSE)) |

The spec (IDEA.md v3.2, PROTOCOL.md) was reviewed against this pin. The code pin below is **older** and is what B1–B6 were built on.

## Kanban reference (v3.3, 2026-12-12)

The Kanban section of the spec (IDEA.md section 11) was read from upstream `main` at commit [`fa5918bf937a2b6f84b3874f7e6f15e08b5c8710`](https://github.com/NousResearch/hermes-agent/commit/fa5918bf937a2b6f84b3874f7e6f15e08b5c8710), which is newer than the v1.0.2 spec pin. The same files exist at the pin (`plugins/kanban/dashboard/plugin_api.py`, `apps/desktop/src/plugins/kanban/`, `hermes_cli/web_routers/webapp.py`). On resume, re-read the plugin router at the then-current release and diff its routes against IDEA.md 11.5; the router has no versioned contract file, so fixtures in the app's tests are the contract check.

## Code pin (B1–B6, historical)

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

## Note (v3.2, 2026-12-12)

The code pin from 2026-08-18 predates Hermes 1.0. On resume, re-pin the then-current release, regenerate Kotlin types from its OpenRPC contract, and diff the contract against the spec pin above (`check-compat.sh`). Upstream gives no compatibility promise beyond the contract's `info.version`, so diff on every upgrade.

## Known Divergences

*None yet — baseline not established.*
