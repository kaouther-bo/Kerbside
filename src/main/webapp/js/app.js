document.querySelectorAll('input[type=password]').forEach(i => {
  const w = document.createElement('span'), b = document.createElement('button'); w.className = 'pw'; b.type = 'button'; b.textContent = 'Show';
  i.replaceWith(w); w.append(i, b);
  b.onclick = () => { i.type = i.type === 'password' ? 'text' : 'password'; b.textContent = i.type === 'password' ? 'Show' : 'Hide'; };
});
(function () {
  const ctx = document.documentElement.dataset.ctx || '';
  window.K = Object.assign(window.K || {}, { ctx,
    json: (u) => fetch(ctx + u, { credentials: 'same-origin' }).then(r => { if (!r.ok) throw new Error(r.status); return r.json(); }),
    colors: { leaf: '#34B27B', sun: '#FFB020', coral: '#EF5350', forest: '#14573F', grey: '#9AA9A0' } });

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
    const t = document.querySelector(id);
    document.querySelectorAll(id + ' tbody tr').forEach(r => { r.hidden = !((!q || (r.querySelector('[data-key]') || r).textContent.toLowerCase().includes(q)) && (!s || r.dataset.status === s)); });
    if (t && t.hasAttribute('data-paged')) { t.dataset.page = 0; page(id); }
  }
  function page(id) {
    const t = document.querySelector(id), box = document.querySelector('[data-pager="' + id + '"]'); let size = 10;
    try { size = +localStorage.getItem('pageSize') || 10; } catch (e) { }
    const q = (document.querySelector('[data-filter="' + id + '"]') || {}).value || '', s = (document.querySelector('[data-filter-status="' + id + '"]') || {}).value || '';
    const rows = [...t.tBodies[0].rows], match = rows.filter(r => r.textContent.toLowerCase().includes(q.toLowerCase()) && (!s || r.dataset.status === s));
    const n = Math.max(1, Math.ceil(match.length / size)), i = Math.min(n - 1, +t.dataset.page || 0); t.dataset.page = i;
    rows.forEach(r => r.hidden = true); match.slice(i * size, (i + 1) * size).forEach(r => r.hidden = false);
    const [prev, next] = box.querySelectorAll('button'); prev.disabled = !i; next.disabled = i >= n - 1;
    box.querySelector('span').textContent = 'Page ' + (i + 1) + ' of ' + n + ' (' + match.length + ' records)';
    prev.onclick = () => { t.dataset.page = i - 1; page(id); }; next.onclick = () => { t.dataset.page = i + 1; page(id); };
  }
  document.querySelectorAll('table[data-paged]').forEach(t => page('#' + t.id));
  document.querySelectorAll('button[data-confirm]').forEach(b => b.addEventListener('click', e => { if (!confirm(b.dataset.confirm)) e.preventDefault(); }));
  document.querySelectorAll('[data-tab]').forEach(b => b.addEventListener('click', () => {
    document.querySelectorAll('[data-tab]').forEach(x => x.classList.toggle('on', x === b));
    document.querySelectorAll('[data-panel]').forEach(x => x.hidden = x.dataset.panel !== b.dataset.tab); history.replaceState(null, '', '#' + b.dataset.tab);
  }));
  const tab = document.querySelector('[data-tab="' + location.hash.slice(1) + '"]'); if (tab) tab.click();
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
  const log = chat.querySelector('.log'), input = chat.querySelector('input'), btn = document.getElementById('chatbtn');
  const key = 'chat:' + chat.dataset.user; let hist = [], busy = false;
  try { hist = JSON.parse(sessionStorage.getItem(key)) || []; } catch (e) { }
  const bubble = (text, cls) => { const p = document.createElement('p'); p.textContent = text; p.className = cls; log.append(p); log.scrollTop = log.scrollHeight; return p; };
  const draw = () => { log.replaceChildren(); bubble('Ask about bins, pickups, drivers, analytics or anything else.', ''); hist.forEach(m => bubble(m.text, m.role === 'user' ? 'u' : '')); };
  const save = () => { try { sessionStorage.setItem(key, JSON.stringify(hist = hist.slice(-20))); } catch (e) { } };
  async function ask(q) {
    if (busy || !q.trim()) return; busy = true; input.value = ''; bubble(q, 'u');
    const wait = bubble('', 'typing'); wait.innerHTML = '<i></i><i></i><i></i>';
    try {
      const r = await fetch(K.ctx + '/app/chat', { method: 'POST', body: new URLSearchParams({ q, history: JSON.stringify(hist), _csrf: chat.dataset.csrf }) });
      if (!r.ok) throw 0; const d = await r.json();
      hist.push({ role: 'user', text: q }, { role: 'model', text: d.answer }); save(); wait.remove(); bubble(d.answer, '');
    } catch (e) { wait.remove(); bubble('I could not reach the server. Reload and try again.', ''); }
    busy = false;
  }
  const show = open => { chat.hidden = !open; btn.setAttribute('aria-expanded', open); btn.querySelector('span').textContent = open ? 'Close' : 'Assistant'; if (open) { input.focus(); log.scrollTop = log.scrollHeight; } };
  draw();
  btn.onclick = () => show(chat.hidden);
  document.querySelectorAll('[data-chat-open]').forEach(b => b.onclick = () => show(true));
  document.querySelectorAll('[data-ask]').forEach(b => b.onclick = () => { show(true); ask(b.dataset.ask); });
  chat.querySelector('[data-chat-close]').onclick = () => { show(false); btn.focus(); };
  chat.querySelector('[data-chat-clear]').onclick = () => { hist = []; save(); draw(); };
  document.addEventListener('keydown', e => { if (e.key === 'Escape' && !chat.hidden) { show(false); btn.focus(); } });
  chat.onsubmit = e => { e.preventDefault(); ask(input.value); };
}
