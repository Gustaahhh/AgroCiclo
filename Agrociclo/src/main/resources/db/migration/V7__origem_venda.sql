-- Registros anteriores permanecem com origem produtiva desconhecida quando ausente.
ALTER TABLE lancamentos ADD COLUMN cod_producao_colheita BIGINT REFERENCES producoes_colheita(id);
ALTER TABLE lancamentos ADD COLUMN cod_producao_pecuaria BIGINT REFERENCES producoes_pecuarias(id);
ALTER TABLE lancamentos ADD COLUMN produto VARCHAR(2000);
ALTER TABLE lancamentos ADD CONSTRAINT ck_lancamento_origem_produtiva CHECK (cod_producao_colheita IS NULL OR cod_producao_pecuaria IS NULL);
