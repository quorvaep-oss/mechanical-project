CREATE TABLE cliente (
    id            BIGSERIAL    PRIMARY KEY,
    tipo_pessoa   VARCHAR(2)   NOT NULL,
    nome          VARCHAR(150) NOT NULL,
    cpf_cnpj      VARCHAR(14)  NOT NULL,
    telefone      VARCHAR(20),
    email         VARCHAR(160),
    cep           VARCHAR(8),
    logradouro    VARCHAR(150),
    numero        VARCHAR(20),
    complemento   VARCHAR(100),
    bairro        VARCHAR(100),
    cidade        VARCHAR(100),
    uf            VARCHAR(2),
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMP    NOT NULL,
    atualizado_em TIMESTAMP,
    CONSTRAINT uk_cliente_cpf_cnpj UNIQUE (cpf_cnpj)
);

CREATE INDEX idx_cliente_nome ON cliente (LOWER(nome));
