import { modulos, registros, podeConsultar, urlRegistro } from './cadastros-config.js';

const base = '/fazendaweb/';
const secoes = {
    gerais: ['folder', 'cadastroGerais/cadastroGerais.html'],
    agricultura: ['sprout', 'agricultura/agricultura.html'],
    pecuaria: ['beef', 'pecuria/pecuaria.html'],
    sanidade: ['heart-pulse', 'sanidadeAnimal/sanidadeAnimal.html'],
    estoque: ['boxes', 'estoqueCompra/estoqueCompras.html'],
    pessoas: ['users', 'pessoaTarefa/pessoaTarefa.html'],
    maquinas: ['truck', 'maquinarioFrota/maquinarioFrota.html'],
    financeiro: ['wallet', 'financeiro/financeiro.html'],
    alertas: ['bell', 'relatorioAlerta/relatorioAlerta.html'],
    acesso: ['shield', 'acessoSeguranca/acessoSeguranca.html'],
};

function icone(nome) {
    const elemento = document.createElement('i');
    elemento.dataset.lucide = nome;
    elemento.setAttribute('aria-hidden', 'true');
    return elemento;
}

function link(texto, href, classe, icon) {
    const elemento = document.createElement('a');
    elemento.href = href;
    elemento.className = classe;
    if (icon) elemento.append(icone(icon));
    elemento.append(texto);
    return elemento;
}

export function prepararNavegacao(sessao) {
    const nav = document.querySelector('.sidebarMenu');
    if (!nav || sessao.primeiraFazendaPendente) return;
    const pagina = location.pathname;
    const naConsulta = pagina === base + 'cadastros.html';
    const params = new URLSearchParams(location.search);
    const tipoAtual = params.get('tipo');
    const moduloAtual = (Object.hasOwn(registros, tipoAtual) && registros[tipoAtual].modulo)
        || params.get('modulo');
    const bloqueadas = new Set(sessao.paginasBloqueadas || []);
    const menu = document.createDocumentFragment();

    const inicio = link('Visão geral', base + 'principal.html', 'menuItem', 'layout-dashboard');
    const consultas = link('Consultar registros', base + 'cadastros.html', 'menuItem', 'list');
    if (pagina === base + 'principal.html') inicio.setAttribute('aria-current', 'page');
    if (naConsulta && !moduloAtual && !tipoAtual) consultas.setAttribute('aria-current', 'page');
    menu.append(inicio, consultas);
    const divisao = document.createElement('p');
    divisao.className = 'menuDivisao';
    divisao.textContent = 'Módulos';
    menu.append(divisao);

    for (const [modulo, [icon, caminho]] of Object.entries(secoes)) {
        const tipos = Object.entries(registros).filter(([, config]) =>
            config.modulo === modulo && podeConsultar(config, sessao.perfil));
        const urlModulo = base + caminho;
        const temPaginaModulo = !bloqueadas.has(urlModulo);
        if (!tipos.length && !temPaginaModulo) continue;
        const grupo = document.createElement('details');
        grupo.className = 'navGrupo';
        const pasta = caminho.split('/')[0];
        grupo.open = naConsulta
            ? moduloAtual === modulo || tipos.some(([chave]) => chave === tipoAtual)
            : pagina.startsWith(base + pasta + '/');
        const titulo = document.createElement('summary');
        titulo.append(icone(icon), modulos[modulo]);
        grupo.append(titulo);
        const links = document.createElement('div');
        links.className = 'navSubmenu';
        for (const [chave, config] of tipos) {
            const item = link(config.titulo, urlRegistro(modulo, chave), 'navRegistro');
            if (naConsulta && chave === tipoAtual) item.setAttribute('aria-current', 'page');
            if (!naConsulta && config.novo && pagina === base + config.novo.split('#')[0]) item.classList.add('navRelacionado');
            links.append(item);
        }
        if (modulo === 'acesso' && sessao.perfil === 'PROPRIETARIO') {
            const urlPerfil = base + 'acessoSeguranca/meuPerfil.html';
            const perfil = link('Meu perfil', urlPerfil, 'navRegistro');
            if (pagina === urlPerfil) perfil.setAttribute('aria-current', 'page');
            links.append(perfil);
        }
        if (temPaginaModulo) {
            const menuModulo = link('Visão do módulo', urlModulo, 'navRegistro navModuloLink');
            if (pagina === urlModulo) menuModulo.setAttribute('aria-current', 'page');
            links.append(menuModulo);
        }
        grupo.append(links);
        menu.append(grupo);
    }

    const sair = link('Sair', base + 'acessoSeguranca/encerrar.html', 'menuItem navSair', 'log-out');
    if (pagina === base + 'acessoSeguranca/encerrar.html') sair.setAttribute('aria-current', 'page');
    menu.append(sair);
    nav.replaceChildren(menu);
    nav.id = 'navegacaoAgroCiclo';
    nav.setAttribute('aria-label', 'Navegação principal');
    const alternar = document.createElement('button');
    alternar.type = 'button';
    alternar.className = 'navAlternar';
    alternar.setAttribute('aria-controls', nav.id);
    alternar.setAttribute('aria-expanded', 'false');
    alternar.append(icone('menu'), 'Menu');
    nav.before(alternar);
    alternar.addEventListener('click', () => {
        const aberto = alternar.getAttribute('aria-expanded') === 'true';
        alternar.setAttribute('aria-expanded', String(!aberto));
        nav.classList.toggle('navAberta', !aberto);
    });
    nav.addEventListener('keydown', event => {
        if (event.key === 'Escape' && nav.classList.contains('navAberta')) {
            alternar.click();
            alternar.focus();
        }
    });
    document.body.classList.add('navegacaoAtualizada');
    window.lucide?.createIcons();
    requestAnimationFrame(() => {
        if (!nav.clientHeight) return;
        const atual = nav.querySelector('[aria-current="page"], .navRelacionado');
        if (!atual) return;
        const limite = nav.getBoundingClientRect();
        const posicao = atual.getBoundingClientRect();
        if (posicao.bottom > limite.bottom) nav.scrollTop += posicao.bottom - limite.bottom + 10;
    });
}
