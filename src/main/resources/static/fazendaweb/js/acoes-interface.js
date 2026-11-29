const desenhos = {
    sair: 'M10 17l5-5-5-5 M15 12H3 M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4',
    inativar: 'M9 5v14 M15 5v14',
    conta: 'M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z',
    detalhes: 'M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7-10-7-10-7Z M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z',
    editar: 'M13.5 6.5l4 4 M4 20l4-.8L20 7.2a2.8 2.8 0 0 0-4-4L4 15.2 4 20Z',
    baixar: 'M12 3v12 M7 10l5 5 5-5 M5 19h14',
    encerrar: 'M4 5h16v14H4z M9 12l2 2 4-4',
    excluir: 'M4 7h16 M9 7V4h6v3 M6 7l1 13h10l1-13 M10 11v5 M14 11v5',
    reativar: 'M3 12a9 9 0 1 0 2.6-6.4L3 8 M3 3v5h5 M9 12l2 2 4-4',
    desativar: 'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M13 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z M16 11h6',
};

export function icone(nome) {
    const ns = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(ns, 'svg');
    svg.setAttribute('viewBox', '0 0 24 24');
    svg.setAttribute('fill', 'none');
    svg.setAttribute('stroke', 'currentColor');
    svg.setAttribute('stroke-width', '1.7');
    svg.setAttribute('stroke-linecap', 'round');
    svg.setAttribute('stroke-linejoin', 'round');
    svg.setAttribute('aria-hidden', 'true');
    svg.setAttribute('focusable', 'false');
    const path = document.createElementNS(ns, 'path');
    path.setAttribute('d', desenhos[nome]);
    svg.append(path);
    return svg;
}

export function prepararAtalhoConta(perfil) {
    const acoes = document.querySelector('.topActions, [data-atalhos-cabecalho]');
    if (!acoes) return;
    const antigo = [...acoes.querySelectorAll('.btnIcon')].find(item =>
        item.matches('.atalhoConta, [aria-label="Acesso e segurança"]')
        || item.querySelector('[data-lucide="user"], svg.lucide-user'));
    const atalho = document.createElement('a');
    const proprietario = perfil === 'PROPRIETARIO';
    atalho.href = '/fazendaweb/acessoSeguranca/' + (proprietario ? 'meuPerfil.html' : 'acessoSeguranca.html');
    atalho.className = 'btnIcon atalhoConta';
    atalho.title = proprietario ? 'Meu perfil' : 'Acesso e segurança';
    atalho.setAttribute('aria-label', atalho.title);
    atalho.append(icone('conta'));
    if (antigo) antigo.replaceWith(atalho);
    else acoes.append(atalho);

    if (!acoes.querySelector('.atalhoSair')) {
        const sair = document.createElement('a');
        sair.href = '/fazendaweb/acessoSeguranca/encerrar.html';
        sair.className = 'btnIcon atalhoSair';
        sair.title = 'Sair';
        sair.setAttribute('aria-label', 'Sair');
        const texto = document.createElement('span');
        texto.textContent = 'Sair';
        sair.append(icone('sair'), texto);
        acoes.append(sair);
    }
}

export function confirmarAcao(acao, registro) {
    if (document.querySelector('.confirmacaoRegistro[open]')) return Promise.resolve(false);
    const operacoes = {
        inativar: ['Inativar', 'Inativar registro', 'Você poderá reativar o cadastro mantendo os dados e o histórico.'],
        excluir: ['Excluir', 'Excluir registro', 'A exclusão é definitiva.'],
        desativar: ['Desativar', 'Desativar conta', 'A conta perde o acesso ao sistema. Seu histórico é preservado.'],
        reativar: ['Reativar', 'Reativar registro', 'O registro volta a ficar disponível para operações.'],
        baixar: ['Dar baixa', 'Dar baixa no animal', 'O animal sai do lote atual. Pesagens e vínculos anteriores ficam no histórico.'],
        encerrar: ['Encerrar', 'Encerrar lote', 'O lote sai das operações ativas. Seu histórico é preservado.'],
    };
    const [verbo, titulo, consequencia] = operacoes[acao];
    const modal = document.createElement('dialog');
    modal.className = 'agroDialog confirmacaoRegistro';
    modal.setAttribute('aria-labelledby', 'tituloConfirmacaoRegistro');
    modal.setAttribute('aria-describedby', 'textoConfirmacaoRegistro');
    modal.innerHTML = `
        <form method="dialog">
            <header class="cabecalhoModal">
                <h2 id="tituloConfirmacaoRegistro"></h2>
                <button class="fecharModal" value="cancelar" formnovalidate aria-label="Fechar" title="Fechar">×</button>
            </header>
            <p id="textoConfirmacaoRegistro"></p>
            <p class="consequenciaRegistro"></p>
            <div class="agroAcoes">
                <button class="btnCancelar" value="cancelar" formnovalidate autofocus>Cancelar</button>
                <button class="confirmarRegistro" value="confirmar"></button>
            </div>
        </form>`;
    const confirmar = modal.querySelector('.confirmarRegistro');
    confirmar.dataset.acao = acao;
    confirmar.textContent = verbo;
    modal.querySelector('h2').textContent = titulo;
    modal.querySelector('#textoConfirmacaoRegistro').textContent =
        'Tem certeza de que deseja ' + verbo.toLowerCase() + ' “' + registro + '”?';
    const textoConsequencia = modal.querySelector('.consequenciaRegistro');
    textoConsequencia.textContent = consequencia;
    let motivo;
    if (acao === 'baixar') {
        const campo = document.createElement('label');
        campo.className = 'agroEditar campoMotivoBaixa';
        campo.textContent = 'Motivo da baixa';
        motivo = document.createElement('select');
        motivo.required = true;
        motivo.append(new Option('Selecione…', ''), new Option('Venda', 'VENDA'),
            new Option('Óbito', 'OBITO'), new Option('Outro', 'OUTRO'));
        campo.append(motivo);
        textoConsequencia.after(campo);
    }
    return new Promise(resolve => {
        modal.addEventListener('close', () => {
            const confirmado = modal.returnValue === 'confirmar';
            modal.remove();
            resolve(confirmado && (motivo ? motivo.value : true));
        }, { once: true });
        document.body.append(modal);
        modal.showModal();
    });
}
