#!/bin/bash
# Extract protocol types from upstream Hermes Agent at a pinned commit.
# Usage: ./scripts/extract-proto.sh <commit-sha>
set -euo pipefail

COMMIT="${1:?Usage: extract-proto.sh <upstream-commit-sha>}"
UPSTREAM="https://github.com/NousResearch/hermes-agent"
PROTO_DIR="$(dirname "$0")/../proto"

echo ">>> Extracting protocol surface from ${UPSTREAM}@${COMMIT}"
# TODO: Fetch upstream source at $COMMIT, extract API endpoints/message schemas,
# generate Kotlin data classes in proto/

echo ">>> Placeholder — implement once we have observed the first round of API traffic."
echo ">>> Pinned commit: ${COMMIT} → recorded in docs/UPSTREAM.md"
