#!/bin/sh
set -eu
HERE="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
BASE=9423d6054115767b56de7ed0b83ed18fc1eba3c2
[ "$(git rev-parse HEAD)" = "$BASE" ] || { echo 'Wrong baseline commit; see README.' >&2; exit 1; }
git diff --quiet || { echo 'Tracked worktree is not clean.' >&2; exit 1; }
git diff --cached --quiet || { echo 'Index is not clean.' >&2; exit 1; }
git apply --check "$HERE/ember-phase1.patch"
git apply "$HERE/ember-phase1.patch"
echo 'Applied Ember Phase 1 UNCOMPILED source patch. Run ./a50-tests/run.sh next.'
