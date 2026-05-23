#!/usr/bin/env bash
# Build ExAntiBotFillter plugin without external dependencies.
# Strategy:
#   1. Compile lightweight Bukkit stubs (compile-time only)
#   2. Compile plugin sources against those stubs, targeting Java 8 bytecode
#   3. Package only the plugin classes + plugin.yml into the final jar
# At runtime the actual server provides the real org.bukkit.* classes.

set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
BUILD="$ROOT/build"
STUB_OUT="$BUILD/stubs"
PLUGIN_OUT="$BUILD/plugin"
DIST="$ROOT/dist"
JAR_NAME="ExAntiBotFillter-1.0.0.jar"

# Pick a JDK that still supports `--release 8` (any JDK >= 9). 25 is fine.
JAVAC="${JAVAC:-javac}"
JAR="${JAR:-jar}"

echo "==> Cleaning"
rm -rf "$BUILD" "$DIST"
mkdir -p "$STUB_OUT" "$PLUGIN_OUT" "$DIST"

echo "==> Compiling Bukkit stubs"
find "$ROOT/stubs" -name "*.java" > "$BUILD/stub-sources.txt"
"$JAVAC" --release 8 -d "$STUB_OUT" -encoding UTF-8 @"$BUILD/stub-sources.txt"

echo "==> Compiling plugin sources (Java 8 bytecode)"
find "$ROOT/src/main/java" -name "*.java" > "$BUILD/plugin-sources.txt"
"$JAVAC" --release 8 -encoding UTF-8 -cp "$STUB_OUT" -d "$PLUGIN_OUT" @"$BUILD/plugin-sources.txt"

echo "==> Filtering plugin.yml (substituting \${project.version})"
mkdir -p "$PLUGIN_OUT/META-INF"
PLUGIN_VERSION="1.0.0"
sed "s/\${project.version}/${PLUGIN_VERSION}/g" "$ROOT/src/main/resources/plugin.yml" > "$PLUGIN_OUT/plugin.yml"

echo "==> Packaging $JAR_NAME"
"$JAR" cf "$DIST/$JAR_NAME" -C "$PLUGIN_OUT" .

echo
echo "Built: $DIST/$JAR_NAME"
ls -la "$DIST/$JAR_NAME"
echo
echo "Bytecode sanity (target version):"
"${JAVAP:-javap}" -v -cp "$PLUGIN_OUT" com.exantibot.filter.ExAntiBotFillter 2>/dev/null \
    | grep -E "major version|minor version" | head -2 || true
