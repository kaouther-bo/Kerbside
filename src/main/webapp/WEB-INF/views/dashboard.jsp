<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Overview"/><c:set var="active" value="dashboard"/>
<%@ include file="_top.jspf" %>
<div class="ov">
<div class="head"><div><h1>Welcome, <c:out value="${sessionScope.user.name}"/></h1><p class="sub">What needs doing today. Trends are in Analytics.</p></div>
  <a class="btn" href="${ctx}/app/map"><svg class="i"><use href="#i-plus"/></svg>Add a bin</a></div>

<c:choose><c:when test="${total == 0}">
  <div class="card empty"><img src="${ctx}/img/empty.svg" alt=""><h3>No bins yet</h3><p>Place your first bin on the map. It takes about 30 seconds.</p>
    <div class="inline" style="flex-wrap:wrap;justify-content:center"><a class="btn" href="${ctx}/app/map">Place your first bin</a>
    <form method="post" action="${ctx}/app/seed" data-geo><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="seed"><input type="hidden" name="lat"><input type="hidden" name="lng">
      <button class="btn ghost">Load sample data</button></form></div>
    <p class="hint">Sample data adds 12 bins around your location with 10 days of readings and pickups.</p></div>
</c:when><c:otherwise>
<section class="kpis">
  <div class="card kpi "><span class="ic"><svg class="i"><use href="#i-bin"/></svg></span><div><span>Total bins</span><b data-count="${total}" data-suffix="">${total}</b><small>Monitored</small></div></div>
  <div class="card kpi ${critical > 0 ? 'red' : ''}"><span class="ic"><svg class="i"><use href="#i-alert"/></svg></span><div><span>High priority</span><b data-count="${critical}" data-suffix="">${critical}</b><small>Need collection now</small></div></div>
  <div class="card kpi blue"><span class="ic"><svg class="i"><use href="#i-chart"/></svg></span><div><span>Average fill</span><b data-count="${avgFill}" data-suffix="%">${avgFill}%</b><small>Across bins with data</small></div></div>
  <div class="card kpi amber"><span class="ic"><svg class="i"><use href="#i-truck"/></svg></span><div><span>Pickups</span><b data-count="${open}" data-suffix="">${open}</b><small>In progress</small></div></div>
</section>
<section class="panels">
  <div class="card"><div class="cardhead"><div><h2>Bin status</h2><p class="sub">The 10 most urgent bins.</p></div><input type="search" data-filter="#urgent" placeholder="Search bin or zone" aria-label="Search bin or zone"></div><div class="tablewrap"><table id="urgent"><thead><tr><th>Bin</th><th>Fill level</th><th>Priority</th><th>Status</th><th>Assign</th></tr></thead><tbody>
  <c:forEach var="b" items="${route}"><tr class="${b.status}">
    <td data-key><a href="${ctx}/app/bin?id=${b.id}"><b><c:out value="${b.name}"/></b></a><small><c:out value="${b.zone}"/></small></td>
    <td><div class="meter ${b.status}"><i data-w="${b.fill}"></i></div><small>${b.fill}%</small></td>
    <td><b class="score">${b.priority > 100 ? 100 : b.priority.intValue()}</b></td><td><span class="badge ${b.status}">${b.statusLabel}</span></td>
    <td><c:choose><c:when test="${openIds.contains(b.id)}"><small>Assigned</small></c:when><c:otherwise><form method="post" action="${ctx}/app/pickups" class="inline"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatch"><input type="hidden" name="bin" value="${b.id}"><input type="hidden" name="next" value="/app/dashboard"><select name="driver" aria-label="Driver" required><option value="">Choose driver</option><c:forEach var="n" items="${driverNames}"><option><c:out value="${n}"/></option></c:forEach></select><button class="btn sm">Send</button></form></c:otherwise></c:choose></td>
  </tr></c:forEach></tbody></table></div></div>
  <div class="side-col">
  <div class="card"><h2>Bin locations</h2><div id="mini"></div></div>
  <div class="card ai"><span class="bot"><svg class="i"><use href="#i-bot"/></svg></span><div><h2>AI Assistant</h2>
    <c:choose><c:when test="${empty route}"><p>No readings yet. Recommendations appear once a sensor reports.</p></c:when>
    <c:otherwise><c:set var="top" value="${route[0]}"/><p><b><c:out value="${top.name}"/></b> is the top priority at ${top.fill}% full. <c:choose><c:when test="${openIds.contains(top.id)}">A pickup is already assigned.</c:when><c:when test="${top.status == 'ok'}">Nothing is urgent yet.</c:when><c:otherwise>Assign a driver to it first.</c:otherwise></c:choose></p></c:otherwise></c:choose>
    <button class="btn sm" type="button" data-chat-open>Ask the assistant</button></div></div>
  </div>
</section>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css">
<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  const map = L.map('mini').setView([35.371, 1.317], 13);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '&copy; OpenStreetMap contributors' }).addTo(map);
  K.json('/app/api/bins').then(bins => {
    bins.forEach(b => {
      const label = document.createElement('span'); label.textContent = b.name + ': ' + b.fill + '% (' + b.statusLabel + ')';
      const icon = L.divIcon({ className: '', html: '<div class="pin ' + b.status + '"></div>', iconSize: [24, 24], iconAnchor: [12, 29] });
      L.marker([b.lat, b.lng], { icon, title: b.name }).addTo(map).bindPopup(label);
    });
    if (bins.length) map.fitBounds(bins.map(b => [b.lat, b.lng]), { padding: [20, 20] });
  });
});
</script>

</c:otherwise></c:choose>
</div>
<%@ include file="_bottom.jspf" %>
