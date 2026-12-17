#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

JAVA_BIN="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home}/bin/java"
JAVAC_BIN="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home}/bin/javac"

if [ ! -x "$JAVA_BIN" ]; then
  JAVA_BIN="$(command -v java)"
  JAVAC_BIN="$(command -v javac)"
fi

MYSQL_JAR="$HOME/.m2/repository/com/mysql/mysql-connector-j/9.5.0/mysql-connector-j-9.5.0.jar"
if [ ! -f "$MYSQL_JAR" ]; then
  MYSQL_JAR="$(find "$HOME/.m2" "$ROOT_DIR/target" -name "mysql-connector-j*.jar" 2>/dev/null | head -n 1 || true)"
fi

if [ -z "$MYSQL_JAR" ] || [ ! -f "$MYSQL_JAR" ]; then
  echo "MySQL Connector/J not found locally. Downloading via Maven wrapper..."
  JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home}" sh mvnw -q dependency:resolve
  MYSQL_JAR="$(find "$HOME/.m2" -name "mysql-connector-j*.jar" 2>/dev/null | head -n 1)"
fi

mkdir -p target/classes
"$JAVAC_BIN" --release 17 -d target/classes $(find src/main/java -name "*.java")

exec "$JAVA_BIN" -cp "target/classes:$MYSQL_JAR" com.qflow.app.Main
