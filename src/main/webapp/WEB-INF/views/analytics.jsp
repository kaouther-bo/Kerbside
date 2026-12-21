<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Analytics"/><c:set var="active" value="analytics"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Analytics</h1><p class="sub">What the readings and pickups say about your network.</p></div></div>
<div class="chips"><button type="button" data-ask="Which zone is fullest?">Which zone is fullest?</button><button type="button" data-ask="How fast are we collecting?">How fast are we collecting?</button><button type="button" data-ask="Which bins fill fastest?">Which bins fill fastest?</button></div>
<section class="grid g4" style="margin-bottom:16px">
  <div class="card kpi"><div class="ic"><svg class="i"><use href="#i-truck"/></svg></div><b id="k1">–</b><span>Collections, last 30 days</span></div>
  <div class="card kpi"><div class="ic"><svg class="i"><use href="#i-pulse"/></svg></div><b id="k2">–</b><span>Average time to collect</span></div>
  <div class="card kpi"><div class="ic"><svg class="i"><use href="#i-bin"/></svg></div><b id="k3">–</b><span>Bins in the network</span></div>
  <div class="card kpi"><div class="ic"><svg class="i"><use href="#i-alert"/></svg></div><b id="k4">–</b><span>Fastest filling bin</span></div>
</section>
<section class="grid g2e" style="margin-bottom:16px">
  <div class="card"><h2>Collections per day</h2><p class="sub">Last 14 days.</p><div class="chart"><canvas id="cDay"></canvas></div></div>
  <div class="card"><h2>When bins are fullest</h2><p class="sub">Average fill by hour of day, last 7 days.</p><div class="chart"><canvas id="cHour"></canvas></div></div>
  <div class="card"><h2>Average fill by zone</h2><p class="sub">Current level of each zone's bins.</p><div class="chart"><canvas id="cZone"></canvas></div></div>
  <div class="card"><h2>Bins by waste type</h2><p class="sub">How the network splits by stream.</p><div class="chart"><canvas id="cType"></canvas></div></div>
</section>
<div class="card"><h2>Fastest-filling bins</h2><p class="sub">Candidates for a larger container or a more frequent round.</p><div class="tablewrap"><table><thead><tr><th>Bin</th><th>Zone</th><th>Fill rate</th></tr></thead><tbody id="fast"></tbody></table></div></div>
<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  Chart.defaults.font.family = 'Manrope'; Chart.defaults.color = K.muted();
  const C = K.colors, base = { maintainAspectRatio: false, plugins: { legend: { display: false } } };
  const axes = { y: { beginAtZero: true, grid: { color: K.grid() } }, x: { grid: { display: false } } };
  K.json('/app/api/analytics').then(d => {
    document.getElementById('k1').textContent = d.done30; document.getElementById('k2').textContent = d.response ? d.response + ' min' : '–';
    document.getElementById('k3').textContent = d.bins; document.getElementById('k4').textContent = d.fastest.length ? d.fastest[0].name : '–';
    new Chart(cDay, { type: 'bar', data: { labels: d.perDay.map(x => x.d.slice(5)), datasets: [{ data: d.perDay.map(x => x.n), backgroundColor: C.leaf, borderRadius: 6 }] }, options: { ...base, scales: axes } });
    new Chart(cHour, { type: 'line', data: { labels: d.hourly.map(x => x.h + ':00'), datasets: [{ data: d.hourly.map(x => x.avg), borderColor: C.sun, backgroundColor: 'rgba(255,176,32,.15)', fill: true, tension: .35, pointRadius: 2 }] },
      options: { ...base, scales: { y: { min: 0, max: 100, ticks: { callback: v => v + '%' }, grid: { color: K.grid() } }, x: { grid: { display: false } } } } });
    const zk = Object.keys(d.zones);
    new Chart(cZone, { type: 'bar', data: { labels: zk, datasets: [{ data: zk.map(k => Math.round(d.zones[k])), backgroundColor: zk.map(k => d.zones[k] >= 85 ? C.coral : d.zones[k] >= 60 ? C.sun : C.leaf), borderRadius: 6 }] },
      options: { ...base, indexAxis: 'y', scales: { x: { min: 0, max: 100, ticks: { callback: v => v + '%' }, grid: { color: K.grid() } }, y: { grid: { display: false } } } } });
    const tk = Object.keys(d.types);
    new Chart(cType, { type: 'doughnut', data: { labels: tk, datasets: [{ data: tk.map(k => d.types[k]), borderWidth: 0, backgroundColor: ['#5B6F64', '#3A86FF', '#34B27B', '#18B8C9', '#FFB020', '#EF5350'] }] },
      options: { maintainAspectRatio: false, cutout: '64%', plugins: { legend: { position: 'right' } } } });
    const body = document.getElementById('fast');
    d.fastest.forEach(f => { const tr = document.createElement('tr'), a = document.createElement('a'), td = document.createElement('td'), b = document.createElement('b');
      a.href = K.ctx + '/app/bin?id=' + f.id; b.textContent = f.name; a.append(b); td.append(a); tr.append(td);
      [f.zone, f.rate + '% per hour'].forEach(t => { const c = document.createElement('td'); c.textContent = t; tr.append(c); }); body.append(tr); });
    if (!d.fastest.length) body.innerHTML = '<tr><td colspan="3" class="muted">Not enough readings yet to compare fill rates.</td></tr>';
  });
});
</script>
<%@ include file="_bottom.jspf" %>
