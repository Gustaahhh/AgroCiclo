/* Integração HTTP do AgroCiclo. Requisições mutáveis usam o token CSRF do Spring Security. */
(function () {
  const chaveFazenda = 'agrociclo.fazenda';

  function fazendaSelecionada() {
    try { return sessionStorage.getItem(chaveFazenda); }
    catch { return null; }
  }

  function selecionarFazenda(id) {
    try {
      if (id === null) sessionStorage.removeItem(chaveFazenda);
      else sessionStorage.setItem(chaveFazenda, String(id));
    } catch { /* A API usa a propriedade padrão quando o armazenamento está indisponível. */ }
  }

  function cookie(name) {
    const row = document.cookie.split('; ').find((item) => item.startsWith(name + '='));
    return row ? decodeURIComponent(row.split('=').slice(1).join('=')) : '';
  }
  async function api(url, options = {}) {
    const headers = new Headers(options.headers || {});
    headers.set('Accept', 'application/json');
    const fazenda = fazendaSelecionada();
    if (fazenda && !headers.has('X-Fazenda-Id')) headers.set('X-Fazenda-Id', fazenda);
    if (options.body) headers.set('Content-Type', 'application/json');
    const mutation = ['POST','PUT','PATCH','DELETE'].includes((options.method || 'GET').toUpperCase());
    if (mutation && url !== '/api/setup/inicial' && !headers.has('Idempotency-Key')) {
      headers.set('Idempotency-Key', options.idempotencyKey || crypto.randomUUID());
    }
    const csrf = cookie('XSRF-TOKEN');
    if (csrf && !headers.has('X-XSRF-TOKEN')) headers.set('X-XSRF-TOKEN', csrf);
    let response;
    try {
      response = await fetch(url, { credentials: 'same-origin', ...options, headers });
    } catch (cause) {
      throw new Error('Não foi possível conectar ao AgroCiclo. Verifique sua conexão.', { cause });
    }
    if (response.status === 401) {
      location.assign('/fazendaweb/login.html?sessao');
      throw new Error('Sua sessão expirou. Entre novamente.');
    }
    const json = (response.headers.get('content-type') || '').includes('json');
    const data = json ? await response.json().catch(() => null) : null;
    if (!response.ok) {
      const fallback = response.status === 403
        ? 'Você não tem permissão para executar esta operação.'
        : 'Não foi possível concluir a operação.';
      const error = new Error(data?.mensagem || data?.erros?.join(' ') || data?.detail || data?.message || fallback);
      error.status = response.status;
      throw error;
    }
    if (response.status !== 204 && !json) throw new Error('A resposta do servidor está em um formato inesperado.');
    return data;
  }

  const toasts = new Map();
  function toast(message, error = false) {
    if (!message || message === 'Aguarde…') return;
    const key = JSON.stringify([message, error]);
    const dialogo = [...document.querySelectorAll('dialog[open]')].at(-1);
    const host = dialogo || document.body;
    let tray = document.querySelector('.agroToastTray');
    if (!tray) {
      tray = document.createElement('div');
      tray.className = 'agroToastTray';
      host.append(tray);
    }
    if (tray.parentElement !== host) host.append(tray);
    if (dialogo) {
      dialogo.addEventListener('close', () => {
        if (!dialogo.open && tray.parentElement === dialogo) document.body.append(tray);
      }, { once: true });
    }
    if (toasts.has(key)) return;
    const notice = document.createElement('div');
    notice.className = 'agroToast';
    notice.dataset.error = String(error);
    const text = document.createElement('span');
    text.setAttribute('role', error ? 'alert' : 'status');
    const close = document.createElement('button');
    close.type = 'button';
    close.textContent = '×';
    close.setAttribute('aria-label', 'Dispensar notificação');
    const dismiss = () => {
      if (notice.classList.contains('agroToastSaindo')) return;
      clearTimeout(timer);
      notice.classList.add('agroToastSaindo');
      setTimeout(() => {
        notice.remove();
        toasts.delete(key);
        if (!tray.childElementCount) tray.remove();
      }, 200);
    };
    const timer = setTimeout(dismiss, 5000);
    toasts.set(key, notice);
    close.addEventListener('click', dismiss);
    notice.append(text, close);
    tray.append(notice);
    text.textContent = message;
  }

  function feedback(form, message, error = false) {
    toast(message, error);
  }

  // O navegador continua a impedir o envio de formulários inválidos.
  let informandoValidacao = false;
  document.addEventListener('invalid', event => {
    const field = event.target;
    if (!field.form) return;
    event.preventDefault();
    if (informandoValidacao) return;
    informandoValidacao = true;
    requestAnimationFrame(() => { informandoValidacao = false; });
    field.focus();
    const label = (field.labels?.[0]?.innerText || '').trim().split('\n')[0];
    let message = field.validationMessage;
    if (field.validity.valueMissing) message = field.type === 'checkbox' ? 'Marque a caixa para continuar.' : 'Preencha este campo.';
    else if (field.validity.tooShort) message = 'Use pelo menos ' + field.minLength + ' caracteres.';
    else if (field.validity.typeMismatch && field.type === 'email') message = 'Informe um e-mail válido.';
    toast([label, message].filter(Boolean).join(' · '), true);
  }, true);

  async function listarTodas(path) {
    const rows = [];
    for (let pagina=0;;pagina++) {
      const data=await api(path+(path.includes('?')?'&':'?')+'pagina='+pagina+'&tamanho=500');
      if (!Array.isArray(data)) return data;
      if (pagina && JSON.stringify(data)===JSON.stringify(rows.slice(-500))) throw new Error('A API não avançou na paginação.');
      rows.push(...data);
      if(data.length<500) return rows;
    }
  }
  async function carregarFazendas() {
    const select = document.querySelector('select.selectFazenda');
    const cabecalho = document.querySelector('.topActions, [data-atalhos-cabecalho]');
    if (!select && !cabecalho) return;
    if (select) {
      select.setAttribute('aria-label', 'Fazenda ativa');
      select.disabled = true;
    }
    try {
      const sessao = await api('/api/sessao');
      if (cabecalho) {
        acoesInterface().then(modulo => modulo.prepararAtalhoConta(sessao.perfil))
          .catch(error => console.error('Não foi possível carregar o atalho da conta.', error));
      }
      if (!select) return;
      for (const link of document.querySelectorAll('[data-consulta-proprietario]')) {
        link.hidden = sessao.perfil !== 'PROPRIETARIO';
      }
      const blocked=new Set(sessao.paginasBloqueadas||[]);
      for(const link of document.querySelectorAll('a[href]')) { if(blocked.has(new URL(link.href,location.href).pathname)){link.hidden=true;const card=link.closest('.cardModulo, .moduloCard, .cardOperacao, .cardAcao');if(card)card.hidden=true;} }
      for(const b of document.querySelectorAll('button[onclick]')) { const match=b.getAttribute('onclick').match(/(?:href\s*=|assign\()\s*['"]([^'"]+)['"]/);if(match&&blocked.has(new URL(match[1],location.href).pathname))b.hidden=true; }
      for (const titulo of document.querySelectorAll('.sidebarMenu .menuCategoria')) {
        const link = titulo.nextElementSibling;
        titulo.hidden = link?.matches('.menuItem[hidden]') ?? false;
      }
      if (document.querySelector('.sidebarMenu') && !sessao.primeiraFazendaPendente) {
        import('/fazendaweb/js/navegacao.js')
          .then(({ prepararNavegacao }) => prepararNavegacao(sessao))
          .catch(error => console.error('Não foi possível atualizar a navegação.', error));
      }
      const outrasOperacoes = document.querySelector('[data-outras-operacoes]');
      if (outrasOperacoes) outrasOperacoes.hidden = sessao.perfil !== 'PROPRIETARIO';
      if (sessao.primeiraFazendaPendente) {
        select.replaceChildren(new Option('Cadastre sua primeira fazenda', ''));
        return;
      }
      const fazendas = (await listarTodas('/api/fazendas')).filter(fazenda => fazenda.ativa);
      select.replaceChildren(...fazendas.map(fazenda => new Option(fazenda.nome, fazenda.fazendaId)));
      select.value = String(sessao.codFazenda);
      const user=document.querySelector('.userInfo strong'), farm=document.querySelector('.userInfo span'), avatar=document.querySelector('.userAvatar');
      if(user)user.textContent=sessao.login+' · '+({PROPRIETARIO:'Proprietário',GERENTE_CAMPO:'Gerente de Campo',OPERADOR:'Operador'}[sessao.perfil]||sessao.perfil);
      if(farm)farm.textContent=fazendas.find(f=>String(f.fazendaId)===select.value)?.nome||'Propriedade selecionada';
      if(avatar)avatar.textContent=sessao.login.charAt(0).toUpperCase();
      for(const b of document.querySelectorAll('.topActions .btnIcon')) { const icon=b.querySelector('[data-lucide]')?.dataset.lucide || b.querySelector('svg')?.getAttribute('class')||''; if(icon.includes('bell')&&sessao.perfil==='OPERADOR')b.hidden=true;else if(icon.includes('bell'))b.addEventListener('click',()=>location.assign('/fazendaweb/relatorioAlerta/centralAlertas.html')); }
      select.disabled = fazendas.length < 2;
      select.addEventListener('change', () => {
        selecionarFazenda(select.value);
        location.reload();
      });
    } catch (error) {
      if (!select) return;
      select.replaceChildren(new Option('Não foi possível carregar fazendas', ''));
      if (fazendaSelecionada()) {
        // A seleção pode pertencer a uma sessão anterior aberta em outra aba.
        const fazendas = await listarTodas('/api/fazendas').catch(() => []);
        if (fazendas.length && !fazendas.some(f => f.ativa && String(f.fazendaId) === fazendaSelecionada())) {
          selecionarFazenda(null);
          location.reload();
        }
      }
    }
  }

  const acoesInterface = () => import('/fazendaweb/js/acoes-interface.js');
  const confirmarAcao = (acao, registro) =>
    acoesInterface().then(modulo => modulo.confirmarAcao(acao, registro));
  window.AgroCicloAPI = { api, feedback, toast, fazendaSelecionada, selecionarFazenda, listarTodas, confirmarAcao };
  document.addEventListener('DOMContentLoaded', carregarFazendas);
  if (document.querySelector('form input[type="number"]')) {
    import('/fazendaweb/js/unidades.js').then(modulo => modulo.prepararCamposNumericos())
      .catch(error => console.error('Não foi possível carregar as unidades dos campos.', error));
  }
  if (document.querySelector('form') || document.getElementById('detalhesRegistro')) {
    import('/fazendaweb/js/mascaras.js').catch(error =>
      console.error('Não foi possível carregar as máscaras dos campos.', error));
  }
})();
