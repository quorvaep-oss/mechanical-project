CREATE TABLE peca (
    id                  BIGSERIAL      PRIMARY KEY,
    codigo              VARCHAR(40)    NOT NULL,
    descricao           VARCHAR(150)   NOT NULL,
    marca               VARCHAR(60),
    unidade             VARCHAR(5)     NOT NULL,
    preco_custo         NUMERIC(12, 2) NOT NULL,
    preco_venda         NUMERIC(12, 2) NOT NULL,
    quantidade_estoque  NUMERIC(12, 3) NOT NULL DEFAULT 0,
    estoque_minimo      NUMERIC(12, 3) NOT NULL DEFAULT 0,
    ativo               BOOLEAN        NOT NULL DEFAULT TRUE,
    versao              BIGINT         NOT NULL DEFAULT 0,
    criado_em           TIMESTAMP      NOT NULL,
    atualizado_em       TIMESTAMP,
    CONSTRAINT uk_peca_codigo UNIQUE (codigo),
    CONSTRAINT ck_peca_estoque_nao_negativo CHECK (quantidade_estoque >= 0)
);

CREATE INDEX idx_peca_descricao ON peca (LOWER(descricao));
