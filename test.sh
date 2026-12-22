#!/usr/bin/env bash
# Runs the core tests with a JDK only.
set -euo pipefail
cd "$(dirname "$0")"
out=$(mktemp -d)
javac -encoding UTF-8 -Xlint:all -Werror -d "$out" src/main/java/com/kilojust/core/*.java src/test/java/com/kilojust/core/*.java
java -Dstdout.encoding=UTF-8 -cp "$out" com.kilojust.core.CoreTest
