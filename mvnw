#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper (script-only). Mengunduh Maven sesuai .mvn/wrapper/maven-wrapper.properties
# lalu menjalankannya. Tidak perlu Maven terpasang di mesin.
# ----------------------------------------------------------------------------
set -eu

BASE_DIR=$(cd "$(dirname "$0")" && pwd -P)
PROPS="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$PROPS" ]; then
  echo "ERROR: $PROPS tidak ditemukan" >&2
  exit 1
fi

URL=$(grep '^distributionUrl=' "$PROPS" | head -n 1 | cut -d= -f2- | tr -d '\r')
FILE=${URL##*/}
NAME=${FILE%-bin.tar.gz}
M2_HOME_DIR="${MAVEN_USER_HOME:-${HOME:-/tmp}/.m2}"
DIST_DIR="$M2_HOME_DIR/wrapper/dists/$NAME"
MVN_BIN="$DIST_DIR/$NAME/bin/mvn"

download() {
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$1" -o "$2"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$2" "$1"
  else
    # Fallback: Java single-file source launcher (JDK 11+)
    JTMP=$(mktemp -d)
    cat > "$JTMP/Dl.java" <<'JAVA'
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Dl {
    public static void main(String[] a) throws Exception {
        try (InputStream in = URI.create(a[0]).toURL().openStream()) {
            Files.copy(in, Path.of(a[1]), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
JAVA
    java "$JTMP/Dl.java" "$1" "$2"
    rm -rf "$JTMP"
  fi
}

if [ ! -x "$MVN_BIN" ]; then
  echo "Mengunduh Maven: $URL" >&2
  mkdir -p "$DIST_DIR"
  TMP_FILE="$DIST_DIR/$FILE.part"
  download "$URL" "$TMP_FILE"
  tar -xzf "$TMP_FILE" -C "$DIST_DIR"
  rm -f "$TMP_FILE"
fi

exec "$MVN_BIN" "$@"
