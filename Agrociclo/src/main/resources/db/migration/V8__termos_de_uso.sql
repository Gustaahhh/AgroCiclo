CREATE TABLE termos_uso (
    versao VARCHAR(40) PRIMARY KEY,
    titulo VARCHAR(160) NOT NULL,
    conteudo TEXT NOT NULL,
    vigente BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX uk_termos_uso_vigente
    ON termos_uso (vigente) WHERE vigente;

CREATE TABLE aceite_termos_uso (
    cod_usuario BIGINT NOT NULL REFERENCES usuarios(id),
    versao VARCHAR(40) NOT NULL REFERENCES termos_uso(versao),
    aceito_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cod_usuario, versao)
);

INSERT INTO termos_uso (versao, titulo, conteudo, vigente)
VALUES ('minuta-1', 'Termos de Uso do AgroCiclo', $termos$
Minuta para revisão jurídica. Preencher os dados institucionais e revisar este texto antes da publicação definitiva.

1. Finalidade
O AgroCiclo organiza informações de propriedades rurais e apoia a gestão de equipes e tarefas, agricultura, pecuária, sanidade animal, estoque e compras, máquinas, finanças, relatórios e alertas. Os registros e relatórios apoiam decisões operacionais e devem ser conferidos pelos responsáveis por cada atividade.

2. Contas, propriedade e perfis
O Proprietário cadastra a conta e a propriedade, administra os acessos e vincula usuários às propriedades autorizadas. Gerentes de Campo e Operadores utilizam as funções habilitadas para o respectivo perfil e propriedade. Cada usuário deve manter seus dados corretos, proteger as credenciais, encerrar a sessão em equipamentos compartilhados e comunicar suspeitas de uso indevido ao responsável pela propriedade ou ao canal de suporte.

3. Registros e uso da plataforma
Use a plataforma para atividades autorizadas. Confira os dados inseridos, obtenha as autorizações necessárias quando registrar dados de terceiros e preserve o sigilo das informações a que tiver acesso. É vedado usar credenciais alheias, acessar propriedades sem autorização, adulterar informações ou interferir no funcionamento do serviço. O Proprietário deve manter os vínculos atualizados e solicitar a desativação de acessos que deixarem de ser necessários.

4. Dados pessoais
A plataforma registra dados de conta, vínculo e perfil, dados dos colaboradores incluídos na gestão da propriedade, registros de auditoria e a versão, o usuário e o horário do aceite. O aviso de privacidade deve informar o responsável pelo tratamento, as finalidades, bases legais, compartilhamentos, prazos de retenção e canais para exercer direitos previstos na legislação aplicável. O aceite destes Termos formaliza a concordância com as condições de uso. Eventual consentimento para uma finalidade de tratamento específica deve ser solicitado separadamente, quando cabível.

5. Disponibilidade e acesso
Manutenção, falhas técnicas ou indisponibilidade da conexão podem interromper o acesso. Confira informações relevantes antes de usá-las como base de decisões, obrigações ou comunicações oficiais. O encerramento da sessão finaliza o acesso naquele dispositivo. A desativação de uma conta segue as permissões da plataforma e a preservação do histórico depende da finalidade dos registros e das obrigações aplicáveis.

6. Atualizações e contato
A plataforma apresenta a versão vigente e pode solicitar novo aceite quando os Termos forem atualizados. Os aceites anteriores permanecem associados às respectivas versões. Dúvidas sobre o serviço ou pedidos relacionados a dados pessoais devem ser enviados aos canais indicados abaixo.

Responsável pelo serviço: [NOME OU RAZÃO SOCIAL]
Identificação institucional: [CPF OU CNPJ, CONFORME APLICÁVEL]
Endereço: [ENDEREÇO INSTITUCIONAL]
Suporte: [CANAL DE SUPORTE]
Privacidade: [CANAL PARA SOLICITAÇÕES E AVISO DE PRIVACIDADE]
Vigência definitiva: [DATA A DEFINIR APÓS REVISÃO JURÍDICA]
$termos$, TRUE);
