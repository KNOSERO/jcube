#!/usr/bin/env bash
set -euo pipefail

tag=${REQUESTED_TAG:?Missing release tag}
number='(0|[1-9][0-9]*)'
if [[ ! "$tag" =~ ^v${number}\.${number}\.${number}$ ]]; then
  echo "Invalid release tag: $tag" >&2
  exit 1
fi

if ! commit=$(git rev-parse --verify "refs/tags/$tag^{commit}"); then
  echo "Release tag does not exist: $tag" >&2
  exit 1
fi

echo "tag=$tag" >> "${GITHUB_OUTPUT:?Missing GitHub output}"
echo "commit=$commit" >> "$GITHUB_OUTPUT"
