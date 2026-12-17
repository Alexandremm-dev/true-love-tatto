/* ============================================================
   Painel administrativo — True Love Tattoo (Dark Premium)
   ============================================================ */
(() => {
  'use strict';
  const $ = (s, el = document) => el.querySelector(s);
  const $$ = (s, el = document) => [...el.querySelectorAll(s)];

  const CATS = {
    realismo: 'Realismo',
    masculinas: 'Tatuagens masculinas',
    femininas: 'Tatuagens femininas',
    fechamentos: 'Fechamentos',
    recentes: 'Trabalhos recentes'
  };

  const FIELDS = [
    ['brand', 'Nome da marca'],
    ['artistName', 'Nome do artista'],
    ['specialty', 'Especialidade'],
    ['heroPhrase', 'Frase de apresentação'],
    ['location', 'Localização'],
    ['attendance', 'Atendimento'],
    ['aboutTitle', 'Título "Sobre"'],
    ['aboutText', 'Texto sobre o artista', 'textarea'],
    ['whatsapp', 'WhatsApp (só números, com DDI e DDD — ex.: 5511999999999)'],
    ['whatsappMessage', 'Mensagem inicial do WhatsApp', 'textarea'],
    ['instagram', 'Instagram (sem @)'],
    ['metaDescription', 'Descrição para o Google (SEO)', 'textarea']
  ];

  let reviewFilter = 'pending';

  const toast = t => {
    const el = $('#toast');
    el.textContent = t; el.hidden = false;
    clearTimeout(el._t);
    el._t = setTimeout(() => { el.hidden = true; }, 3000);
  };

  async function api(url, opts = {}) {
    const res = await fetch(url, opts);
    if (res.status === 401) { location.href = '/admin/login'; throw new Error('Sessão expirada'); }
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.error || 'Erro na operação.');
    return data;
  }
  const json = (method, body) => ({
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));

  /* ---------- Abas ---------- */
  $$('.tab').forEach(t => t.addEventListener('click', () => {
    $$('.tab').forEach(x => x.classList.toggle('is-active', x === t));
    $$('.panel').forEach(p => p.classList.toggle('is-active', p.id === t.dataset.tab));
  }));

  $('#logout').addEventListener('click', async () => {
    try { await api('/api/admin/logout', { method: 'POST' }); } catch (e) { /* sai mesmo assim */ }
    location.href = '/admin/login';
  });

  /* ---------- Textos ---------- */
  async function loadContent() {
    const c = await api('/api/content');
    const f = $('#contentForm');
    f.innerHTML = '<h2>Textos e contatos do site</h2>';
    FIELDS.forEach(([k, label, type]) => {
      const l = document.createElement('label');
      l.textContent = label;
      const i = document.createElement(type === 'textarea' ? 'textarea' : 'input');
      i.name = k;
      i.value = c[k] || '';
      l.appendChild(i);
      f.appendChild(l);
    });
    const b = document.createElement('button');
    b.className = 'btn'; b.textContent = 'Salvar alterações';
    f.appendChild(b);
    if (c.heroImage) $('#prevHero').src = c.heroImage;
    if (c.artistImage) $('#prevArtist').src = c.artistImage;
  }

  $('#contentForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      const body = Object.fromEntries(new FormData(e.target));
      await api('/api/admin/content', json('PUT', body));
      toast('Textos salvos!');
      loadContent();
    } catch (err) { toast(err.message); }
  });

  /* ---------- Fotos do site ---------- */
  $$('#imagens input[type=file]').forEach(inp => inp.addEventListener('change', async () => {
    if (!inp.files[0]) return;
    const fd = new FormData();
    fd.append('image', inp.files[0]);
    toast('Enviando foto...');
    try {
      const { url } = await api('/api/admin/site-image/' + inp.dataset.target, { method: 'POST', body: fd });
      $(inp.dataset.target === 'hero' ? '#prevHero' : '#prevArtist').src = url;
      toast('Foto atualizada!');
    } catch (err) { toast(err.message); }
    inp.value = '';
  }));

  /* ---------- Portfólio ---------- */
  const catOptions = sel => Object.entries(CATS)
    .map(([v, l]) => `<option value="${v}"${v === sel ? ' selected' : ''}>${esc(l)}</option>`).join('');

  $('#addForm select').innerHTML = catOptions();

  async function loadPortfolio() {
    const list = await api('/api/admin/portfolio');
    const box = $('#portfolioList');
    box.innerHTML = list.length ? '' : '<p class="status">Nenhuma tatuagem cadastrada.</p>';

    list.forEach(p => {
      const d = document.createElement('form');
      d.className = 'item';
      d.innerHTML = `<img alt="">
        <label>Título <input name="title" maxlength="120"></label>
        <label>Categoria <select name="category">${catOptions(p.category)}</select></label>
        <label>Substituir foto <input type="file" name="image" accept="image/*"></label>
        <div class="actions">
          <button class="btn">Salvar</button>
          <button type="button" class="btn btn--danger">Remover</button>
        </div>`;
      $('img', d).src = p.image;
      d.elements.title.value = p.title;

      d.addEventListener('submit', async e => {
        e.preventDefault();
        const fd = new FormData(d);
        if (!d.elements.image.files[0]) fd.delete('image');
        try {
          await api('/api/admin/portfolio/' + p.id, { method: 'PUT', body: fd });
          toast('Atualizado!');
          loadPortfolio();
        } catch (err) { toast(err.message); }
      });

      $('.btn--danger', d).addEventListener('click', async () => {
        if (!confirm('Remover esta tatuagem do portfólio?')) return;
        try {
          await api('/api/admin/portfolio/' + p.id, { method: 'DELETE' });
          toast('Removida.');
          loadPortfolio();
        } catch (err) { toast(err.message); }
      });

      box.appendChild(d);
    });
  }

  $('#addForm').addEventListener('submit', async e => {
    e.preventDefault();
    const f = e.target, b = $('button', f);
    b.disabled = true; b.textContent = 'Enviando...';
    try {
      await api('/api/admin/portfolio', { method: 'POST', body: new FormData(f) });
      f.reset();
      toast('Tatuagem adicionada!');
      loadPortfolio();
    } catch (err) { toast(err.message); }
    finally { b.disabled = false; b.textContent = 'Adicionar'; }
  });

  /* ---------- Avaliações ---------- */
  const LABEL = { pending: 'Pendente', approved: 'Aprovada', hidden: 'Oculta' };

  async function loadReviews() {
    const all = await api('/api/admin/reviews');
    const pend = all.filter(r => r.status === 'pending').length;
    $('#pendingBadge').hidden = !pend;
    $('#pendingBadge').textContent = pend;

    const list = reviewFilter === 'all' ? all : all.filter(r => r.status === reviewFilter);
    const box = $('#reviewList');
    box.innerHTML = list.length ? '' : '<p class="status">Nenhuma avaliação aqui.</p>';

    list.forEach(r => {
      const d = document.createElement('div');
      d.className = 'item';
      d.innerHTML = `<div><span class="stars"></span> <span class="status st"></span></div>
        <p class="t"></p><small class="status n"></small>
        <div class="actions">
          ${r.status !== 'approved' ? '<button class="btn" data-a="approved">Aprovar</button>' : ''}
          ${r.status !== 'hidden' ? '<button class="btn btn--ghost" data-a="hidden">Ocultar</button>' : ''}
          <button class="btn btn--danger" data-a="delete">Excluir</button>
        </div>`;
      $('.stars', d).textContent = '★'.repeat(r.rating) + '☆'.repeat(5 - r.rating);
      $('.st', d).textContent = LABEL[r.status];
      $('.t', d).textContent = r.text;
      $('.n', d).textContent = `${r.name || 'Anônimo'} · ${r.createdAt}`;

      $$('[data-a]', d).forEach(b => b.addEventListener('click', async () => {
        try {
          if (b.dataset.a === 'delete') {
            if (!confirm('Excluir definitivamente?')) return;
            await api('/api/admin/reviews/' + r.id, { method: 'DELETE' });
          } else {
            await api('/api/admin/reviews/' + r.id, json('PATCH', { status: b.dataset.a }));
          }
          toast('Feito!');
          loadReviews();
        } catch (err) { toast(err.message); }
      }));

      box.appendChild(d);
    });
  }

  $$('#avaliacoes .chip').forEach(c => c.addEventListener('click', () => {
    $$('#avaliacoes .chip').forEach(x => x.classList.toggle('is-active', x === c));
    reviewFilter = c.dataset.status;
    loadReviews();
  }));

  loadContent().catch(e => toast(e.message));
  loadPortfolio().catch(e => toast(e.message));
  loadReviews().catch(e => toast(e.message));
})();
