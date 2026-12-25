#!/usr/bin/env sh
# Минимальный bootstrap-скрипт для Gradle 8.1.1 (первый запуск требует Интернет).
set -eu
VERSION="8.1.1"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
INSTALL_DIR="$GRADLE_USER_HOME/wrapper/dists/babayka-gradle-$VERSION"
GRADLE_BIN="$INSTALL_DIR/gradle-$VERSION/bin/gradle"
if [ ! -x "$GRADLE_BIN" ]; then
  mkdir -p "$INSTALL_DIR"
  ZIP="$INSTALL_DIR/gradle-$VERSION-bin.zip"
  echo "Скачивание Gradle $VERSION..."
  if command -v curl >/dev/null 2>&1; then
    curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
  else
    echo "Нужен curl или wget для загрузки Gradle." >&2
    exit 1
  fi
  unzip -q -o "$ZIP" -d "$INSTALL_DIR"
  rm -f "$ZIP"
fi
exec "$GRADLE_BIN" "$@"
