#!/usr/bin/env sh
# Lightweight Gradle bootstrapper for this starter repository.
set -eu
GRADLE_VERSION="9.6.0"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
INSTALL_DIR="$GRADLE_USER_HOME/wrapper/dists/gradle-$GRADLE_VERSION-bin/imani-bootstrap"
GRADLE_HOME="$INSTALL_DIR/gradle-$GRADLE_VERSION"
ZIP_PATH="$INSTALL_DIR/gradle-$GRADLE_VERSION-bin.zip"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$INSTALL_DIR"
  if [ ! -f "$ZIP_PATH" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP_PATH"
    elif command -v wget >/dev/null 2>&1; then
      wget "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -O "$ZIP_PATH"
    else
      echo "Install curl or wget to download Gradle $GRADLE_VERSION." >&2
      exit 1
    fi
  fi
  unzip -q -o "$ZIP_PATH" -d "$INSTALL_DIR"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
