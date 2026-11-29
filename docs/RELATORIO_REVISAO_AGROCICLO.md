# AgroCiclo — revisão e entrega integral

## Como abrir e iniciar

Extraia o ZIP e abra a pasta `copiaDeFazenda-main - Copia/AgroCiclo` como projeto Maven. Ela contém o backend Spring Boot, o frontend oficial, as migrations, os testes e o Maven Wrapper. As pastas irmãs são as versões anteriores preservadas.

Use Java 21 e seu PostgreSQL configurado. A aplicação continua usando `DB_URL`, `DB_USER` e `DB_PASSWORD`; forneça a senha do seu banco em `DB_PASSWORD` no ambiente de execução. Para Docker Compose, copie `.env.example` para um `.env` local e preencha as variáveis de banco com os valores do seu ambiente. O token da configuração administrativa inicial só é necessário se utilizar esse fluxo. Guarde os valores apenas no ambiente local.

No PowerShell, execute `.\mvnw.cmd spring-boot:run` dentro de `AgroCiclo`. No Linux ou macOS, execute `./mvnw spring-boot:run`. O endereço padrão é `http://localhost:8081/`. O Flyway aplica a nova migração de Termos de Uso ao iniciar.

## Backend e fluxo de acesso

- O cadastro público por e-mail cria um Proprietário mesmo quando existem outras contas. O primeiro login direciona à criação da propriedade. A propriedade fica diretamente vinculada ao usuário, que mantém o acesso sem um registro de funcionário. Contas legadas preservam seus registros.
- Quem administra a fazenda pode criar cargos e funcionários em **Cadastros gerais**. Em **Acesso e segurança → Cadastrar usuário**, o Proprietário escolhe o funcionário ativo, o e-mail, a senha, o perfil Gerente de Campo ou Operador e as fazendas autorizadas que administra.
- Todos entram pela mesma tela. A sessão informa o perfil e a fazenda. A API verifica as permissões, rejeita o acesso a propriedades sem vínculo e mantém CSRF e idempotência. A consulta de tarefas de Operador limita os resultados às tarefas do próprio funcionário antes da paginação.
- As respostas de erro utilizam mensagens de negócio e códigos HTTP apropriados. Falhas inesperadas ganham mensagem genérica para o usuário e detalhes nos logs. As dependências Maven foram mantidas e os imports removidos foram aqueles sem uso comprovado.

## Integração e Termos de Uso

A [migração V8](../src/main/resources/db/migration/V8__termos_de_uso.sql) inclui a minuta `minuta-1`, habilita a versão vigente e mantém os aceites por usuário, versão e data e hora. O servidor exige aceite explícito no autocadastro e na configuração inicial. Usuários já cadastrados confirmam a versão vigente na própria sessão. Uma atualização reapresenta os termos e preserva as versões e os aceites anteriores. Para publicar outra versão, use uma nova migration Flyway que desative a versão vigente e insira a nova versão na mesma transação.

Campos a preencher antes da publicação definitiva: nome ou razão social, CPF ou CNPJ conforme aplicável, endereço institucional, suporte, canal e aviso de privacidade, data de vigência. A minuta requer revisão jurídica. O aceite formaliza as condições de uso e autorizações de tratamento específicas devem ser tratadas separadamente quando aplicáveis.

## Frontend

Os módulos exibem atalhos, menus e ações conforme o perfil. A consulta de registros oferece paginação, detalhes e tabelas de vínculos, incluindo animais no lote, itens da compra e histórico de versões. A edição, a exclusão e a desativação usam as operações existentes da API. Toasts informam o resultado das operações e o modal de termos exige confirmação por checkbox. A identidade visual e as telas do projeto foram preservadas.

## Validação

- Java 21 compilou todas as fontes principais e de teste. A suíte JUnit executou **23 testes com sucesso** em PostgreSQL 18.1 isolado. Os testes cobrem migrações, duas contas proprietárias, duas fazendas, criação e autenticação de funcionários, perfis, isolamento, logout, reenvio, aceite e troca de versão.
- Chromium com Spring Boot e PostgreSQL isolado confirmou o fluxo completo dos três perfis, as diferenças nos menus, o acesso direto bloqueado, a criação de contas, a seleção da fazenda, o isolamento e o novo login depois do logout.
- Um segundo teste de navegador com o backend real confirmou a configuração administrativa inicial, o cadastro de pastagem, lote e animal, os vínculos nos detalhes, a edição, a exclusão, o bloqueio de exclusão com vínculo e a desativação. Em teste de interface com respostas controladas, o Chromium também conferiu o modal, a atualização dos termos, os Toasts e os layouts em 390 px e 1440 px.
- O verificador estático passou em 70 páginas HTML, 38 formulários e 12 scripts. A sintaxe JavaScript passou e todas as referências locais foram encontradas.
- A entrega preserva os arquivos necessários e as versões antigas byte a byte, exceto artefatos gerados excluídos. As migrations V1 a V7 e o Docker Compose ficaram intactos. Os valores incorporados que coincidiam com as credenciais do arquivo de ambiente foram retirados dos modelos/configurações e passam a ser fornecidos pelo ambiente. `AGROCICLO_TEST_DB_PASSWORD` fornece a senha ao perfil de teste.
- O ZIP foi aberto, extraído e comparado ao projeto atualizado. O pacote contém o projeto completo, sem `.env`, credenciais privadas, diretórios `target` ou caches.

## Pendências

A reativação de contas carece de uma operação prevista no projeto original. Os testes usaram Linux e PostgreSQL isolado. O ciclo Maven padrão ficou bloqueado pela resolução de dependências no ambiente. Docker no Windows, envio SMTP e variantes dos formulários secundários ficaram fora da verificação. A compilação e a suíte foram executadas diretamente com Java 21 e JUnit Platform.

## Inventário de arquivos com alterações de conteúdo

- Alterado · `AgroCiclo/.env.example`
- Novo · `AgroCiclo/docs/RELATORIO_REVISAO_AGROCICLO.md`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Config/ApiExceptionHandler.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Config/ContaAtivaFilter.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Config/ContextoUsuario.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Config/ReenvioAspect.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Config/SecurityConfig.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Controller/SessaoController.java`
- Novo · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Controller/TermosUsoController.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/DTO/CadastroProprietarioDTO.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/DTO/SetupDTO.java`
- Novo · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/DTO/TermosUsoDTO.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Repository/TarefaRepository.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Service/SetupService.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Service/TarefaService.java`
- Novo · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Service/TermosUsoService.java`
- Alterado · `AgroCiclo/src/main/java/com/ufs/gestaofazenda/Service/UsuarioService.java`
- Alterado · `AgroCiclo/src/main/resources/application.properties`
- Novo · `AgroCiclo/src/main/resources/db/migration/V8__termos_de_uso.sql`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/acessoSeguranca/acessoSeguranca.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/acessoSeguranca/cadastrarUsuario.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/acessoSeguranca/encerrar.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/agricultura.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/cadastrarTalhao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/cicloCultivo.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/colheita.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/custoSafra.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/manejoLavoura.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/agricultura/planejaSafra.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/cadastroGerais/cadastrarCargo.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/cadastroGerais/cadastrarFuncionanrio.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/cadastroGerais/cadastrarPropriedade.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/cadastroGerais/cadastroGerais.html`
- Novo · `AgroCiclo/src/main/resources/static/fazendaweb/cadastros.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/aplicacao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/cadastrarFornecedor.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/cadastrarItem.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/compraRecebida.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/consultarEstoque.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/estoqueCompras.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/estoqueCompra/movimentacaoEstoque.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/financeiro/financeiro.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/financeiro/fluxoCaixa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/financeiro/registrarDespesa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/financeiro/registrarLiquidacao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/financeiro/registrarRefeita.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/agrociclo-api.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/api-forms.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/cadastro-proprietario.js`
- Novo · `AgroCiclo/src/main/resources/static/fazendaweb/js/cadastros-config.js`
- Novo · `AgroCiclo/src/main/resources/static/fazendaweb/js/cadastros.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/modulos-api.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/operacoes-implementadas.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/js/setup.js`
- Novo · `AgroCiclo/src/main/resources/static/fazendaweb/js/termos-uso.js`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/login.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/abastecimento.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/cadastrarMaquinario.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/maquinarioFrota.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/planejaManutencao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/registraManutencao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/maquinarioFrota/registrarHoras.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/cadastrarAnimal.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/cadastrarLote.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/cadastrarPastagem.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/custoLote.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/evolucaoPeso.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/movimentaPastagem.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/pecuaria.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/producaoPecuaria.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/registrarPesagem.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pecuria/transferirAnimal.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pessoaTarefa/acompanharTarefa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pessoaTarefa/atribuirTarefa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pessoaTarefa/custoTarefa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pessoaTarefa/pessoaTarefa.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/pessoaTarefa/registrarExecucao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/principal.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/relatorioAlerta/relatorioAlerta.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/sanidadeAnimal/agendarAcao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/sanidadeAnimal/calendarioSanitario.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/sanidadeAnimal/registrarAplicacao.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/sanidadeAnimal/sanidadeAnimal.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/setup.html`
- Alterado · `AgroCiclo/src/main/resources/static/fazendaweb/style.css`
- Alterado · `AgroCiclo/src/main/resources/static/index.html`
- Alterado · `AgroCiclo/src/test/java/com/ufs/gestaofazenda/FluxosIntegracaoTests.java`
- Alterado · `AgroCiclo/src/test/resources/application.properties`
