CREATE TABLE pagamento (
    id                BIGSERIAL      PRIMARY KEY,
    ordem_servico_id  BIGINT         NOT NULL REFERENCES ordem_servico (id),
    usuario_id        BIGINT         NOT NULL REFERENCES usuario (id),
    forma             VARCHAR(20)    NOT NULL,
    valor             NUMERIC(12, 2) NOT NULL,
    parcelas          INTEGER        NOT NULL DEFAULT 1,
    data_pagamento    TIMESTAMP      NOT NULL,
    observacao        VARCHAR(255),
    CONSTRAINT ck_pagamento_valor_positivo CHECK (valor > 0),
    CONSTRAINT ck_pagamento_parcelas CHECK (parcelas BETWEEN 1 AND 24)
);

CREATE INDEX idx_pagamento_os ON pagamento (ordem_servico_id);
CREATE INDEX idx_pagamento_data ON pagamento (data_pagamento);
