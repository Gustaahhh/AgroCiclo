// Cada tipo declara as colunas principais e os campos que aparecem nos detalhes.
export const modulos = {
    pecuaria: 'Pecuária',
    gerais: 'Cadastros gerais',
    agricultura: 'Agricultura',
    sanidade: 'Sanidade animal',
    estoque: 'Estoque e compras',
    pessoas: 'Pessoas e tarefas',
    maquinas: 'Maquinário e frota',
    financeiro: 'Financeiro',
    alertas: 'Relatórios e alertas',
    acesso: 'Acesso e segurança',
};

export const registros = {
    animais: {
        modulo: 'pecuaria', titulo: 'Animais', id: 'animalId', perfil: 'todos',
        novo: 'pecuria/cadastrarAnimal.html',
        colunas: 'identificacao especie raca peso ativo',
        detalhes: 'codLoteAtual idadeMeses dtaNascimento dtaEntrada dtaBaixa motivoBaixa observacoes',
        reativar: true, situacao: { acao: 'baixar', rotulo: 'Dar baixa', rota: 'baixa', mensagem: 'Baixa do animal registrada.' },
        relacoes: [['Pesagens do animal', 'pesagens', 'codAnimal'], ['Histórico de lotes', 'vinculos-animal-lote', 'codAnimal']],
    },
    lotes: {
        modulo: 'pecuaria', titulo: 'Lotes', id: 'loteId', perfil: 'todos',
        novo: 'pecuria/cadastrarLote.html', colunas: 'identificacao dtaFormacao ativo',
        detalhes: 'codPastagemAtual dtaEncerramento',
        reativar: true, situacao: { acao: 'encerrar', rotulo: 'Encerrar lote', rota: 'encerramento', mensagem: 'Lote encerrado.' },
        relacoes: [['Animais no lote', 'animais', 'codLoteAtual'], ['Histórico de vínculos', 'vinculos-animal-lote', 'codLote']],
    },
    pastagens: {
        modulo: 'pecuaria', titulo: 'Pastagens', id: 'pastagemId',
        novo: 'pecuria/cadastrarPastagem.html', colunas: 'identificacao ativa', detalhes: 'descricao',
        edicao: 'identificacao descricao', inativar: true, reativar: true,
        relacoes: [['Lotes na pastagem', 'lotes', 'codPastagemAtual']],
    },
    pesagens: {
        modulo: 'pecuaria', titulo: 'Pesagens', id: 'pesagemId', perfil: 'todos',
        novo: 'pecuria/registrarPesagem.html', acaoNova: 'Registrar pesagem', criarTodos: true, colunas: 'dtaPesagem peso codAnimal codLote',
        detalhes: 'composicao observacao',
    },
    'vinculos-animal-lote': {
        modulo: 'pecuaria', titulo: 'Vínculos entre animais e lotes', id: 'vinculoAnimalLoteId', perfil: 'todos',
        colunas: 'codAnimal codLote dtaInicio dtaFim',
    },
    'movimentacoes-pastagem': {
        modulo: 'pecuaria', titulo: 'Movimentações de pastagem', id: 'movimentacaoPastagemId',
        novo: 'pecuria/movimentaPastagem.html', acaoNova: 'Movimentar lote', colunas: 'dtaOperacao codLote codOrigem codDestino',
    },
    'producoes-pecuarias': {
        modulo: 'pecuaria', titulo: 'Produção pecuária', id: 'producaoPecuariaId', perfil: 'todos',
        novo: 'pecuria/producaoPecuaria.html', acaoNova: 'Registrar produção', criarTodos: true,
        colunas: 'produto dtaOperacao quantidade unidade', detalhes: 'codAnimal codLote destinacao avisoCarencia',
    },
    fazendas: {
        modulo: 'gerais', titulo: 'Propriedades', id: 'fazendaId', perfil: 'todos',
        novo: 'cadastroGerais/cadastrarPropriedade.html', criarProprietario: true, editarProprietario: true,
        colunas: 'nome areaHectares ativa', detalhes: 'localizacao responsavel dtaCadastro',
        edicao: 'nome areaHectares localizacao responsavel', inativar: true, reativar: true,
    },
    funcionarios: {
        modulo: 'gerais', titulo: 'Funcionários', id: 'funcionarioId',
        novo: 'cadastroGerais/cadastrarFuncionanrio.html', colunas: 'nome equipe ativo',
        detalhes: 'codCargo horarioTrabalho custoHoraIndividual custoHoraEfetivo',
        edicao: 'nome equipe horarioTrabalho codCargo custoHoraIndividual', inativar: true, reativar: true,
    },
    cargos: {
        modulo: 'gerais', titulo: 'Cargos', id: 'cargoId', perfil: 'proprietario',
        novo: 'cadastroGerais/cadastrarCargo.html', colunas: 'nome custoHoraReferencia ativo', detalhes: 'atribuicoes',
        edicao: 'nome atribuicoes custoHoraReferencia', inativar: true, reativar: true,
        relacoes: [['Funcionários no cargo', 'funcionarios', 'codCargo']],
    },
    talhoes: {
        modulo: 'agricultura', titulo: 'Talhões', id: 'talhaoId', novo: 'agricultura/cadastrarTalhao.html',
        colunas: 'identificacao areaHectares ativo', detalhes: 'localizacao descricaoLimites dtaCadastro',
        edicao: 'identificacao areaHectares localizacao descricaoLimites', inativar: true, reativar: true,
        relacoes: [['Safras do talhão', 'safras', 'codTalhao'], ['Histórico de limites', 'versoes-limites', 'codTalhao']],
    },
    'versoes-limites': {
        modulo: 'agricultura', titulo: 'Histórico de limites', id: 'versaoLimitesId',
        colunas: 'codTalhao dtaRegistro', detalhes: 'descricaoLimites',
    },
    'versoes-planejamento': {
        modulo: 'agricultura', titulo: 'Versões de planejamento', id: 'versaoPlanejamentoId',
        colunas: 'codPlano versao dtaInicio dtaFim', detalhes: 'operacoes',
    },
    safras: {
        modulo: 'agricultura', titulo: 'Safras', id: 'safraId', novo: 'agricultura/planejaSafra.html#cadastrarSafra', acaoNova: 'Planejar safra',
        colunas: 'identificacao cultura dtaInicio status',
        detalhes: 'codTalhao variedade dtaFimPrevista areaPlantadaHa observacoes',
        relacoes: [['Planos de manejo', 'planos-manejo', 'codSafra'], ['Etapas de cultivo', 'etapas-cultivo', 'codSafra'], ['Colheitas', 'producoes-colheita', 'codSafra']],
    },
    'etapas-cultivo': {
        modulo: 'agricultura', titulo: 'Etapas de cultivo', id: 'etapaCultivoId',
        novo: 'agricultura/cicloCultivo.html', acaoNova: 'Registrar etapa', colunas: 'etapa codSafra dtaOperacao', detalhes: 'observacoes',
    },
    'planos-manejo': {
        modulo: 'agricultura', titulo: 'Planos de manejo', id: 'planoManejoId',
        novo: 'agricultura/planejaSafra.html#cadastrarPlano', acaoNova: 'Criar plano de manejo', colunas: 'codSafra dtaInicio dtaFim versao',
        detalhes: 'operacoes', edicao: 'codSafra dtaInicio dtaFim operacoes',
        relacoes: [['Histórico de versões', 'versoes-planejamento', 'codPlano']],
    },
    manejos: {
        modulo: 'agricultura', titulo: 'Manejos', id: 'manejoId',
        novo: 'agricultura/manejoLavoura.html', acaoNova: 'Registrar manejo', colunas: 'operacao codSafra dtaOperacao', detalhes: 'codResponsavel',
    },
    'producoes-colheita': {
        modulo: 'agricultura', titulo: 'Colheitas', id: 'producaoColheitaId',
        novo: 'agricultura/colheita.html', acaoNova: 'Registrar colheita', colunas: 'dtaOperacao codSafra quantidade unidade',
        detalhes: 'parcial justificativaPerda',
    },
    'calendarios-sanitarios': {
        modulo: 'sanidade', titulo: 'Calendários sanitários', id: 'calendarioSanitarioId',
        novo: 'sanidadeAnimal/calendarioSanitario.html', colunas: 'acao especie dtaPrevista',
        detalhes: 'codLote codProduto intervaloDias orientacaoTecnica',
        relacoes: [['Agendamentos do calendário', 'agendamentos-sanitarios', 'codCalendario']],
    },
    'agendamentos-sanitarios': {
        modulo: 'sanidade', titulo: 'Agendamentos sanitários', id: 'agendamentoSanitarioId',
        novo: 'sanidadeAnimal/agendarAcao.html', acaoNova: 'Agendar ação', colunas: 'dtaPrevista codAnimal codLote concluido',
        detalhes: 'codCalendario codResponsavel',
        relacoes: [['Aplicações do agendamento', 'aplicacoes', 'codAgendamento']],
    },
    aplicacoes: {
        modulo: 'sanidade', titulo: 'Aplicações', id: 'aplicacaoId', perfil: 'todos',
        novo: 'sanidadeAnimal/registrarAplicacao.html', acaoNova: 'Registrar aplicação', criarTodos: true,
        colunas: 'dtaOperacao codPartida quantidade unidade',
        detalhes: 'codSafra codAnimal codLote codTarefa codManejo codAgendamento codResponsavel dosagem orientacaoTecnica carenciaDias custo referencia',
    },
    fornecedores: {
        modulo: 'estoque', titulo: 'Fornecedores', id: 'fornecedorId', novo: 'estoqueCompra/cadastrarFornecedor.html',
        colunas: 'identificacao ativo', detalhes: 'contato', edicao: 'identificacao contato', inativar: true, reativar: true,
        relacoes: [['Compras do fornecedor', 'compras', 'codFornecedor']],
    },
    compras: {
        modulo: 'estoque', titulo: 'Compras', id: 'compraId', novo: 'estoqueCompra/compraRecebida.html', acaoNova: 'Registrar compra recebida',
        colunas: 'referencia dtaOperacao total', detalhes: 'codFornecedor',
        relacoes: [['Itens da compra', 'itens-compra', 'codCompra']],
    },
    'itens-compra': {
        modulo: 'estoque', titulo: 'Itens de compra', id: 'itemCompraId',
        colunas: 'codCompra codItem quantidade unidade valorUnitario', detalhes: 'codigoLote dtaValidade',
    },
    'estoque/itens': {
        modulo: 'estoque', titulo: 'Itens de estoque', id: 'itemEstoqueId', perfil: 'todos',
        novo: 'estoqueCompra/cadastrarItem.html', colunas: 'codigo nome categoria saldo unidadeMedida ativo',
        detalhes: 'estoqueMinimo abaixoMinimo', edicao: 'codigo nome categoria unidadeMedida estoqueMinimo', inativar: true, reativar: true,
        relacoes: [['Partidas do item', 'estoque/partidas', 'codItem']],
    },
    'estoque/partidas': {
        modulo: 'estoque', titulo: 'Partidas', id: 'partidaEstoqueId', perfil: 'todos',
        novo: 'estoqueCompra/movimentacaoEstoque.html#entradaPartida', acaoNova: 'Registrar entrada',
        colunas: 'codigoLote codItem dtaValidade quantidadeAtual',
        detalhes: 'codCompra dtaEntrada quantidadeInicial valorUnitarioOrigem referenciaOrigem',
    },
    'estoque/movimentacoes': {
        modulo: 'estoque', titulo: 'Movimentações de estoque', id: 'movimentacaoEstoqueId', perfil: 'todos',
        novo: 'estoqueCompra/movimentacaoEstoque.html#saidaPartida', acaoNova: 'Registrar saída ou descarte', colunas: 'tipo dtaOperacao codPartida quantidade',
        detalhes: 'motivo valorTotalOrigem codSafra codLote codTarefa referenciaOrigem codResponsavel',
    },
    tarefas: {
        modulo: 'pessoas', titulo: 'Tarefas', id: 'tarefaId', perfil: 'todos',
        novo: 'pessoaTarefa/atribuirTarefa.html', acaoNova: 'Atribuir tarefa', colunas: 'atividade codExecutante dtaInicioPrevisto status',
        detalhes: 'local codSafra codLote dtaFimPrevisto dtaInicioReal dtaFimReal taxaPreservada duracaoHoras custoMaoObra observacoes',
    },
    maquinas: {
        modulo: 'maquinas', titulo: 'Máquinas', id: 'maquinaId', novo: 'maquinarioFrota/cadastrarMaquinario.html',
        colunas: 'identificacao modelo ano ativo', detalhes: 'chassi abastecivel unidadeMedidor leitura dtaLeitura',
        edicao: 'identificacao modelo ano chassi abastecivel', preservar: 'unidadeMedidor leitura dtaLeitura', inativar: true, reativar: true,
        relacoes: [['Planos de manutenção', 'planos-manutencao', 'codMaquina'], ['Manutenções', 'manutencoes', 'codMaquina']],
    },
    'planos-manutencao': {
        modulo: 'maquinas', titulo: 'Planos de manutenção', id: 'planoManutencaoId',
        novo: 'maquinarioFrota/planejaManutencao.html', acaoNova: 'Planejar manutenção', colunas: 'servico codMaquina dtaPrevista concluido',
        detalhes: 'limiteMedidor',
    },
    manutencoes: {
        modulo: 'maquinas', titulo: 'Manutenções', id: 'manutencaoId',
        novo: 'maquinarioFrota/registraManutencao.html', acaoNova: 'Registrar manutenção', colunas: 'servico codMaquina dtaOperacao tipo',
        detalhes: 'codPlano pecas custo referencia codSafra codLote codTarefa codLancamento',
    },
    'usos-maquina': {
        modulo: 'maquinas', titulo: 'Leituras de máquinas', id: 'usoMaquinaId', perfil: 'todos',
        novo: 'maquinarioFrota/registrarHoras.html', acaoNova: 'Registrar leitura', criarTodos: true, colunas: 'codMaquina dtaOperacao leitura',
        detalhes: 'intervaloUso codSafra codLote codTarefa',
    },
    abastecimentos: {
        modulo: 'maquinas', titulo: 'Abastecimentos', id: 'abastecimentoId', perfil: 'todos',
        novo: 'maquinarioFrota/abastecimento.html', acaoNova: 'Registrar abastecimento', criarTodos: true, colunas: 'codMaquina dtaOperacao litros',
        detalhes: 'custo leitura referencia codSafra codLote codTarefa codLancamento',
    },
    lancamentos: {
        modulo: 'financeiro', titulo: 'Lançamentos', id: 'lancamentoId', perfil: 'proprietario',
        novo: 'financeiro/financeiro.html', acaoNova: 'Abrir financeiro', colunas: 'tipo categoria dtaOperacao valor valorLiquidado',
        detalhes: 'descricao referencia emitente codSafra codLote codTarefa codProducaoColheita codProducaoPecuaria produto compraEstoque avisoCarencia',
        relacoes: [['Liquidações do lançamento', 'liquidacoes', 'codLancamento']],
    },
    liquidacoes: {
        modulo: 'financeiro', titulo: 'Liquidações', id: 'liquidacaoId', perfil: 'proprietario',
        novo: 'financeiro/registrarLiquidacao.html', acaoNova: 'Registrar liquidação', colunas: 'codLancamento dtaOperacao valor', detalhes: 'comprovante',
    },
    'configuracoes-alerta': {
        modulo: 'alertas', titulo: 'Configurações de alerta', id: 'configuracaoAlertaId',
        novo: 'relatorioAlerta/configAlertas.html', acaoNova: 'Configurar alertas', colunas: 'diasVacina diasValidade diasManutencao ativo',
        detalhes: 'margemHoras margemKm', edicao: 'diasVacina diasValidade diasManutencao margemHoras margemKm',
        inativar: true, reativar: true,
    },
    usuarios: {
        modulo: 'acesso', titulo: 'Usuários', id: 'usuarioId', perfil: 'proprietario',
        novo: 'acessoSeguranca/cadastrarUsuario.html', acaoNova: 'Criar conta de funcionário', colunas: 'login perfil ativo',
        detalhes: 'email codFuncionario dtaCadastro codFazendas',
        edicao: 'email', editarPor: id => `/api/usuarios/${id}/email`, desativar: true, reativar: true,
        relacoes: [['Propriedades vinculadas', 'fazendas', 'codFazendas']],
    },
};

const comuns = {
    identificacao: 'Identificação', nome: 'Nome', especie: 'Espécie', raca: 'Raça', peso: 'Peso (kg)',
    ativo: 'Ativo', ativa: 'Ativa', concluido: 'Concluído', parcial: 'Parcial', tipo: 'Tipo',
    valor: 'Valor', total: 'Total', valorLiquidado: 'Valor liquidado', saldo: 'Saldo',
    descricao: 'Descrição', descricaoLimites: 'Descrição dos limites', observacao: 'Observação',
    observacoes: 'Observações', areaHectares: 'Área (ha)', areaPlantadaHa: 'Área plantada (ha)',
    localizacao: 'Localização', custoHoraReferencia: 'Custo-hora de referência',
    custoHoraIndividual: 'Custo-hora individual', custoHoraEfetivo: 'Custo-hora efetivo',
    horarioTrabalho: 'Horário de trabalho', atribuicoes: 'Atribuições', contato: 'Contato',
    dtaCadastro: 'Cadastro', dtaRegistro: 'Registro', versao: 'Versão', operacoes: 'Operações', dtaOperacao: 'Data da operação', dtaPesagem: 'Data da pesagem',
    dtaEntrada: 'Entrada', dtaFormacao: 'Formação', dtaNascimento: 'Nascimento', idadeMeses: 'Idade na entrada (meses)', dtaBaixa: 'Data da baixa', motivoBaixa: 'Motivo da baixa', dtaEncerramento: 'Data de encerramento',
    dtaInicio: 'Início', dtaFim: 'Fim', dtaFimPrevista: 'Fim previsto', dtaPrevista: 'Data prevista',
    dtaValidade: 'Validade', dtaLeitura: 'Data da leitura', dtaInicioPrevisto: 'Início previsto',
    dtaFimPrevisto: 'Fim previsto', dtaInicioReal: 'Início real', dtaFimReal: 'Fim real',
    codAnimal: 'Animal', codLote: 'Lote', codLoteAtual: 'Lote atual', codPastagemAtual: 'Pastagem atual',
    codTalhao: 'Talhão', codSafra: 'Safra', codCargo: 'Cargo', codFazendas: 'Propriedades',
    codFuncionario: 'Funcionário', codExecutante: 'Executante', codResponsavel: 'Responsável',
    codFornecedor: 'Fornecedor', codCompra: 'Compra', codItem: 'Item', codPartida: 'Partida',
    codTarefa: 'Tarefa', codManejo: 'Manejo', codAgendamento: 'Agendamento', codCalendario: 'Calendário',
    codMaquina: 'Máquina', codLancamento: 'Lançamento', codPlano: 'Plano', codOrigem: 'Origem',
    codDestino: 'Destino', codProduto: 'Produto', codProducaoPecuaria: 'Produção pecuária',
    codProducaoColheita: 'Colheita', servico: 'Serviço', operacao: 'Operação', acao: 'Ação',
    codigo: 'Código', codigoLote: 'Código do lote', referencia: 'Referência', destinacao: 'Destinação',
    margemKm: 'Margem (km)', limiteMedidor: 'Limite do medidor', unidadeMedida: 'Unidade de medida',
    abastecivel: 'Abastecível', justificativaPerda: 'Justificativa de perda', pecas: 'Peças', email: 'E-mail',
};

export function rotulo(campo) {
    return comuns[campo] || campo.replace(/([a-z])([A-Z])/g, '$1 $2').replace(/^./, letra => letra.toUpperCase());
}

export const camposEdicao = {
    nome: { requerido: true }, identificacao: { requerido: true }, contato: { requerido: true, mascara: 'contato' },
    descricao: { tipo: 'textarea', requerido: true }, atribuicoes: { tipo: 'textarea', requerido: true },
    descricaoLimites: { tipo: 'textarea' }, areaHectares: { tipo: 'number', min: '0', requerido: true },
    responsavel: { requerido: true }, horarioTrabalho: { requerido: true },
    custoHoraReferencia: { tipo: 'number', min: '0', requerido: true },
    custoHoraIndividual: { tipo: 'number', min: '0', proprietario: true },
    codCargo: { tipo: 'select', requerido: true, opcoes: '/api/cargos/opcoes', id: 'cargoId', rotulo: 'nome' },
    codSafra: { tipo: 'select', requerido: true, opcoes: '/api/safras/opcoes', id: 'safraId', rotulo: 'identificacao' },
    dtaInicio: { tipo: 'date', requerido: true }, dtaFim: { tipo: 'date', requerido: true },
    operacoes: { tipo: 'textarea', requerido: true },
    email: { tipo: 'email', requerido: true }, modelo: { requerido: true },
    ano: { tipo: 'number', min: '1900', passo: '1', requerido: true }, abastecivel: { tipo: 'checkbox' },
    categoria: { tipo: 'select', requerido: true, valores: ['INSUMO', 'DEFENSIVO', 'RACAO', 'VACINA', 'MEDICAMENTO'] },
    unidadeMedida: { requerido: true }, estoqueMinimo: { tipo: 'number', min: '0', requerido: true },
    diasVacina: { tipo: 'number', min: '0', passo: '1', requerido: true },
    diasValidade: { tipo: 'number', min: '0', passo: '1', requerido: true },
    diasManutencao: { tipo: 'number', min: '0', passo: '1', requerido: true },
    margemHoras: { tipo: 'number', min: '0', requerido: true },
    margemKm: { tipo: 'number', min: '0', requerido: true },
};

export function podeConsultar(config, perfil) {
    return !!config && (config.perfil === 'todos' || perfil === 'PROPRIETARIO'
        || (!config.perfil && perfil === 'GERENTE_CAMPO'));
}

export function urlRegistro(modulo, tipo) {
    const params = new URLSearchParams({ modulo });
    if (tipo) params.set('tipo', tipo);
    return '/fazendaweb/cadastros.html?' + params;
}

export function podeCadastrar(config, perfil) {
    return !!config.novo && (perfil === 'PROPRIETARIO'
        || (perfil === 'OPERADOR' && config.criarTodos)
        || (perfil === 'GERENTE_CAMPO' && !config.criarProprietario));
}

export function podeEditar(config, perfil) {
    return !!config.edicao && (perfil === 'PROPRIETARIO'
        || (perfil === 'GERENTE_CAMPO' && !config.editarProprietario));
}

export function podeReativar(config, perfil) {
    return !!config.reativar && podeAlterarSituacao(config, perfil);
}

export function podeAlterarSituacao(config, perfil) {
    return !!(config.inativar || config.desativar || config.situacao) && perfil === 'PROPRIETARIO';
}
