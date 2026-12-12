#!/usr/bin/env sh
# Lightweight wrapper bootstrap; uses the official Gradle distribution.
set -eu
GRADLE_VERSION=9.2.1
GRADLE_HOME_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists/more-easier-tacz-gradle-${GRADLE_VERSION}"
GRADLE_BIN="$GRADLE_HOME_DIR/gradle-${GRADLE_VERSION}/bin/gradle"
if [ ! -x "$GRADLE_BIN" ]; then
  mkdir -p "$GRADLE_HOME_DIR"
  ZIP="$GRADLE_HOME_DIR/gradle-${GRADLE_VERSION}-bin.zip"
  if [ ! -f "$ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -O "$ZIP"
    else
      echo 'Please install curl or wget to bootstrap Gradle.' >&2
      exit 1
    fi
  fi
  if ! command -v unzip >/dev/null 2>&1; then
    echo 'Please install unzip to extract Gradle.' >&2
    exit 1
  fi
  unzip -q -o "$ZIP" -d "$GRADLE_HOME_DIR"
fi
exec "$GRADLE_BIN" "$@"
