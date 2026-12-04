CREATE TABLE usuario (
    id             BIGSERIAL    PRIMARY KEY,
    nome           VARCHAR(120) NOT NULL,
    email          VARCHAR(160) NOT NULL,
    senha          VARCHAR(100) NOT NULL,
    perfil         VARCHAR(20)  NOT NULL,
    especialidades VARCHAR(255),
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      TIMESTAMP    NOT NULL,
    atualizado_em  TIMESTAMP
);

CREATE UNIQUE INDEX uk_usuario_email ON usuario (LOWER(email));
CREATE INDEX idx_usuario_perfil ON usuario (perfil);
