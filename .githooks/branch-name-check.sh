#!/bin/sh
case "$1" in main|develop|release/*|dependabot/*|revert-*) exit 0 ;; esac

if [ "${#1}" -gt 100 ]; then
  echo "Branch name exceeds 100 characters (${#1})." >&2
  exit 1
fi

if ! printf '%s\n' "$1" | grep -Eq '^(feat|fix|docs|config|perf|test|build|ci|chore|refactor|revert)/[a-z0-9]+(-[a-z0-9]+)*$'; then
  cat >&2 <<EOF
Invalid branch name '$1'. Expected: <type>/<kebab-case-description>
Example: feat/criteria-specification
EOF
  exit 1
fi