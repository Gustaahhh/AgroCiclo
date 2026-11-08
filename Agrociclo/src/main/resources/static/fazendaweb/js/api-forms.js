document.addEventListener('DOMContentLoaded', async () => {
  const { api, feedback, listarTodas } = window.AgroCicloAPI;
  try { await api('/api/csrf'); } catch (error) { /* A página de login tratará sessões ausentes. */ }
  const custo=document.querySelector('[name="custoHoraIndividual"]');
  if(custo){try{const sessao=await api('/api/sessao');if(sessao.perfil!=='PROPRIETARIO'){custo.disabled=true;custo.closest('label').hidden=true;}}catch{custo.disabled=true;}}
  for (const select of document.querySelectorAll('select[data-options-from]')) {
    try {
      const objetos = await listarTodas(select.dataset.optionsFrom);
      const rows = select.hasAttribute('data-somente-ativos')
        ? objetos.filter(row => row.ativo !== false && row.ativa !== false) : objetos;
      const textoInicial = !rows.length && select.hasAttribute('data-somente-ativos')
        ? 'Nenhum registro ativo cadastrado' : 'Selecione...';
      select.replaceChildren(new Option(textoInicial, ''));
      for (const row of rows) select.add(new Option(row[select.dataset.optionLabel] + (row.atribuicoes ? ' — ' + row.atribuicoes : ''), row[select.dataset.optionId]));
    } catch (error) { select.replaceChildren(new Option('Não foi possível carregar opções', '')); feedback(select.form, error.message, true); }
  }
  for (const form of document.querySelectorAll('form[data-agrociclo-form]')) {
    const hoje = new Date();
    const limite = [hoje.getFullYear(), String(hoje.getMonth() + 1).padStart(2, '0'),
      String(hoje.getDate()).padStart(2, '0')].join('-');
    const dataInicial = form.querySelector('input[data-data-inicial]')
      || form.querySelector('input[type="date"]:not([data-ate])');
    if (dataInicial && !dataInicial.value && dataInicial.name !== 'dataAdmissao') {
      dataInicial.value = limite;
    }
    for (const data of form.querySelectorAll('[data-nao-futura]')) data.max = limite;
    for (const data of form.querySelectorAll('[data-ate]')) {
      const final = form.elements[data.dataset.ate];
      const atualizarLimite = () => {
        data.max = final.value && final.value < limite ? final.value : limite;
      };
      final.addEventListener('input', atualizarLimite);
      form.addEventListener('reset', () => requestAnimationFrame(atualizarLimite));
      atualizarLimite();
    }
    const nascimento = form.elements.dtaNascimento;
    const idade = form.elements.idadeMeses;
    if (nascimento && idade) {
      const entrada = form.elements.dtaEntrada;
      const atualizarIdade = () => {
        idade.readOnly = !!nascimento.value;
        if (!nascimento.value || !entrada.value || nascimento.value > entrada.value) {
          if (idade.readOnly) idade.value = '';
          return;
        }
        const [anoNasc, mesNasc, diaNasc] = nascimento.value.split('-').map(Number);
        const [anoEntrada, mesEntrada, diaEntrada] = entrada.value.split('-').map(Number);
        idade.value = (anoEntrada - anoNasc) * 12 + mesEntrada - mesNasc - (diaEntrada < diaNasc ? 1 : 0);
      };
      nascimento.addEventListener('input', () => {
        if (!nascimento.value && idade.readOnly) idade.value = '';
        atualizarIdade();
      });
      entrada.addEventListener('input', atualizarIdade);
      form.addEventListener('reset', () => requestAnimationFrame(atualizarIdade));
      atualizarIdade();
    }
    form.addEventListener('submit', async (event) => {
      event.preventDefault();
      const button = form.querySelector('[type="submit"]'); button.disabled = true;
      const data = Object.fromEntries(new FormData(form));
      for (const key of ['areaHectares','custoHoraReferencia','custoHoraIndividual','peso']) if (data[key] !== undefined && data[key] !== '') data[key] = Number(data[key]);
      for (const key of ['codCargo','codPastagemAtual','codLoteAtual','idadeMeses']) if (data[key] !== undefined && data[key] !== '') data[key] = Number(data[key]);
      for (const key of Object.keys(data)) if (data[key] === '') data[key] = null;
      try {
        if (form.dataset.agrocicloForm === '/api/usuarios') {
          const sessao = await api('/api/sessao');
          data.codFazendas = [sessao.codFazenda];
        }
        await api(form.dataset.agrocicloForm, { method: 'POST', body: JSON.stringify(data), idempotencyKey: form.dataset.requestKey || (form.dataset.requestKey = crypto.randomUUID()) }); feedback(form, 'Cadastro realizado com sucesso.'); form.reset(); delete form.dataset.requestKey; }
      catch (error) { feedback(form, error.message, true); }
      finally { button.disabled = false; }
    });
  }
});

document.querySelectorAll("form").forEach(form => form.addEventListener("input", () => { delete form.dataset.requestKey; }));
