#!/bin/sh
# Build and test the TaCZ Armoury Gun Displays core (item kinds, slot rules, display layouts) with only a JDK 21 (no Gradle, no
# internet). The core is plain Java: no Minecraft classes.
#   sh build.sh
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/classes build/test
javac --release 21 -d build/classes $(find src/main/java -name '*.java')
javac --release 21 -cp build/classes -d build/test $(find src/test/java -name '*.java')
CP=build/classes:build/test
java -cp $CP com.jamjoy.taczarmoury.core.LayoutTests
echo "TaCZ Armoury Gun Displays core: all suites passed"
