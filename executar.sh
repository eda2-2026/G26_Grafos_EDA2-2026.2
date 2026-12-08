#!/bin/sh
# Linux/macOS: compila e executa o Maze Runner.
#   ./executar.sh            abre a interface (JanelaPrincipal)
#   ./executar.sh --test     roda TestesGabriel e TestesMaria
#   ./executar.sh --previa   abre a prévia do núcleo (demo/)
# Requer JDK 17+ (javac e java no PATH, ou JAVA_HOME configurado).
set -e
cd "$(dirname "$0")"
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then BIN="$JAVA_HOME/bin/"; else BIN=""; fi
mkdir -p build
find src demo app tests -name '*.java' > build/fontes.txt
"${BIN}javac" --release 17 -encoding UTF-8 -d build @build/fontes.txt
OPCOES="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
case "$1" in
    --test)
        "${BIN}java" $OPCOES -cp build br.edu.unb.mazerunner.testes.TestesGabriel
        echo
        "${BIN}java" $OPCOES -cp build br.edu.unb.mazerunner.testes.TestesMaria ;;
    --previa)
        "${BIN}java" $OPCOES -cp build br.edu.unb.mazerunner.demo.PreviaLocal ;;
    *)
        "${BIN}java" $OPCOES -cp build br.edu.unb.mazerunner.app.JanelaPrincipal ;;
esac
