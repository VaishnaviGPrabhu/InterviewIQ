#!/bin/sh
set -e
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROPS="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"
DIST_URL="$(grep '^distributionUrl=' "$PROPS" | cut -d= -f2-)"
BASE_DIR="$HOME/.m2/wrapper/dists/apache-maven-3.9.9"
MVN_BIN="$BASE_DIR/apache-maven-3.9.9/bin/mvn"

if [ ! -x "$MVN_BIN" ]; then
  mkdir -p "$BASE_DIR"
  ZIP_PATH="$BASE_DIR/apache-maven.zip"
  curl -fsSL "$DIST_URL" -o "$ZIP_PATH"
  unzip -q -o "$ZIP_PATH" -d "$BASE_DIR"
  rm -f "$ZIP_PATH"
fi

exec "$MVN_BIN" "$@"
