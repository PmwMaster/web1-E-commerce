#!/usr/bin/env bash
# Compila e executa a Loja Web em um Tomcat 9 (via Cargo) na porta 8080.
# No GitHub Codespaces, também torna a porta 8080 pública e mostra a URL de acesso.
set -euo pipefail
cd "$(dirname "$0")/.."

PORTA=8080

tornar_porta_publica() {
  # Aguarda o Tomcat responder (até ~3 min) antes de alterar a visibilidade da porta.
  for _ in $(seq 1 90); do
    if curl -s -o /dev/null "http://localhost:${PORTA}/"; then
      break
    fi
    sleep 2
  done

  if gh codespace ports visibility "${PORTA}:public" -c "${CODESPACE_NAME}" >/dev/null 2>&1; then
    echo ""
    echo "=================================================================="
    echo " Porta ${PORTA} configurada como PÚBLICA."
    echo " URL pública: https://${CODESPACE_NAME}-${PORTA}.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}/"
    echo "=================================================================="
  else
    echo ""
    echo "AVISO: não foi possível tornar a porta ${PORTA} pública automaticamente."
    echo "Abra a aba PORTS, clique com o botão direito na porta ${PORTA} →"
    echo "Port Visibility → Public."
  fi
}

if [ -n "${CODESPACE_NAME:-}" ]; then
  tornar_porta_publica &
fi

echo "Compilando e iniciando a aplicação em http://localhost:${PORTA}/ ..."
exec mvn -B package cargo:run -DskipTests
