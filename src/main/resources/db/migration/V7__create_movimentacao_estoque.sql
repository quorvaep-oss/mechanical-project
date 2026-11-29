CREATE TABLE movimentacao_estoque (
    id              BIGSERIAL      PRIMARY KEY,
    peca_id         BIGINT         NOT NULL REFERENCES peca (id),
    usuario_id      BIGINT         NOT NULL REFERENCES usuario (id),
    tipo            VARCHAR(10)    NOT NULL,
    quantidade      NUMERIC(12, 3) NOT NULL,
    saldo_anterior  NUMERIC(12, 3) NOT NULL,
    saldo_posterior NUMERIC(12, 3) NOT NULL,
    data            TIMESTAMP      NOT NULL,
    observacao      VARCHAR(255)
);

CREATE INDEX idx_movimentacao_peca_data ON movimentacao_estoque (peca_id, data DESC);
