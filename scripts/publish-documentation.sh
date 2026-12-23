#!/usr/bin/env bash
set -euo pipefail

: "${GITHUB_REPOSITORY:?Missing repository}"
: "${GH_TOKEN:?Missing GitHub token}"
test -f docs-site/build/index.html

target=$(mktemp -d)
trap 'rm -rf "$target"' EXIT
gh auth setup-git
git -C "$target" init -b documentation
git -C "$target" remote add origin "https://github.com/$GITHUB_REPOSITORY.git"
if git -C "$target" ls-remote --exit-code --heads origin documentation > /dev/null; then
  git -C "$target" fetch origin documentation
  git -C "$target" checkout -B documentation FETCH_HEAD
fi

rsync -a --delete --exclude=.git docs-site/build/ "$target/"
git -C "$target" config user.name "github-actions[bot]"
git -C "$target" config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git -C "$target" add -A
if git -C "$target" diff --cached --quiet; then
  echo "Documentation is unchanged."
  exit 0
fi
git -C "$target" commit -m "docs: update documentation"
git -C "$target" push origin HEAD:refs/heads/documentation
