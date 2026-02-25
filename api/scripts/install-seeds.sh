#!/usr/bin/env bash
set -euo pipefail

# Copy provided source directory into local/seeds preserving relative paths.
# Usage: ./install-seeds.sh /path/to/source

SRC_DIR="${1:-}" 
if [ -z "$SRC_DIR" ]; then
  echo "Usage: $0 /path/to/source-directory" >&2
  exit 2
fi

if [ ! -d "$SRC_DIR" ]; then
  echo "Source directory does not exist: $SRC_DIR" >&2
  exit 2
fi

DEST_ROOT="$(cd "$(dirname "$0")/.." && pwd)/local/seeds"

echo "Installing seeds from $SRC_DIR -> $DEST_ROOT"
mkdir -p "$DEST_ROOT"

# Copy everything preserving directory structure
rsync -av --progress "$SRC_DIR"/ "$DEST_ROOT"/

echo "Seeds installed. Review files under $DEST_ROOT"
