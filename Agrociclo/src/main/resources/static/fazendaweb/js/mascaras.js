const campos = new Map([
    ['cpf', 'cpf'], ['telefone', 'telefone'], ['celular', 'telefone'],
    ['telefoneContato', 'telefone'], ['fone', 'telefone'],
]);

function tipo(input) {
    if (!(input instanceof HTMLInputElement)) return null;
    return input.dataset.mascara || campos.get(input.name) || (input.type === 'tel' ? 'telefone' : null);
}

function cpf(digitos) {
    return digitos.slice(0, 11)
        .replace(/^(\d{3})(\d)/, '$1.$2')
        .replace(/^(\d{3}\.\d{3})(\d)/, '$1.$2')
        .replace(/^(\d{3}\.\d{3}\.\d{3})(\d)/, '$1-$2');
}

function telefone(digitos) {
    if (digitos.startsWith('0800')) {
        return digitos.slice(0, 11).replace(/^(0800)(\d)/, '$1 $2')
            .replace(/^(0800 \d{3})(\d)/, '$1 $2');
    }
    if (digitos.length <= 2) return digitos;
    const ddd = digitos.slice(0, 2);
    const numero = digitos.slice(2, 11);
    const prefixo = numero.length > 8 ? 5 : 4;
    return '(' + ddd + ') ' + numero.slice(0, prefixo)
        + (numero.length > prefixo ? '-' + numero.slice(prefixo) : '');
}

function aplicar(input, mascara, cursor = false) {
    const anterior = input.value;
    const digitos = anterior.replace(/\D/g, '');
    // O campo de contato do fornecedor também aceita e-mail e texto livre.
    if (mascara === 'contato' && (!/^[0-9\s().-]+$/.test(anterior)
            || ![10, 11].includes(digitos.length))) return;
    if (mascara === 'contato' && digitos.startsWith('0800') && digitos.length !== 11) return;
    if (mascara === 'telefone' && anterior.trimStart().startsWith('+')) return;
    const nova = mascara === 'cpf' ? cpf(digitos) : telefone(digitos);
    if (nova === anterior) return;
    const antesDoCursor = anterior.slice(0, input.selectionStart ?? anterior.length).replace(/\D/g, '').length;
    input.value = nova;
    if (cursor && input.selectionStart !== null) {
        let posicao = 0;
        let vistos = 0;
        while (posicao < nova.length && vistos < antesDoCursor) {
            if (/\d/.test(nova[posicao])) vistos++;
            posicao++;
        }
        input.setSelectionRange(posicao, posicao);
    }
}

document.addEventListener('focusin', ({ target }) => {
    const mascara = tipo(target);
    if (mascara === 'cpf' || mascara === 'telefone') target.inputMode = 'numeric';
});

document.addEventListener('input', event => {
    const mascara = tipo(event.target);
    if (mascara !== 'cpf' && mascara !== 'telefone') return;
    if (!event.isComposing) aplicar(event.target, mascara, true);
});

document.addEventListener('focusout', ({ target }) => {
    const mascara = tipo(target);
    if (mascara) aplicar(target, mascara);
});

document.addEventListener('submit', ({ target }) => {
    for (const input of target.querySelectorAll('input')) {
        const mascara = tipo(input);
        if (mascara && !input.disabled) aplicar(input, mascara);
    }
}, true);
