(() => {
    const { api, feedback } = window.AgroCicloAPI;
    const form = document.getElementById('meuPerfil');
    const { login, emailAlertas, senhaAtual, novaSenha } = form.elements;
    const salvar = form.querySelector('[type=submit]');
    const campos = [login, emailAlertas, senhaAtual, novaSenha, salvar];
    let perfil;
    let salvando = false;

    function atualizarValidacao() {
        const alterouLogin = login.value.trim().toLowerCase() !== perfil.login.toLowerCase();
        login.type = alterouLogin ? 'email' : 'text';
        senhaAtual.required = alterouLogin || !!novaSenha.value.trim();
        return alterouLogin;
    }

    async function carregar() {
        try {
            perfil = await api('/api/meu-perfil');
            login.value = perfil.login;
            emailAlertas.value = perfil.emailAlertas ?? '';
            for (const campo of campos) {
                campo.disabled = false;
            }
            atualizarValidacao();
        } catch (error) {
            feedback(form, error.message, true);
        }
    }

    login.addEventListener('input', atualizarValidacao);
    novaSenha.addEventListener('input', atualizarValidacao);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (salvando || !perfil) return;
        const alterouLogin = atualizarValidacao();
        if (!form.reportValidity()) return;
        const alteracao = {
            novoLogin: alterouLogin ? login.value.trim() : null,
            emailAlertas: emailAlertas.value.trim() || null,
            senhaAtual: senhaAtual.required ? senhaAtual.value : null,
            novaSenha: novaSenha.value.trim() ? novaSenha.value : null,
        };
        salvando = true;
        for (const campo of campos) campo.disabled = true;
        try {
            const csrf = await api('/api/csrf');
            const resultado = await api('/api/meu-perfil', {
                method: 'PUT',
                headers: { [csrf.headerName]: csrf.token },
                body: JSON.stringify(alteracao),
            });
            if (resultado.exigeNovoLogin) {
                location.assign('/fazendaweb/login.html?perfilAtualizado');
                return;
            }
            feedback(form, 'Perfil atualizado.');
        } catch (error) {
            feedback(form, error.message, true);
        } finally {
            senhaAtual.value = novaSenha.value = '';
            atualizarValidacao();
            salvando = false;
            for (const campo of campos) campo.disabled = false;
        }
    });

    carregar();
})();
