FROM mcr.microsoft.com/devcontainers/java:1-17-bookworm

# O repositório apt do Yarn presente na imagem base está com a chave GPG expirada,
# o que faz o "apt-get update" falhar (e com ele a instalação dos features).
# Ele não é usado neste projeto, então é removido.
RUN rm -f /etc/apt/sources.list.d/yarn.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends postgresql-client curl \
    && rm -rf /var/lib/apt/lists/*
