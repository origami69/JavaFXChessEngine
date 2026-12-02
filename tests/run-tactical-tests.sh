#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT HUP INT TERM
javac -d "$classes" src/main/java/com/example/demo/Piece.java \
    src/main/java/com/example/demo/TacticalPosition.java tests/TacticalPositionTest.java
java -cp "$classes" com.example.demo.TacticalPositionTest
