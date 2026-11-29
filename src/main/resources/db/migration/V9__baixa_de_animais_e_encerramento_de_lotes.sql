ALTER TABLE animais ADD COLUMN dta_baixa DATE;
ALTER TABLE animais ADD COLUMN motivo_baixa VARCHAR(20);
ALTER TABLE animais ADD CONSTRAINT ck_animais_baixa CHECK (
    (dta_baixa IS NULL AND motivo_baixa IS NULL)
    OR (ativo = FALSE AND dta_baixa IS NOT NULL AND dta_baixa >= data_entrada
        AND motivo_baixa IS NOT NULL AND motivo_baixa IN ('VENDA', 'OBITO', 'OUTRO'))
);
ALTER TABLE lotes ADD COLUMN dta_encerramento DATE;
ALTER TABLE lotes ADD CONSTRAINT ck_lotes_encerramento CHECK (
    dta_encerramento IS NULL OR (ativo = FALSE AND dta_encerramento >= data_formacao)
);
