CREATE TABLE orcamento (
    id                BIGSERIAL    PRIMARY KEY,
    ordem_servico_id  BIGINT       NOT NULL REFERENCES ordem_servico (id),
    tipo              VARCHAR(15)  NOT NULL,
    status            VARCHAR(25)  NOT NULL,
    observacao        VARCHAR(500),
    data_envio        TIMESTAMP,
    data_resposta     TIMESTAMP,
    criado_em         TIMESTAMP    NOT NULL,
    atualizado_em     TIMESTAMP
);

CREATE TABLE item_servico (
    id               BIGSERIAL      PRIMARY KEY,
    orcamento_id     BIGINT         NOT NULL REFERENCES orcamento (id),
    os_veiculo_id    BIGINT         NOT NULL REFERENCES ordem_servico_veiculo (id),
    servico_id       BIGINT         NOT NULL REFERENCES servico (id),
    mecanico_id      BIGINT         REFERENCES usuario (id),
    descricao        VARCHAR(150)   NOT NULL,
    horas_estimadas  NUMERIC(5, 2)  NOT NULL,
    valor            NUMERIC(12, 2) NOT NULL,
    aprovado         BOOLEAN,
    status           VARCHAR(15)    NOT NULL,
    data_inicio      TIMESTAMP,
    data_conclusao   TIMESTAMP
);

CREATE TABLE item_peca (
    id               BIGSERIAL      PRIMARY KEY,
    orcamento_id     BIGINT         NOT NULL REFERENCES orcamento (id),
    os_veiculo_id    BIGINT         NOT NULL REFERENCES ordem_servico_veiculo (id),
    peca_id          BIGINT         NOT NULL REFERENCES peca (id),
    quantidade       NUMERIC(12, 3) NOT NULL,
    valor_unitario   NUMERIC(12, 2) NOT NULL,
    aprovado         BOOLEAN,
    aplicado         BOOLEAN        NOT NULL DEFAULT FALSE,
    data_aplicacao   TIMESTAMP
);

CREATE INDEX idx_orcamento_os ON orcamento (ordem_servico_id);
CREATE INDEX idx_item_servico_orcamento ON item_servico (orcamento_id);
CREATE INDEX idx_item_servico_mecanico ON item_servico (mecanico_id);
CREATE INDEX idx_item_servico_os_veiculo ON item_servico (os_veiculo_id);
CREATE INDEX idx_item_peca_orcamento ON item_peca (orcamento_id);
CREATE INDEX idx_item_peca_os_veiculo ON item_peca (os_veiculo_id);
