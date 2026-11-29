import { dicaUnidade, formatarMedida, mostrarDicaUnidade } from './unidades.js';
import { confirmarAcao, icone } from './acoes-interface.js';
import { camposEdicao, modulos, registros, rotulo, podeConsultar, podeCadastrar, podeEditar, podeAlterarSituacao, podeReativar, urlRegistro } from './cadastros-config.js';

const { api, listarTodas, toast } = window.AgroCicloAPI;
const porId = id => document.getElementById(id);
const estado = porId('estadoRegistro');
const dialogo = porId('detalhesRegistro');
const conteudo = porId('conteudoDetalhes');
const anterior = porId('paginaAnterior');
const seguinte = porId('paginaSeguinte');
const tamanho = 25;
let sessao;
let tipoAtual;
let pagina = 0;
let sequencia = 0;
let detalhe = 0;

function elemento(tag, texto) {
    const node = document.createElement(tag);
    if (texto != null) node.textContent = texto;
    return node;
}

function botao(texto, acao) {
    const node = elemento('button', texto);
    node.type = 'button';
    node.className = 'btnCancelar';
    node.addEventListener('click', acao);
    return node;
}

function botaoAcao(acao, rotulo, executar) {
    const node = botao('', executar);
    node.className = 'botaoAcaoRegistro';
    node.dataset.acao = acao;
    node.setAttribute('aria-label', rotulo);
    node.title = rotulo;
    node.append(icone(acao));
    return node;
}

function exibir(campo, valor, registro) {
    if (valor == null || valor === '') return '—';
    if (Array.isArray(valor)) return valor.join(', ') || '—';
    if (typeof valor === 'boolean') return valor ? 'Sim' : 'Não';
    if (campo.startsWith('cod')) return '#' + valor;
    if (campo === 'motivoBaixa') return ({ VENDA: 'Venda', OBITO: 'Óbito', OUTRO: 'Outro' })[valor] || valor;
    if (campo.startsWith('dta')) {
        const [data, hora] = valor.split('T');
        const dia = data.split('-').reverse().join('/');
        return hora ? dia + ' ' + hora.slice(0, 5) : dia;
    }
    return formatarMedida(campo, valor, registro);
}

function tabela(config, registros, acoes) {
    const campos = config.colunas.split(' ');
    const quadro = elemento('div');
    quadro.className = 'agroTabela';
    quadro.tabIndex = 0;
    quadro.setAttribute('role', 'region');
    quadro.setAttribute('aria-label', config.titulo);
    const table = elemento('table');
    const header = table.createTHead().insertRow();
    for (const titulo of ['ID', ...campos.map(rotulo)]) {
        const th = elemento('th', titulo);
        th.scope = 'col';
        header.append(th);
    }
    if (acoes) {
        table.classList.add('tabelaComAcoes');
        const th = elemento('th', 'Ações');
        th.scope = 'col';
        th.className = 'colunaAcoes';
        header.append(th);
    }
    const body = table.createTBody();
    for (const registro of registros) {
        const row = body.insertRow();
        row.insertCell().textContent = '#' + registro[config.id];
        for (const campo of campos) {
            const celula = row.insertCell();
            const valor = registro[campo];
            if (['ativo', 'ativa', 'concluido'].includes(campo) && typeof valor === 'boolean') {
                let rotulo = valor ? 'Ativo' : 'Inativo';
                if (campo === 'concluido') rotulo = valor ? 'Concluído' : 'Pendente';
                else if (registro.dtaBaixa) rotulo = 'Baixado';
                else if (registro.dtaEncerramento) rotulo = 'Encerrado';
                const indicador = elemento('span', rotulo);
                indicador.className = 'indicadorRegistro';
                indicador.dataset.ativo = String(valor);
                celula.append(indicador);
            } else {
                celula.textContent = exibir(campo, valor, registro);
            }
        }
        if (acoes) {
            const celulaAcoes = row.insertCell();
            celulaAcoes.className = 'colunaAcoes';
            celulaAcoes.append(acoes(registro));
        }
    }
    quadro.append(table);
    return quadro;
}

function abrirDialogo(titulo) {
    porId('tituloDetalhes').textContent = titulo;
    conteudo.replaceChildren(elemento('p', 'Carregando…'));
    if (!dialogo.open) dialogo.showModal();
    return ++detalhe;
}

async function relacionar(config, registro, caixa, atual) {
    await Promise.all((config.relacoes || []).map(async ([titulo, chave, campo]) => {
        const alvo = registros[chave];
        if (!podeConsultar(alvo, sessao.perfil)) return;
        const secao = elemento('section');
        const status = elemento('p', 'Carregando…');
        secao.append(elemento('h3', titulo), status);
        caixa.append(secao);
        try {
            const todos = await listarTodas('/api/' + chave);
            const filtrados = todos.filter(item => campo === 'codFazendas'
                ? registro[campo].includes(item[alvo.id])
                : item[campo] === registro[config.id]);
            if (!dialogo.open || atual !== detalhe) return;
            if (filtrados.length) status.replaceWith(tabela(alvo, filtrados));
            else status.textContent = 'Nenhum vínculo encontrado.';
        } catch (error) {
            if (dialogo.open && atual === detalhe) {
                status.textContent = 'Relacionamentos indisponíveis.';
                toast(error.message, true);
            }
        }
    }));
}

async function mostrarDetalhes(chave, config, id) {
    const atual = abrirDialogo(config.titulo + ' · #' + id);
    try {
        const registro = await api('/api/' + chave + '/' + id);
        if (atual !== detalhe || !dialogo.open) return;
        const dl = elemento('dl');
        const campos = (config.colunas + ' ' + (config.detalhes || '')).trim().split(' ');
        for (const campo of campos) {
            dl.append(elemento('dt', rotulo(campo)), elemento('dd', exibir(campo, registro[campo], registro)));
        }
        const relacoes = elemento('div');
        relacoes.className = 'relacoesRegistro';
        conteudo.replaceChildren(dl, relacoes);
        await relacionar(config, registro, relacoes, atual);
    } catch (error) {
        if (atual !== detalhe || !dialogo.open) return;
        conteudo.replaceChildren(elemento('p', 'Detalhes indisponíveis.'));
        toast(error.message, true);
    }
}

async function controle(campo, registro) {
    const regra = camposEdicao[campo] || {};
    const label = elemento('label', rotulo(campo));
    const input = elemento(regra.tipo === 'select' || regra.tipo === 'textarea' ? regra.tipo : 'input');
    input.name = campo;
    input.required = !!regra.requerido;
    if (regra.mascara) input.dataset.mascara = regra.mascara;
    if (input.tagName === 'INPUT') input.type = regra.tipo || 'text';
    if (input.type === 'number') {
        input.step = regra.passo || 'any';
        input.min = regra.min;
    }
    if (regra.tipo === 'select') {
        input.add(new Option('Selecione…', ''));
        if (regra.opcoes) {
            const opcoes = await listarTodas(regra.opcoes);
            for (const opcao of opcoes) {
                const atual = String(opcao[regra.id]) === String(registro[campo]);
                if (atual || (opcao.ativo !== false && opcao.ativa !== false)) {
                    input.add(new Option(opcao[regra.rotulo], opcao[regra.id]));
                }
            }
        } else {
            for (const valor of regra.valores) input.add(new Option(valor, valor));
        }
    }
    if (input.type === 'checkbox') input.checked = !!registro[campo];
    else input.value = registro[campo] ?? '';
    label.append(input);
    if (input.type === 'number') mostrarDicaUnidade(input, dicaUnidade(campo, registro));
    return label;
}

async function mutacao(path, method, body, idempotencyKey) {
    const csrf = await api('/api/csrf');
    return api(path, {
        method, body, idempotencyKey, headers: { [csrf.headerName]: csrf.token },
    });
}

async function editar(chave, config, id) {
    const atual = abrirDialogo('Editar registro #' + id);
    try {
        const registro = await api('/api/' + chave + '/' + id);
        const campos = config.edicao.split(' ')
            .filter(campo => !camposEdicao[campo]?.proprietario || sessao.perfil === 'PROPRIETARIO');
        const form = elemento('form');
        form.className = 'agroEditar';
        const etiquetas = await Promise.all(campos.map(campo => controle(campo, registro)));
        if (atual !== detalhe || !dialogo.open) return;
        const submit = elemento('button', 'Salvar alterações');
        submit.type = 'submit';
        submit.className = 'botaoC';
        form.append(...etiquetas, submit);
        conteudo.replaceChildren(form);
        let envio;
        form.addEventListener('submit', async event => {
            event.preventDefault();
            if (submit.disabled) return;
            const dados = {};
            for (const campo of campos) {
                const input = form.elements[campo];
                dados[campo] = input.type === 'checkbox' ? input.checked : input.value.trim() || null;
                if (dados[campo] !== null && (input.type === 'number' || camposEdicao[campo]?.opcoes)) {
                    dados[campo] = Number(dados[campo]);
                }
            }
            for (const campo of (config.preservar || '').split(' ').filter(Boolean)) {
                dados[campo] = registro[campo];
            }
            const body = JSON.stringify(dados);
            if (envio?.body !== body) envio = { body, chave: crypto.randomUUID() };
            submit.disabled = true;
            try {
                await mutacao(config.editarPor?.(id) || '/api/' + chave + '/atualizar/' + id,
                    'PUT', body, envio.chave);
                if (detalhe === atual) dialogo.close();
                toast('Registro atualizado.');
                if (tipoAtual === chave) await carregar();
            } catch (error) {
                toast(error.message, true);
            } finally {
                submit.disabled = false;
            }
        });
    } catch (error) {
        if (atual !== detalhe || !dialogo.open) return;
        conteudo.replaceChildren(elemento('p', 'Edição indisponível.'));
        toast(error.message, true);
    }
}

function acoesRegistro(chave, config, registro) {
    const id = registro[config.id];
    const acoes = elemento('div');
    acoes.className = 'agroAcoes acoesRegistro';
    acoes.append(botaoAcao('detalhes', 'Detalhes', () => mostrarDetalhes(chave, config, id)));
    const { perfil } = sessao;
    if (podeEditar(config, perfil)) {
        acoes.append(botaoAcao('editar', 'Editar', () => editar(chave, config, id)));
    }
    const ativo = registro.ativo ?? registro.ativa;
    const mudaSituacao = ativo === true && podeAlterarSituacao(config, perfil);
    const desativar = mudaSituacao && config.desativar;
    const situacao = mudaSituacao && config.situacao;
    const inativar = mudaSituacao && config.inativar;
    const reativar = ativo === false && podeReativar(config, perfil);
    const mudanca = reativar
        ? { acao: 'reativar', rotulo: 'Reativar', rota: 'reativacao', mensagem: 'Registro reativado.' }
        : situacao || (desativar && {
            acao: 'desativar', rotulo: 'Desativar', rota: 'desativacao', mensagem: 'Usuário desativado.',
        }) || (inativar && {
            acao: 'inativar', rotulo: 'Inativar', rota: 'desativacao', mensagem: 'Registro inativado.',
        });
    if (mudanca) {
        const { acao: operacao, rotulo: texto, rota, mensagem } = mudanca;
        const path = '/api/' + chave + '/' + id + '/' + rota;
        let envio;
        const nome = registro.identificacao || registro.nome || registro.login || registro.titulo || '#' + id;
        const acao = botaoAcao(operacao, texto, async event => {
            const button = event.currentTarget;
            if (button.disabled) return;
            try {
                const resposta = await confirmarAcao(operacao, nome);
                if (!resposta) return;
                button.disabled = true;
                const body = operacao === 'baixar' ? JSON.stringify({ motivo: resposta }) : undefined;
                if (!envio || envio.body !== body) envio = { body, chave: crypto.randomUUID() };
                await mutacao(path, 'PATCH', body, envio.chave);
                if (chave === 'fazendas') {
                    sessionStorage.setItem('agrociclo.mensagem', mensagem);
                    if (operacao === 'inativar' && String(id) === String(sessao.codFazenda)) {
                        window.AgroCicloAPI.selecionarFazenda(null);
                    }
                    location.reload();
                    return;
                }
                toast(mensagem);
                if (tipoAtual === chave) await carregar();
            } catch (error) {
                toast(error.message, true);
            } finally {
                button.disabled = false;
            }
        });
        acoes.append(acao);
    }
    return acoes;
}

async function carregar() {
    const chave = tipoAtual;
    const config = registros[chave];
    const pedido = ++sequencia;
    const container = porId('tabelaRegistros');
    const paginacao = porId('paginasRegistros');
    const novo = porId('novoRegistro');
    if (!config) return;
    novo.hidden = !podeCadastrar(config, sessao.perfil);
    if (!novo.hidden) {
        novo.href = '/fazendaweb/' + config.novo;
        novo.querySelector('[data-texto-acao]').textContent = config.acaoNova || 'Cadastrar';
    }

    estado.textContent = 'Carregando…';
    porId('listaRegistro').hidden = true;
    container.replaceChildren();
    paginacao.hidden = true;
    try {
        const consulta = '?pagina=' + pagina + '&tamanho=' + tamanho;
        const linhas = await api('/api/' + chave + consulta);
        if (pedido !== sequencia) return;
        if (!linhas.length && pagina > 0) {
            pagina--;
            return carregar();
        }
        estado.textContent = '';
        const grade = tabela(config, linhas, registro => acoesRegistro(chave, config, registro));
        if (!linhas.length) {
            const aviso = grade.querySelector('tbody').insertRow().insertCell();
            aviso.colSpan = grade.querySelectorAll('th').length;
            aviso.className = 'registroVazio';
            aviso.textContent = 'Nenhum registro encontrado.';
        }
        container.append(grade);
        porId('listaRegistro').hidden = false;
        const temProxima = linhas.length === tamanho;
        paginacao.hidden = pagina === 0 && !temProxima;
        anterior.disabled = pagina === 0;
        seguinte.disabled = !temProxima;
        porId('numeroPagina').textContent = 'Página ' + (pagina + 1);
    } catch (error) {
        if (pedido !== sequencia) return;
        estado.textContent = 'Não foi possível carregar os registros.';
        const tentar = botao('Tentar novamente', carregar);
        estado.append(' ', tentar);
        toast(error.message, true);
    }
}

function mostrarDiretorio(modulo) {
    const porModulo = Object.entries(modulos).filter(([chave]) => !modulo || modulo === chave);
    const diretorio = porId('diretorioRegistros');
    for (const [chave, titulo] of porModulo) {
        const tipos = Object.entries(registros).filter(([, config]) =>
            config.modulo === chave && podeConsultar(config, sessao.perfil));
        if (!tipos.length) continue;
        const grupo = elemento('section');
        if (!modulo) grupo.append(elemento('h2', titulo));
        for (const [tipo, config] of tipos) {
            const link = elemento('a', config.titulo);
            link.href = urlRegistro(chave, tipo);
            const seta = elemento('span', '→');
            seta.setAttribute('aria-hidden', 'true');
            link.append(seta);
            grupo.append(link);
        }
        diretorio.append(grupo);
    }
    diretorio.hidden = diretorio.childElementCount === 0;
    estado.textContent = diretorio.hidden ? 'Nenhuma listagem disponível para este perfil.' : '';
}

async function iniciar() {
    try {
        sessao = await api('/api/sessao');
        const params = new URLSearchParams(location.search);
        const chave = params.get('tipo');
        const config = Object.hasOwn(registros, chave) ? registros[chave] : null;
        const modulo = params.get('modulo');
        if (chave && !podeConsultar(config, sessao.perfil)) {
            estado.textContent = 'Esta listagem não está disponível para o seu perfil.';
            return;
        }
        if (!config) {
            if (Object.hasOwn(modulos, modulo)) {
                porId('tituloRegistro').textContent = modulos[modulo];
                mostrarDiretorio(modulo);
            } else {
                mostrarDiretorio();
            }
            return;
        }
        tipoAtual = chave;
        porId('tituloRegistro').textContent = config.titulo;
        const trilha = porId('trilhaRegistro');
        const linkModulo = elemento('a', modulos[config.modulo]);
        linkModulo.href = urlRegistro(config.modulo);
        trilha.append(linkModulo);
        trilha.hidden = false;
        document.title = config.titulo + ' · AgroCiclo';

        anterior.addEventListener('click', () => { pagina--; carregar(); });
        seguinte.addEventListener('click', () => { pagina++; carregar(); });
        const mensagem = sessionStorage.getItem('agrociclo.mensagem');
        if (mensagem) {
            sessionStorage.removeItem('agrociclo.mensagem');
            toast(mensagem);
        }
        carregar();
    } catch (error) {
        estado.textContent = 'Não foi possível abrir a consulta.';
        toast(error.message, true);
    }
}

iniciar();
