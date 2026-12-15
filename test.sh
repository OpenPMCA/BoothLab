#!/bin/sh
# Host tests. Needs a JDK; the Android classes are replaced by the desktop ones in tests/desktop.
set -eu
cd "$(dirname "$0")"
out=build/test
rm -rf "$out" && mkdir -p "$out"
src=src/main/java/org/openpmca/boothlab
javac -nowarn -d "$out" tests/desktop/android/graphics/*.java \
    $src/Ink.java $src/Layout.java $src/Sticker.java $src/Theme.java $src/Design.java $src/Painter.java $src/Booth.java $src/Inbox.java tests/BoothLabTest.java
java -ea -Djava.awt.headless=true -cp "$out" org.openpmca.boothlab.BoothLabTest
