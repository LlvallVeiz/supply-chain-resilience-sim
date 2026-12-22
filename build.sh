#!/usr/bin/env bash
# Build + run helper. No external dependencies; needs a JDK 21.
# JAVA_HOME wins; otherwise falls back to the workspace toolchain, then PATH.
set -euo pipefail
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
  JAVAC="$JAVA_HOME/bin/javac"; JAVA="$JAVA_HOME/bin/java"
elif [ -x "$HOME/workspace/toolchains/jdk-21/bin/javac" ]; then
  JAVAC="$HOME/workspace/toolchains/jdk-21/bin/javac"
  JAVA="$HOME/workspace/toolchains/jdk-21/bin/java"
else
  JAVAC="javac"; JAVA="java"
fi
cmd="${1:-demo}"
case "$cmd" in
  test)
    mkdir -p out/classes out/test-classes
    find src/main/java -name '*.java' > out/sources.txt
    "$JAVAC" -d out/classes @out/sources.txt
    find src/test/java -name '*.java' > out/test-sources.txt
    "$JAVAC" -cp out/classes -d out/test-classes @out/test-sources.txt
    "$JAVA" -cp out/classes:out/test-classes com.llvallveiz.supplychain.TestMain
    ;;
  demo|run|compare|validate|hand-check|help)
    mkdir -p out/classes
    find src/main/java -name '*.java' > out/sources.txt
    "$JAVAC" -d out/classes @out/sources.txt
    "$JAVA" -cp out/classes com.llvallveiz.supplychain.cli.Main "$@"
    ;;
  clean)
    rm -rf out
    ;;
  *)
    echo "usage: ./build.sh [test|demo|run|compare|validate|hand-check|clean] [args...]" >&2
    exit 2
    ;;
esac
