#!/usr/bin/env bash
set -euo pipefail

: "${RELEASE_TAG:?Missing release tag}"
: "${RELEASE_COMMIT:?Missing release commit}"
: "${GITHUB_REPOSITORY:?Missing repository}"
: "${GITHUB_OUTPUT:?Missing GitHub output}"

name="central-staging-$RELEASE_TAG-$RELEASE_COMMIT"
runs=$(gh api --paginate --slurp \
  "repos/$GITHUB_REPOSITORY/actions/artifacts?name=$name&per_page=100" |
  jq -r '[.[].artifacts[] | select(.expired == false)] | sort_by(.id) | reverse | .[].workflow_run.id')

for run in $runs; do
  info=$(gh api "repos/$GITHUB_REPOSITORY/actions/runs/$run")
  if jq -e '.path == ".github/workflows/github-packages.yml" and
    .event == "workflow_dispatch" and .conclusion == "success"' <<< "$info" > /dev/null; then
    echo "run=$run" >> "$GITHUB_OUTPUT"
    exit 0
  fi
done

echo "No successful GitHub Packages build with artifacts for $RELEASE_TAG ($RELEASE_COMMIT)." >&2
exit 1
