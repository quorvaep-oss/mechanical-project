CREATE SEQUENCE os_numero_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE ordem_servico (
    id                    BIGSERIAL      PRIMARY KEY,
    numero                VARCHAR(12)    NOT NULL,
    cliente_id            BIGINT         NOT NULL REFERENCES cliente (id),
    usuario_abertura_id   BIGINT         NOT NULL REFERENCES usuario (id),
    status                VARCHAR(25)    NOT NULL,
    queixa_cliente        VARCHAR(1000)  NOT NULL,
    diagnostico           VARCHAR(2000),
    data_abertura         TIMESTAMP      NOT NULL,
    data_previsao         TIMESTAMP,
    data_inicio_execucao  TIMESTAMP,
    data_conclusao        TIMESTAMP,
    data_faturamento      TIMESTAMP,
    data_entrega          TIMESTAMP,
    data_cancelamento     TIMESTAMP,
    motivo_cancelamento   VARCHAR(255),
    valor_total           NUMERIC(12, 2) NOT NULL DEFAULT 0,
    criado_em             TIMESTAMP      NOT NULL,
    atualizado_em         TIMESTAMP,
    CONSTRAINT uk_ordem_servico_numero UNIQUE (numero)
);

CREATE TABLE ordem_servico_veiculo (
    id                 BIGSERIAL     PRIMARY KEY,
    ordem_servico_id   BIGINT        NOT NULL REFERENCES ordem_servico (id),
    veiculo_id         BIGINT        NOT NULL REFERENCES veiculo (id),
    km_entrada         BIGINT,
    nivel_combustivel  VARCHAR(15),
    avarias            VARCHAR(1000),
    CONSTRAINT uk_os_veiculo UNIQUE (ordem_servico_id, veiculo_id)
);

CREATE INDEX idx_os_cliente ON ordem_servico (cliente_id);
CREATE INDEX idx_os_status ON ordem_servico (status);
CREATE INDEX idx_os_data_abertura ON ordem_servico (data_abertura DESC);
CREATE INDEX idx_os_veiculo_veiculo ON ordem_servico_veiculo (veiculo_id);
