# Observed Protocol Contract

This document records the HTTP + WebSocket API contract observed from the Hermes Agent Desktop client. It is our single source of truth — if something changes, we update this doc first, then update our network layer.

> **Status: Draft.** First round of protocol observation pending (M0 milestone).

## Endpoints

*To be documented after observing traffic from Desktop client.*

## WebSocket Messages

*To be documented — message types, schemas, streaming flow.*

## Auth Flows

*To be documented — basic auth, token, OAuth flows as supported by the gateway.*

## Observing Protocol Changes

When upstream Hermes Agent updates:
1. Compare observed API responses against this document
2. `../scripts/check-compat.sh` will fail on schema mismatches
3. Update this doc, then update `proto/` Kotlin types
