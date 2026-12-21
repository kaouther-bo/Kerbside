document.querySelectorAll('input[type=password]').forEach(i => {
  const w = document.createElement('span'), b = document.createElement('button'); w.className = 'pw'; b.type = 'button'; b.textContent = 'Show';
  i.replaceWith(w); w.append(i, b);
  b.onclick = () => { i.type = i.type === 'password' ? 'text' : 'password'; b.textContent = i.type === 'password' ? 'Show' : 'Hide'; };
});
(function () {
  const ctx = document.documentElement.dataset.ctx || '';
  window.K = { ctx,
    json: (u) => fetch(ctx + u, { credentials: 'same-origin' }).then(r => { if (!r.ok) throw new Error(r.status); return r.json(); }),
    colors: { leaf: '#34B27B', sun: '#FFB020', coral: '#EF5350', forest: '#14573F', grey: '#9AA9A0' } };

  // animated numbers
  document.querySelectorAll('[data-count]').forEach(el => {
    const end = +el.dataset.count, suffix = el.dataset.suffix || '', t0 = performance.now(), dur = 900;
    const tick = t => { const p = Math.min(1, (t - t0) / dur), e = 1 - Math.pow(1 - p, 3); el.textContent = Math.round(end * e).toLocaleString() + suffix; if (p < 1) requestAnimationFrame(tick); };
    requestAnimationFrame(tick);
  });
  // animate meters and tanks after load
  requestAnimationFrame(() => setTimeout(() => {
    document.querySelectorAll('.meter i[data-w]').forEach(e => e.style.width = e.dataset.w + '%');
    document.querySelectorAll('.tank i[data-h]').forEach(e => e.style.height = e.dataset.h + '%');
  }, 60));
  // scroll reveal
  if ('IntersectionObserver' in window) {
    const io = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); } }), { threshold: .15 });
    document.querySelectorAll('.reveal').forEach(e => io.observe(e));
  } else document.querySelectorAll('.reveal').forEach(e => e.classList.add('in'));
  // toast
  const t = document.querySelector('.toast'); if (t) setTimeout(() => { t.classList.add('out'); setTimeout(() => t.remove(), 500); }, 4500);
  // confirm before destructive forms
  document.querySelectorAll('form[data-confirm]').forEach(f => f.addEventListener('submit', e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); }));
  // table filter: <input data-filter="#tableId"> and <select data-filter-status="#tableId">
  function applyFilter(id) {
    const q = (document.querySelector('[data-filter="' + id + '"]') || { value: '' }).value.toLowerCase();
    const s = (document.querySelector('[data-filter-status="' + id + '"]') || { value: '' }).value;
    document.querySelectorAll(id + ' tbody tr').forEach(r => { r.hidden = !((!q || (r.querySelector('[data-key]') || r).textContent.toLowerCase().includes(q)) && (!s || r.dataset.status === s)); });
  }
  document.querySelectorAll('[data-filter],[data-filter-status]').forEach(el => el.addEventListener('input', () => applyFilter(el.dataset.filter || el.dataset.filterStatus)));
  // mobile menu
  const mb = document.getElementById('menu'); if (mb) mb.addEventListener('click', () => document.querySelector('.side').classList.toggle('open'));
})();

// ---- v2.1 additions: theme, chart colours, geolocation for sample data, hero parallax
(function () {
  const dark = () => document.documentElement.dataset.theme === 'dark';
  K.grid = () => dark() ? '#233229' : '#EEF2EF';
  K.muted = () => dark() ? '#92A699' : '#62746A';
  const th = document.getElementById('theme');
  if (th) th.addEventListener('click', () => {
    const next = dark() ? 'light' : 'dark'; document.documentElement.dataset.theme = next;
    try { localStorage.setItem('theme', next); } catch (e) { }
    if (document.querySelector('canvas')) location.reload();
  });
  document.querySelectorAll('form[data-geo]').forEach(f => {
    if (navigator.geolocation) navigator.geolocation.getCurrentPosition(p => { f.lat.value = p.coords.latitude; f.lng.value = p.coords.longitude; }, () => { });
  });
  const hero = document.querySelector('.hero');
  if (hero && matchMedia('(prefers-reduced-motion: no-preference)').matches)
    hero.addEventListener('mousemove', e => { hero.style.setProperty('--px', (e.clientX / innerWidth - .5) * 16 + 'px'); hero.style.setProperty('--py', (e.clientY / innerHeight - .5) * 10 + 'px'); });
})();


const chat = document.getElementById('chat');
if (chat) {
  const log = chat.querySelector('.log'), input = chat.querySelector('input');
  const say = (text, cls) => { const p = document.createElement('p'); p.textContent = text; p.className = cls || ''; log.append(p); log.scrollTop = log.scrollHeight; };
  const btn = document.getElementById('chatbtn');
  const show = open => {
    chat.hidden = !open; btn.setAttribute('aria-expanded', open); btn.querySelector('span').textContent = open ? 'Close' : 'Assistant';
    if (open) input.focus();
  };
  btn.onclick = () => show(chat.hidden);
  document.querySelectorAll('[data-chat-open]').forEach(b => b.onclick = () => show(true));
  chat.querySelector('[data-chat-close]').onclick = () => { show(false); btn.focus(); };
  document.addEventListener('keydown', e => { if (e.key === 'Escape' && !chat.hidden) { show(false); btn.focus(); } });
  chat.onsubmit = e => { e.preventDefault(); const q = input.value; input.value = ''; say(q, 'u');
    K.json('/app/chat?q=' + encodeURIComponent(q)).then(d => say(d.answer)).catch(() => say('I could not reach the server. Reload and try again.')); };
}
