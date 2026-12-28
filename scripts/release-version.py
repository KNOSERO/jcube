#!/usr/bin/env python3
"""Version tags for release branches and stable GitHub releases."""

import argparse
import re
import subprocess
import time

NUMBER = r"(?:0|[1-9][0-9]*)"
VERSION = rf"({NUMBER})\.({NUMBER})\.({NUMBER})"
BRANCH = re.compile(rf"release/{VERSION}")
TAG = re.compile(rf"v{VERSION}")


def git(*args, check=True):
    result = subprocess.run(["git", *args], text=True, capture_output=True)
    if check and result.returncode:
        raise RuntimeError(f"git {' '.join(args)}: {result.stderr.strip()}")
    return result


def branch_major(branch):
    match = BRANCH.fullmatch(branch)
    if not match:
        raise ValueError(f"Invalid release branch: {branch}")
    return int(match[1])


def version(tag):
    match = TAG.fullmatch(tag)
    return tuple(map(int, match.groups())) if match else None


def next_tag(branch, tags):
    match = BRANCH.fullmatch(branch)
    if not match:
        raise ValueError(f"Invalid release branch: {branch}")
    major, minor, patch = map(int, match.groups())
    patches = [v[2] for tag in tags if (v := version(tag)) and v[:2] == (major, minor)]
    return f"v{major}.{minor}.{max([patch, *patches]) + 1}"


def tag_at_commit(branch, commit):
    branch_major(branch)
    tags = git("tag", "--points-at", commit, "--list", "v*").stdout.splitlines()
    matching = []
    for tag in tags:
        subject = git("for-each-ref", "--format=%(contents:subject)", f"refs/tags/{tag}").stdout.strip()
        if version(tag) and subject == f"Release {tag} ({branch})":
            matching.append(tag)
    return max(matching, key=version) if matching else None


def create_tag(branch, promote_from=None):
    branch_major(branch)
    for attempt in range(5):
        git("fetch", "--tags", "origin")
        existing = tag_at_commit(branch, "HEAD")
        if existing:
            return existing
        if promote_from and git("cat-file", "-e", f"{promote_from}^{{commit}}", check=False).returncode == 0:
            source_tag = tag_at_commit(branch, promote_from)
            if source_tag:
                source_tree = git("rev-parse", f"{promote_from}^{{tree}}").stdout.strip()
                head_tree = git("rev-parse", "HEAD^{tree}").stdout.strip()
                if source_tree == head_tree:
                    return source_tag
        tags = git("tag", "--list", "v*").stdout.splitlines()
        tag = next_tag(branch, tags)
        git("tag", "-a", tag, "-m", f"Release {tag} ({branch})")
        pushed = git("push", "origin", f"refs/tags/{tag}", check=False)
        if pushed.returncode == 0:
            return tag
        git("tag", "-d", tag)
        if attempt < 4:
            time.sleep(2)
    raise RuntimeError(f"Could not push tag: {pushed.stderr.strip()}")


def main():
    parser = argparse.ArgumentParser()
    commands = parser.add_subparsers(dest="command", required=True)
    create = commands.add_parser("create")
    create.add_argument("branch")
    create.add_argument("--promote-from")
    args = parser.parse_args()
    print(create_tag(args.branch, args.promote_from))


if __name__ == "__main__":
    main()
