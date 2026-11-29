CREATE TABLE servico (
    id                  BIGSERIAL     PRIMARY KEY,
    descricao           VARCHAR(150)  NOT NULL,
    categoria           VARCHAR(20)   NOT NULL,
    tempo_padrao_horas  NUMERIC(5, 2) NOT NULL,
    valor_padrao        NUMERIC(12, 2) NOT NULL,
    ativo               BOOLEAN       NOT NULL DEFAULT TRUE,
    criado_em           TIMESTAMP     NOT NULL,
    atualizado_em       TIMESTAMP
);

CREATE UNIQUE INDEX uk_servico_descricao ON servico (LOWER(descricao));
CREATE INDEX idx_servico_categoria ON servico (categoria);
