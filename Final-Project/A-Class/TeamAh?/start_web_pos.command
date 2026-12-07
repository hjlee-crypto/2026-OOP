#!/bin/bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
BUILD="$ROOT/build/web-pos/classes"
mkdir -p "$BUILD"
find "$ROOT/src" -name '*.java' -print0 | xargs -0 javac --release 17 --add-modules jdk.httpserver -encoding UTF-8 -d "$BUILD"
exec java --add-modules jdk.httpserver -Dfile.encoding=UTF-8 -Dpos.openBrowser=true -Dpos.webRoot="$ROOT/web-pos" -cp "$BUILD" WebPosApplication "$@"
