import { modulos, registros, podeConsultar, podeCadastrar, podeEditar,
    podeAlterarSituacao, podeReativar } from './cadastros-config.js';

const perfis = ['PROPRIETARIO', 'GERENTE_CAMPO', 'OPERADOR'];
const operacoesComplementares = {
    gerais: [['Cadastros elegíveis', 'Excluir sem histórico e sem vínculos dependentes', [0]]],
    pecuaria: [['Animais', 'Transferir entre lotes', [0, 1]], ['Pesagens', 'Consultar evolução de peso', [0, 1, 2]]],
    pessoas: [['Tarefas', 'Registrar execução de tarefa autorizada', [0, 2]]],
    financeiro: [['Fluxo de caixa', 'Consultar', [0]]],
    alertas: [
        ['Central de alertas', 'Consultar', [0, 1]],
        ['Resumo de alertas', 'Solicitar por e-mail', [0, 1]],
        ['Relatórios analíticos', 'Consultar e exportar', [0]],
    ],
    acesso: [
        ['Sessão', 'Entrar e sair', [0, 1, 2]],
        ['Meu perfil', 'Alterar e-mails e senha', [0]],
        ['Auditoria', 'Consultar histórico', [0]],
    ],
};
const select = document.getElementById('moduloPermissoes');
const tabela = document.getElementById('linhasPermissoes');

function linha(titulo, acao, permitido) {
    const linha = document.createElement('tr');
    const registro = document.createElement('th');
    registro.scope = 'row';
    registro.textContent = titulo;
    linha.append(registro);
    linha.insertCell().textContent = acao;
    perfis.forEach((perfil, indice) => {
        const acesso = document.createElement('span');
        const permite = permitido(perfil, indice);
        acesso.className = 'indicadorRegistro';
        acesso.dataset.ativo = String(permite);
        acesso.textContent = permite ? 'Sim' : 'Não';
        linha.insertCell().append(acesso);
    });
    return linha;
}

function renderizar() {
    const modulo = select.value;
    const linhas = document.createDocumentFragment();
    for (const config of Object.values(registros)) {
        if (config.modulo !== modulo) continue;
        const acoes = [
            ['Consultar e ver detalhes', podeConsultar],
            [config.acaoNova || 'Cadastrar', podeCadastrar],
            ['Editar', podeEditar],
            [config.situacao?.rotulo || (config.inativar ? 'Inativar' : 'Desativar'), podeAlterarSituacao],
            ['Reativar', podeReativar],
        ];
        for (const [acao, permitir] of acoes) {
            if (perfis.some(perfil => permitir(config, perfil))) {
                linhas.append(linha(config.titulo, acao, perfil => permitir(config, perfil)));
            }
        }
    }
    for (const [titulo, acao, indices] of operacoesComplementares[modulo] || []) {
        linhas.append(linha(titulo, acao, (_, indice) => indices.includes(indice)));
    }
    tabela.replaceChildren(linhas);
}

for (const [chave, titulo] of Object.entries(modulos)) select.add(new Option(titulo, chave));
select.value = 'acesso';
select.addEventListener('change', renderizar);
renderizar();
