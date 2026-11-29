CREATE TABLE composicao (
    id                BIGSERIAL    PRIMARY KEY,
    cliente_id        BIGINT       NOT NULL REFERENCES cliente (id),
    tipo              VARCHAR(20)  NOT NULL,
    descricao         VARCHAR(150),
    ativa             BOOLEAN      NOT NULL DEFAULT TRUE,
    data_montagem     DATE         NOT NULL,
    data_desmontagem  DATE,
    criado_em         TIMESTAMP    NOT NULL,
    atualizado_em     TIMESTAMP
);

CREATE TABLE composicao_veiculo (
    id             BIGSERIAL PRIMARY KEY,
    composicao_id  BIGINT    NOT NULL REFERENCES composicao (id),
    veiculo_id     BIGINT    NOT NULL REFERENCES veiculo (id),
    posicao        INTEGER   NOT NULL,
    CONSTRAINT uk_composicao_posicao UNIQUE (composicao_id, posicao),
    CONSTRAINT uk_composicao_veiculo UNIQUE (composicao_id, veiculo_id)
);

CREATE INDEX idx_composicao_cliente ON composicao (cliente_id);
CREATE INDEX idx_composicao_veiculo_veiculo ON composicao_veiculo (veiculo_id);
