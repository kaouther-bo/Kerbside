<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${bin.name}"/><c:set var="active" value="bins"/>
<c:set var="base" value="${pageContext.request.scheme}://${pageContext.request.serverName}:${pageContext.request.serverPort}${ctx}"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><p class="sub" style="margin:0 0 6px"><a href="${ctx}/app/bins">Bins</a> / <c:out value="${bin.zone}"/></p><h1><c:out value="${bin.name}"/></h1></div>
  <c:choose><c:when test="${hasOpen}"><span class="badge warning">Pickup in progress</span></c:when>
  <c:otherwise><form method="post" action="${ctx}/app/pickups" class="inline"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatch">
    <input type="hidden" name="bin" value="${bin.id}"><input type="hidden" name="next" value="/app/bin?id=${bin.id}">
    <select name="driver" aria-label="Driver" required><option value="">Choose driver</option><c:forEach var="n" items="${driverNames}"><option><c:out value="${n}"/></option></c:forEach></select><button class="btn"><svg class="i"><use href="#i-truck"/></svg>Assign pickup</button></form></c:otherwise></c:choose></div>

<section class="grid g2" style="margin-bottom:16px">
  <div class="card binhead">
    <div class="tank ${bin.status}"><i data-h="${bin.fill}"></i><span>${bin.hasData ? bin.fill : 0}%</span></div>
    <div class="stats">
      <div><small>Status</small><span class="badge ${bin.status}">${bin.statusLabel}</span></div>
      <div><small>Predicted full in</small><b>${bin.eta}</b></div>
      <div><small>Fill rate</small><b>${bin.rateLabel}</b></div>
      <div><small>Last reading</small><b>${bin.lastSeen}</b></div>
      <div><small>Type</small><b><c:out value="${bin.type}"/></b></div>
      <div><small>Capacity</small><b>${bin.capacityL} L</b></div>
    </div>
  </div>
  <div class="card"><h2>Record a reading</h2><p class="sub">Use this when you read the level by hand.</p>
    <form method="post" action="${ctx}/app/bin" class="inline" style="margin-top:14px"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="reading"><input type="hidden" name="id" value="${bin.id}">
      <input name="fill" type="number" min="0" max="100" placeholder="Fill level, 0 to 100" aria-label="Fill level in percent" required style="width:100%"><button class="btn">Save</button></form></div>
</section>

<section class="card" style="margin-bottom:16px">
  <div class="head" style="margin-bottom:8px"><div><h2>Fill history</h2><p class="sub">Readings, with the forecast to full shown as a dashed line.</p></div>
    <div class="seg" role="group" aria-label="Time range"><button class="on" data-h="24">24 h</button><button data-h="72">3 days</button><button data-h="168">7 days</button><button data-h="720">30 days</button></div></div>
  <div class="chart"><canvas id="hist"></canvas></div>
</section>

<section class="grid g2e">
  <div class="card"><h2>Connect a sensor</h2><p class="sub">Any device that can send a web request can report this bin's fill level.</p>
    <img src="${ctx}/img/sensor.svg" alt="A sensor on a bin sending its fill level to the cloud" style="width:100%;max-width:340px;margin-top:8px">
    <p style="margin-top:12px"><small>API key</small><code class="key"><c:out value="${bin.apiKey}"/></code></p>
<pre>curl -X POST ${base}/api/readings \
  -H "X-API-Key: <c:out value="${bin.apiKey}"/>" \
  -H "Content-Type: application/json" \
  -d '{"fill": 72}'</pre></div>
  <div class="card"><h2>Recent pickups</h2>
    <c:choose><c:when test="${empty pickups}"><p class="empty">No pickups for this bin yet.</p></c:when><c:otherwise>
      <c:forEach var="p" items="${pickups}"><p style="display:flex;justify-content:space-between;gap:10px;padding:10px 0;border-top:1px solid var(--line)">
        <span><b><c:out value="${p.driver}"/></b><small>${p.created}</small></span><span class="badge ${p.done ? '' : 'warning'}">${p.done ? 'Collected' : 'In progress'}</span></p></c:forEach>
    </c:otherwise></c:choose></div>
</section>

<section class="card" style="margin-top:16px"><details><summary>Edit details</summary>
  <form method="post" action="${ctx}/app/bin" class="fields" style="margin-top:14px"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="update"><input type="hidden" name="id" value="${bin.id}">
    <label>Name<input name="name" value="<c:out value='${bin.name}'/>" required maxlength="80"></label><label>Zone<select name="zone" required><c:forEach var="z" items="${zones}"><option ${z == bin.zone ? 'selected' : ''}><c:out value="${z}"/></option></c:forEach></select></label>
    <label>Waste type<select name="type"><c:forTokens items="General,Recycling,Organic,Glass,Paper,Hazardous" delims="," var="t"><option ${t == bin.type ? 'selected' : ''}>${t}</option></c:forTokens></select></label>
    <label>Capacity (litres)<input name="capacity" type="number" min="20" max="20000" value="${bin.capacityL}"></label>
    <label>Latitude<input name="lat" value="${bin.lat}" required></label><label>Longitude<input name="lng" value="${bin.lng}" required></label>
    <div class="full inline"><button class="btn">Save changes</button></div></form>
  <form method="post" action="${ctx}/app/bin" data-confirm="Delete this bin and all its readings? This can't be undone." style="margin-top:18px"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${bin.id}">
    <button class="btn danger">Delete bin</button></form></details></section>

<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  Chart.defaults.font.family = 'Manrope'; Chart.defaults.color = K.muted();
  const fmt = v => new Date(v).toLocaleString([], { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });
  const chart = new Chart(document.getElementById('hist'), { type: 'line',
    data: { datasets: [
      { label: 'Fill level', data: [], borderColor: K.colors.leaf, backgroundColor: 'rgba(52,178,123,.15)', fill: true, tension: .25, pointRadius: 3 },
      { label: 'Forecast', data: [], borderColor: K.colors.coral, borderDash: [6, 6], pointRadius: 0 }] },
    options: { maintainAspectRatio: false, interaction: { mode: 'nearest', intersect: false },
      plugins: { legend: { display: false }, tooltip: { callbacks: { title: i => fmt(i[0].parsed.x), label: i => i.parsed.y + '%' } } },
      scales: { x: { type: 'linear', ticks: { maxTicksLimit: 6, callback: fmt }, grid: { display: false } }, y: { min: 0, max: 100, ticks: { callback: v => v + '%' }, grid: { color: K.grid() } } } } });
  function load(h) { K.json('/app/api/history?id=${bin.id}&hours=' + h).then(d => { chart.data.datasets[0].data = d.points; chart.data.datasets[1].data = d.forecast; chart.update(); }); }
  document.querySelectorAll('.seg button').forEach(b => b.addEventListener('click', () => {
    document.querySelectorAll('.seg button').forEach(x => x.classList.remove('on')); b.classList.add('on'); load(+b.dataset.h); }));
  load(24);
});
</script>
<%@ include file="_bottom.jspf" %>
