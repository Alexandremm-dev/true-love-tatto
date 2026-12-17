/* ============================================================
   TRUE LOVE TATTOO — DARK PREMIUM (site público)
   ============================================================ */
(() => {
  'use strict';
  const $ = (s, el = document) => el.querySelector(s);
  const $$ = (s, el = document) => [...el.querySelectorAll(s)];
  let content = {}, portfolio = [], visible = [], lbIndex = 0, rating = 0, lastFocus = null;

  async function api(url, opts) {
    const res = await fetch(url, opts);
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.error || 'Erro de conexão. Tente novamente.');
    return data;
  }

  /* ---------- Conteúdo editável ---------- */
  function applyContent() {
    $$('[data-c]').forEach(el => {
      if (content[el.dataset.c] != null) el.textContent = content[el.dataset.c];
    });
    const wa = `https://wa.me/${content.whatsapp}?text=${encodeURIComponent(content.whatsappMessage || '')}`;
    const ig = `https://www.instagram.com/${content.instagram}/`;
    $$('.js-wa').forEach(a => { a.href = wa; });
    $$('.js-ig').forEach(a => {
      a.href = ig;
      if (a.textContent.trim() === 'Instagram') a.textContent = '@' + content.instagram;
    });
    const hero = $('#heroMedia');
    if (content.heroImage) hero.style.backgroundImage = `url("${content.heroImage}")`;
    else hero.classList.add('is-placeholder');
    if (content.artistImage) $('#artistPhoto').style.backgroundImage = `url("${content.artistImage}")`;
    if (content.metaDescription) {
      const meta = $('meta[name="description"]');
      if (meta) meta.content = content.metaDescription;
    }
  }

  /* ---------- Portfólio ---------- */
  function renderGallery(filter = 'todos') {
    const g = $('#gallery');
    g.innerHTML = '';
    visible = filter === 'todos' ? portfolio : portfolio.filter(p => p.category === filter);

    if (!portfolio.length) {
      for (let i = 0; i < 8; i++) {
        const d = document.createElement('div');
        d.className = 'tile--demo';
        d.textContent = 'Espaço reservado — envie as fotos pelo painel';
        g.appendChild(d);
      }
      return;
    }
    if (!visible.length) {
      g.innerHTML = '<p class="empty">Nenhum trabalho nesta categoria ainda.</p>';
      return;
    }
    visible.forEach((p, i) => {
      const b = document.createElement('button');
      b.className = 'tile'; b.type = 'button';
      b.setAttribute('aria-label', `Ampliar: ${p.title}`);
      const img = document.createElement('img');
      img.src = p.image; img.alt = `${p.title} — ${p.categoryLabel}`;
      img.loading = 'lazy'; img.decoding = 'async';
      const cap = document.createElement('span');
      cap.className = 'tile__cap'; cap.textContent = p.title;
      b.append(img, cap);
      b.addEventListener('click', () => openLightbox(i));
      g.appendChild(b);
    });
  }

  function renderStrip() {
    const strip = $('#thumbStrip');
    strip.innerHTML = '';
    const items = portfolio.slice(0, 12);
    if (!items.length) {
      for (let i = 0; i < 7; i++) {
        const d = document.createElement('div');
        d.className = 'thumb thumb--empty';
        d.textContent = 'sem foto';
        strip.appendChild(d);
      }
      return;
    }
    items.forEach(p => {
      const b = document.createElement('button');
      b.className = 'thumb'; b.type = 'button';
      b.setAttribute('aria-label', `Ampliar: ${p.title}`);
      const img = document.createElement('img');
      img.src = p.image; img.alt = ''; img.loading = 'lazy';
      b.appendChild(img);
      b.addEventListener('click', () => {
        const idx = visible.findIndex(v => v.id === p.id);
        if (idx >= 0) openLightbox(idx);
      });
      strip.appendChild(b);
    });
  }

  $$('.chip').forEach(c => c.addEventListener('click', () => {
    $$('.chip').forEach(x => { x.classList.remove('is-active'); x.setAttribute('aria-selected', 'false'); });
    c.classList.add('is-active'); c.setAttribute('aria-selected', 'true');
    renderGallery(c.dataset.filter);
  }));

  /* ---------- Lightbox ---------- */
  const lb = $('#lightbox');
  function showLb() {
    const p = visible[lbIndex];
    $('#lbImg').src = p.image;
    $('#lbImg').alt = p.title;
    $('#lbCap').textContent = `${p.title} · ${p.categoryLabel} (${lbIndex + 1}/${visible.length})`;
  }
  function openLightbox(i) {
    lastFocus = document.activeElement;
    lbIndex = i; showLb(); lb.hidden = false;
    document.body.classList.add('no-scroll');
    $('.lightbox__close').focus();
  }
  function closeLightbox() {
    lb.hidden = true;
    document.body.classList.remove('no-scroll');
    if (lastFocus) lastFocus.focus();
  }
  const step = d => { lbIndex = (lbIndex + d + visible.length) % visible.length; showLb(); };
  $('#lbPrev').addEventListener('click', () => step(-1));
  $('#lbNext').addEventListener('click', () => step(1));
  lb.addEventListener('click', e => {
    if (e.target === lb || e.target.hasAttribute('data-close')) closeLightbox();
  });
  let tx = 0;
  lb.addEventListener('touchstart', e => { tx = e.changedTouches[0].clientX; }, { passive: true });
  lb.addEventListener('touchend', e => {
    const dx = e.changedTouches[0].clientX - tx;
    if (Math.abs(dx) > 50) step(dx < 0 ? 1 : -1);
  });

  /* ---------- Agendamento ---------- */
  const modal = $('#bookingModal');
  function openModal() {
    lastFocus = document.activeElement;
    closeMenu();
    modal.hidden = false;
    document.body.classList.add('no-scroll');
    $('.js-wa', modal).focus();
  }
  function closeModal() {
    modal.hidden = true;
    document.body.classList.remove('no-scroll');
    if (lastFocus) lastFocus.focus();
  }
  $$('.js-booking').forEach(b => b.addEventListener('click', openModal));
  $$('[data-close]', modal).forEach(b => b.addEventListener('click', closeModal));

  document.addEventListener('keydown', e => {
    if (e.key === 'Escape') {
      if (!lb.hidden) closeLightbox();
      if (!modal.hidden) closeModal();
      closeMenu();
    }
    if (!lb.hidden && e.key === 'ArrowRight') step(1);
    if (!lb.hidden && e.key === 'ArrowLeft') step(-1);
  });

  /* ---------- Menu do celular ---------- */
  const menuBtn = $('.menu-btn'), nav = $('#nav');
  function closeMenu() {
    nav.classList.remove('is-open');
    menuBtn.setAttribute('aria-expanded', 'false');
  }
  menuBtn.addEventListener('click', () => {
    const open = nav.classList.toggle('is-open');
    menuBtn.setAttribute('aria-expanded', String(open));
  });
  $$('a', nav).forEach(a => a.addEventListener('click', closeMenu));

  /* ---------- Seção ativa no menu ---------- */
  const sections = ['inicio', 'portfolio', 'sobre', 'avaliacoes', 'contato'];
  if ('IntersectionObserver' in window) {
    const obs = new IntersectionObserver(entries => {
      entries.forEach(en => {
        if (!en.isIntersecting) return;
        $$('.nav a').forEach(a =>
          a.classList.toggle('is-active', a.getAttribute('href') === '#' + en.target.id));
      });
    }, { rootMargin: '-45% 0px -50% 0px' });
    sections.forEach(id => { const el = document.getElementById(id); if (el) obs.observe(el); });
  }

  /* ---------- Avaliações ---------- */
  const starsText = n => '★'.repeat(Math.round(n)) + '☆'.repeat(5 - Math.round(n));

  async function loadReviews() {
    const { list, total, average } = await api('/api/reviews');
    const avgText = Number(average).toFixed(1).replace('.', ',');
    $('#avg').textContent = avgText;
    $('#ratingValue').textContent = avgText;
    $('#avgStars').textContent = starsText(average);
    $('#cardStars').textContent = starsText(average);
    $('#total').textContent = total ? `${total} ${total > 1 ? 'avaliações' : 'avaliação'}` : 'Seja o primeiro a avaliar';
    $('#cardCount').textContent = total ? `${total} ${total > 1 ? 'avaliações' : 'avaliação'}` : 'sem avaliações ainda';

    const box = $('#reviewList');
    box.innerHTML = '';
    list.forEach(r => {
      const art = document.createElement('article');
      art.className = 'review';
      const s = document.createElement('span');
      s.className = 'stars-static'; s.textContent = starsText(r.rating);
      s.setAttribute('aria-label', `${r.rating} de 5 estrelas`);
      const p = document.createElement('p'); p.textContent = r.text;
      const sm = document.createElement('small');
      sm.textContent = `${r.name || 'Cliente'} · ${r.date}`;
      art.append(s, p, sm);
      box.appendChild(art);
    });
  }

  function setRating(v) {
    rating = v;
    $('#ratingLabel').textContent = v;
    $$('.star').forEach(s => {
      const on = +s.dataset.v <= v;
      s.classList.toggle('is-on', on);
      s.setAttribute('aria-pressed', String(on));
    });
  }
  $$('.star').forEach(s => {
    s.addEventListener('click', () => setRating(+s.dataset.v));
    s.addEventListener('mouseenter', () =>
      $$('.star').forEach(x => x.classList.toggle('is-on', +x.dataset.v <= +s.dataset.v)));
  });
  $('#starRow').addEventListener('mouseleave', () => setRating(rating));
  $('#starClear').addEventListener('click', () => setRating(0));

  $('#reviewForm').addEventListener('submit', async e => {
    e.preventDefault();
    const f = e.target, msg = $('#reviewMsg'), btn = $('button[type=submit]', f);
    const text = f.elements.text.value.trim();
    msg.className = 'form-msg';
    if (text.length < 10) {
      msg.textContent = 'Escreva pelo menos 10 caracteres.';
      msg.classList.add('err'); f.elements.text.focus(); return;
    }
    btn.disabled = true; btn.textContent = 'Enviando...';
    try {
      await api('/api/reviews', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          name: f.elements.name.value,
          text,
          rating,
          website: f.elements.website.value
        })
      });
      f.reset(); setRating(0);
      msg.textContent = 'Obrigado! Sua avaliação será publicada após aprovação.';
      msg.classList.add('ok');
    } catch (err) {
      msg.textContent = err.message; msg.classList.add('err');
    } finally {
      btn.disabled = false; btn.textContent = 'Enviar avaliação';
    }
  });

  /* ---------- Início ---------- */
  $('#year').textContent = new Date().getFullYear();
  Promise.all([api('/api/content'), api('/api/portfolio')])
    .then(([c, p]) => {
      content = c; portfolio = p;
      applyContent(); renderGallery(); renderStrip();
    })
    .catch(() => { renderGallery(); renderStrip(); });
  loadReviews().catch(() => {});
})();
