-- =====================================================================
-- Loja Web - Esquema do banco de dados (PostgreSQL)
-- Executado automaticamente pelo container postgres na primeira subida
-- (pasta /docker-entrypoint-initdb.d).
-- =====================================================================

CREATE TABLE IF NOT EXISTS usuario (
    id     SERIAL       PRIMARY KEY,
    nome   VARCHAR(100) NOT NULL,
    email  VARCHAR(150) NOT NULL UNIQUE,
    senha  VARCHAR(100) NOT NULL,
    ativo  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL        PRIMARY KEY,
    nome      VARCHAR(100)  NOT NULL,
    descricao VARCHAR(255),
    preco     NUMERIC(10,2) NOT NULL CHECK (preco >= 0),
    ativo     BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS pedido (
    id         SERIAL        PRIMARY KEY,
    usuario_id INTEGER       NOT NULL,
    data_hora  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      NUMERIC(12,2) NOT NULL CHECK (total >= 0),
    CONSTRAINT fk_pedido_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL        PRIMARY KEY,
    pedido_id      INTEGER       NOT NULL,
    produto_id     INTEGER       NOT NULL,
    quantidade     INTEGER       NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10,2) NOT NULL CHECK (preco_unitario >= 0),
    CONSTRAINT fk_pedido_item_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido (id) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_item_produto
        FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT uk_pedido_item_produto UNIQUE (pedido_id, produto_id)
);

CREATE INDEX IF NOT EXISTS idx_pedido_usuario      ON pedido (usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedido_item_produto ON pedido_item (produto_id);
