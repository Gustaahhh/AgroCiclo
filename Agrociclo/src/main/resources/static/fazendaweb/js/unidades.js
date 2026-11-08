const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 8 });
const real = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
    maximumFractionDigits: 4,
});
const fixas = {
    peso: 'kg', pesoInicial: 'kg', pesoMedio: 'kg',
    areaHectares: 'ha', areaPlantadaHa: 'ha', areaHa: 'ha',
    litros: 'L', idadeMeses: 'meses', duracaoHoras: 'h',
    margemHoras: 'h', margemKm: 'km',
    carenciaDias: 'dias', intervaloDias: 'dias', diasVacina: 'dias',
    diasValidade: 'dias', diasManutencao: 'dias',
};
const monetarios = new Set([
    'valor', 'valorLiquidado', 'valorUnitario', 'valorUnitarioOrigem', 'valorTotalOrigem',
    'total', 'custo', 'custoMaoObra', 'insumos', 'maoObra', 'despesas',
    'saldoInicialRegistrado', 'saldoFinalRegistrado', 'saldoPeriodo',
    'recebimentos', 'pagamentos', 'receitasPendentes', 'despesasPendentes',
    'liquidadoAteFim', 'saldoAteFim', 'indicador', 'custoPorUnidade',
]);
const porHora = new Set(['custoHoraReferencia', 'custoHoraIndividual', 'custoHoraEfetivo', 'taxaPreservada']);
const quantidades = new Set(['quantidade', 'quantidadeAtual', 'quantidadeInicial', 'estoqueMinimo', 'saldo']);
const medidores = new Set(['leitura', 'intervaloUso', 'limiteMedidor']);

export function unidadePadronizada(valor) {
    if (!valor) return '';
    const unidade = String(valor).trim();
    switch (unidade.toLowerCase()) {
        case 'hora': case 'horas': case 'h': return 'h';
        case 'km': return 'km';
        case 'kg': case 'quilo': case 'quilos': return 'kg';
        case 'l': case 'litro': case 'litros': return 'L';
        case 'ml': return 'mL';
        case 'g': case 'grama': case 'gramas': return 'g';
        case 't': case 'tonelada': case 'toneladas': return 't';
        case 'ha': return 'ha';
        default: return unidade;
    }
}

export function unidadeCampo(campo, registro = {}) {
    if (Object.hasOwn(fixas, campo)) return fixas[campo];
    if (medidores.has(campo)) return unidadePadronizada(registro.unidadeMedidor);
    const unidade = unidadePadronizada(registro.unidade ?? registro.unidadeMedida);
    if (quantidades.has(campo)) return unidade;
    if (campo === 'porHectare' && unidade) return unidade + '/ha';
    if (campo === 'denominador') {
        if (registro.destino === 'SAFRA') return 'ha';
        if (registro.destino === 'LOTE') return 'animais';
    }
    return '';
}

export function dicaUnidade(campo, registro) {
    if (porHora.has(campo)) return 'R$/h';
    if (monetarios.has(campo)) return 'R$';
    return unidadeCampo(campo, registro);
}

export function formatarMedida(campo, valor, registro) {
    if (['unidade', 'unidadeMedida', 'unidadeMedidor'].includes(campo)) {
        return unidadePadronizada(valor);
    }
    const contexto = registro || {};
    const unidade = unidadeCampo(campo, contexto);
    const monetario = monetarios.has(campo) || porHora.has(campo);
    const textoNumerico = typeof valor === 'string' && /^-?\d+(\.\d+)?$/.test(valor);
    if (typeof valor !== 'number' && !(textoNumerico && (unidade || monetario))) return valor;
    if (porHora.has(campo)) return real.format(valor) + '/h';
    if (campo === 'indicador' || campo === 'custoPorUnidade') {
        if (contexto.destino === 'SAFRA') return real.format(valor) + '/ha';
        if (contexto.destino === 'LOTE') return real.format(valor) + '/animal';
    }
    if (monetario) return real.format(valor);
    return numero.format(valor) + (unidade ? ' ' + unidade : '');
}

export function mostrarDicaUnidade(campo, unidade) {
    const label = campo.labels?.[0];
    if (!label) return;
    const dica = label.querySelector('.dicaUnidade');
    const textoLabel = [...label.childNodes].filter(node => node.nodeType === Node.TEXT_NODE)
        .map(node => node.textContent).join(' ');
    if (!unidade || textoLabel.includes('(' + unidade + ')')) {
        dica?.remove();
        return;
    }
    if (dica) {
        dica.textContent = unidade;
        return;
    }
    const indicador = document.createElement('small');
    indicador.className = 'dicaUnidade';
    indicador.textContent = unidade;
    campo.before(indicador);
}

export function atualizarUnidadesFormulario(form) {
    const maquina = form.elements.codMaquina;
    for (const campo of form.querySelectorAll('input[type="number"]')) {
        const grupo = campo.closest('[data-item]') || form;
        const selecaoUnidade = grupo.querySelector('[name="unidade"], [name="unidadeMedida"]');
        const origemSelecionada = grupo.querySelector('[name="codPartida"], [name="codItem"]')
            ?.selectedOptions?.[0];
        const contexto = {
            unidade: selecaoUnidade?.value || origemSelecionada?.dataset.unidade,
            unidadeMedidor: form.elements.unidadeMedidor?.value
                || maquina?.selectedOptions?.[0]?.dataset.unidadeMedidor,
        };
        mostrarDicaUnidade(campo, dicaUnidade(campo.name, contexto));
    }
}

export function prepararCamposNumericos() {
    const forms = [...document.forms].filter(form => form.querySelector('input[type="number"]'));
    for (const form of forms) {
        atualizarUnidadesFormulario(form);
        form.addEventListener('input', () => atualizarUnidadesFormulario(form));
        form.addEventListener('reset', () => requestAnimationFrame(() => atualizarUnidadesFormulario(form)));
    }
}
