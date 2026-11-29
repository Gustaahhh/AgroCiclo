document.addEventListener('DOMContentLoaded', () => {
    const { api, feedback, listarTodas, confirmarAcao } = window.AgroCicloAPI;
    const form = document.querySelector('#excluirCadastro');
    const { tipo, registro } = form.elements;
    const button = form.querySelector('[type=submit]');
    const ids = {
        cargos: 'cargoId', funcionarios: 'funcionarioId', pastagens: 'pastagemId',
        talhoes: 'talhaoId', fornecedores: 'fornecedorId', 'estoque/itens': 'itemEstoqueId',
        maquinas: 'maquinaId',
    };
    let pending;

    async function carregar() {
        button.disabled = true;
        registro.replaceChildren(new Option('Selecione...', ''));
        const categoria = tipo.value;
        if (!ids[categoria]) return;
        try {
            const rows = await listarTodas('/api/' + categoria);
            if (tipo.value !== categoria) return;
            for (const row of rows) {
                const id = row[ids[categoria]];
                registro.add(new Option((row.nome || row.identificacao || '#' + id), id));
            }
            if (!rows.length) registro.replaceChildren(new Option('Nenhum registro', ''));
            button.disabled = !rows.length;
        } catch (error) {
            feedback(form, error.message, true);
        }
    }

    tipo.addEventListener('change', carregar);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (button.disabled || !ids[tipo.value] || !registro.value) return;
        const path = '/api/' + tipo.value + '/deletar/' + registro.value;
        try {
            if (!await confirmarAcao('excluir', registro.selectedOptions[0].textContent)) return;
            button.disabled = true;
            if (pending?.path !== path) pending = { path, key: crypto.randomUUID() };
            const csrf = await api('/api/csrf');
            await api(path, {
                method: 'DELETE', idempotencyKey: pending.key, headers: { [csrf.headerName]: csrf.token },
            });
            pending = null;
            feedback(form, 'Cadastro excluído.');
            await carregar();
        } catch (error) {
            feedback(form, error.message, true);
            button.disabled = false;
        }
    });
    button.disabled = true;
});
