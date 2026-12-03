#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
DATOMIC_HOME="$HOME/datomic-pro-1.0.7705"
JAR="$PROJECT_DIR/target/portfolio-datomic-0.1.0-SNAPSHOT.jar"

cd "$PROJECT_DIR"

echo "Construction du JAR..."
lein jar

echo "JAR utilisé : $JAR"
ls -lh "$JAR"

echo "Fichiers de validation dans le JAR :"
jar tf "$JAR" | grep 'portfolio_datomic/.*/validation'

export DATOMIC_EXT_CLASSPATH="$JAR"

echo "DATOMIC_EXT_CLASSPATH=$DATOMIC_EXT_CLASSPATH"

echo "Démarrage du transactor Datomic..."
cd "$DATOMIC_HOME"

exec bin/transactor \
  -Ddatomic.printConnectionInfo=true \
  config/samples/dev-transactor-template.properties

