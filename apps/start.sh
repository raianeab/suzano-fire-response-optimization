#!/bin/bash

# ===========================================
#  Inicia o backend (API Java) e o frontend
# ===========================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_PORT=5500
API_PORT=8080

cleanup() {
    echo ""
    echo "Encerrando servidores..."
    # Matar processos filhos do Maven (o JVM em exec:java) e o frontend
    pkill -TERM -P $API_PID 2>/dev/null
    kill $API_PID $FRONT_PID 2>/dev/null
    # Aguardar encerramento gracioso (até 5s)
    for i in 1 2 3 4 5; do
        sleep 1
        kill -0 $API_PID 2>/dev/null || break
    done
    # Forçar encerramento se ainda em execução
    pkill -KILL -P $API_PID 2>/dev/null
    kill -KILL $API_PID $FRONT_PID 2>/dev/null
    wait $API_PID $FRONT_PID 2>/dev/null
    echo "Finalizado."
    exit 0
}

trap cleanup SIGINT SIGTERM

# --- 1. Compilar o projeto Maven ---
echo "Compilando o projeto..."
mvn -f "$SCRIPT_DIR/pom.xml" install -DskipTests -q
if [ $? -ne 0 ]; then
    echo "Erro na compilação. Corrija os erros acima e tente novamente."
    exit 1
fi
echo "Compilação concluída."

# --- 2. Iniciar o backend (API) ---
echo "Iniciando API na porta $API_PORT..."
mvn -f "$SCRIPT_DIR/routing/pom.xml" exec:java \
    -Dexec.mainClass="routing.server.ApiServer" \
    -Dexec.classpathScope="compile" \
    -q &
API_PID=$!

# Aguardar a API subir
echo "Aguardando API ficar disponível..."
for i in $(seq 1 30); do
    if curl -s -o /dev/null http://localhost:$API_PORT/api/alocacao 2>/dev/null; then
        echo "API pronta!"
        break
    fi
    if ! kill -0 $API_PID 2>/dev/null; then
        echo "Erro: API encerrou inesperadamente."
        exit 1
    fi
    sleep 1
done

# --- 3. Iniciar o frontend ---
echo "Iniciando frontend na porta $FRONTEND_PORT..."
python3 -m http.server $FRONTEND_PORT --directory "$SCRIPT_DIR/webapps" &
FRONT_PID=$!

echo ""
echo "========================================="
echo "  Backend:  http://localhost:$API_PORT/api/alocacao"
echo "  Frontend: http://localhost:$FRONTEND_PORT"
echo "========================================="
echo "Pressione Ctrl+C para encerrar tudo."
echo ""

wait
