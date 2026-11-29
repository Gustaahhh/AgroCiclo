CREATE TABLE trabalhos (
    id BIGSERIAL PRIMARY KEY,
    cod_fazenda BIGINT NOT NULL REFERENCES propriedades(id),
    cod_usuario BIGINT NOT NULL REFERENCES usuarios(id),
    perfil VARCHAR(30) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('PENDENTE','EM_EXECUCAO','CONCLUIDO','FALHOU')),
    pedido TEXT NOT NULL,
    resultado TEXT,
    mensagem TEXT,
    dta_criacao TIMESTAMP WITH TIME ZONE NOT NULL,
    dta_atualizacao TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_trabalho_fila ON trabalhos(estado,id);
CREATE INDEX idx_trabalho_autor ON trabalhos(cod_fazenda,cod_usuario,id);
