#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT HUP INT TERM
CACHE="${XDG_CACHE_HOME:-$HOME/.cache}/a50-launcher-source-checks"
mkdir -p "$CACHE"
JAR="$CACHE/javaparser-core-3.26.3.jar"
if [ ! -f "$JAR" ]; then
    curl -fLsS --max-time 60 https://repo.maven.apache.org/maven2/com/github/javaparser/javaparser-core/3.26.3/javaparser-core-3.26.3.jar -o "$JAR"
fi
printf '%s  %s\n' a24c4fa7799ffe0c7a9af11d4eecd757098ed4498f86067bf28b46b2bfea1833 "$JAR" | sha256sum -c -
APP=app_pojavlauncher/src/main/java/net/kdt/pojavlaunch
javac --release 8 -d "$TMP" "$APP/prefs/A50StarterPreset.java" a50-tests/A50StarterPresetTest.java
java -cp "$TMP" A50StarterPresetTest
javac --release 8 -cp "$JAR" -d "$TMP" a50-tests/ParseJava.java
java -cp "$TMP:$JAR" ParseJava \
    "$APP/LauncherActivity.java" \
    "$APP/fragments/MainMenuFragment.java" \
    "$APP/fragments/SelectAuthFragment.java" \
    "$APP/prefs/screens/LauncherPreferenceVideoFragment.java" \
    "$APP/prefs/A50StarterPreset.java"
python3 a50-tests/check_source.py
git diff --check
printf '\nPASS: source checks completed; Android app is still UNCOMPILED.\n'
