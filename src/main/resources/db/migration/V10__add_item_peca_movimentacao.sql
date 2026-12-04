-- Liga a baixa/estorno de estoque ao item de peça da OS que a originou.
ALTER TABLE movimentacao_estoque ADD COLUMN item_peca_id BIGINT REFERENCES item_peca (id);

CREATE INDEX idx_movimentacao_item_peca ON movimentacao_estoque (item_peca_id);
