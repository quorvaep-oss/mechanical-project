CREATE TABLE veiculo (
    id             BIGSERIAL    PRIMARY KEY,
    cliente_id     BIGINT       NOT NULL REFERENCES cliente (id),
    tipo           VARCHAR(20)  NOT NULL,
    placa          VARCHAR(7)   NOT NULL,
    marca          VARCHAR(60)  NOT NULL,
    modelo         VARCHAR(120) NOT NULL,
    codigo_fipe    VARCHAR(10),
    ano_fabricacao INTEGER,
    ano_modelo     INTEGER,
    chassi         VARCHAR(17),
    renavam        VARCHAR(11),
    eixos          INTEGER,
    km_atual       BIGINT,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      TIMESTAMP    NOT NULL,
    atualizado_em  TIMESTAMP,
    CONSTRAINT uk_veiculo_placa UNIQUE (placa)
);

CREATE INDEX idx_veiculo_cliente ON veiculo (cliente_id);
