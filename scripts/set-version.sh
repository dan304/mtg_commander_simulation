#!/bin/bash
set -euo pipefail

# Change this value for the next release, or pass a version as the first argument.
VERSION="0.8.6"
VERSION="${1:-$VERSION}"

if [ "$#" -gt 1 ]; then
    echo "Usage: bash scripts/set-version.sh [version]" >&2
    exit 1
fi

if ! command -v node > /dev/null 2>&1; then
    echo "Node.js is required to update the version." >&2
    exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR/.."

node - "$VERSION" <<'NODE'
const fs = require('fs');

const version = process.argv[2];
const semver = /^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-([0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*))?(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?$/;
const match = semver.exec(version);
if (!match || (match[4] && match[4].split('.').some(part => /^\d+$/.test(part) && part.length > 1 && part.startsWith('0')))) {
  throw new Error('Version must be a semantic version such as 0.8.4.');
}

const frontend = 'frontend/src/main/frontend/';
const files = [
  ['pom.xml', [
    [/(<artifactId>commander-simulator-parent<\/artifactId>\s*<version>)[^<]+(<\/version>)/g, 'project version']
  ]],
  ['backend/pom.xml', [
    [/(<artifactId>commander-simulator-parent<\/artifactId>\s*<version>)[^<]+(<\/version>)/g, 'parent version']
  ]],
  ['webapp/pom.xml', [
    [/(<artifactId>commander-simulator-parent<\/artifactId>\s*<version>)[^<]+(<\/version>)/g, 'parent version']
  ]],
  [frontend + 'package.json', [
    [/^(  "version": ")[^"]+(")/gm, 'package version']
  ]],
  [frontend + 'package-lock.json', [
    [/^(  "version": ")[^"]+(")/gm, 'lockfile version'],
    [/("packages":\s*\{\s*"":[\s]*\{\s*"name":\s*"[^"]+",\s*"version":\s*")[^"]+(")/g, 'lockfile root package version']
  ]],
  [frontend + 'src/app/shared/header-footer/header-footer.component.ts', [
    [/(export const APP_VERSION = 'version )[^']+(')/g, 'frontend fallback version']
  ]]
];

const updates = files.map(([path, replacements]) => {
  let content = fs.readFileSync(path, 'utf8');
  for (const [pattern, description] of replacements) {
    const matches = [...content.matchAll(pattern)];
    if (matches.length !== 1) {
      throw new Error(`Expected exactly one ${description} in ${path}; found ${matches.length}.`);
    }
    content = content.replace(pattern, (_, before, after) => before + version + after);
  }
  if (path.endsWith('.json')) JSON.parse(content);
  return [path, content];
});

for (const [path, content] of updates) {
  fs.writeFileSync(path, content);
}
console.log(`Set project version to ${version}.`);
NODE
