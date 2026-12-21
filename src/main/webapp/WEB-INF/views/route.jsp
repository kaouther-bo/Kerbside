<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Route planner"/><c:set var="active" value="route"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Route planner</h1><p class="sub">Click the map to set where the truck starts.</p></div>
  <button class="btn ghost" id="locate" type="button"><svg class="i"><use href="#i-map"/></svg>Start from my location</button></div>
<div class="mapwrap">
  <div id="map" role="application" aria-label="Planned route"></div>
  <div class="card scroll">
    <label>Collect bins fuller than <b><span id="minv">60</span>%</b><input type="range" id="min" min="30" max="95" step="5" value="60"></label>
    <div class="stats3"><div><small>Stops</small><b id="nStops">–</b></div><div><small>Distance</small><b id="km">–</b></div><div><small>Est. time</small><b id="mins">–</b></div></div>
    <ol id="stops" style="list-style:none;padding:0;margin:0"></ol>
    <form method="post" action="${ctx}/app/pickups" class="inline" id="assign" hidden style="margin-top:14px;flex-wrap:wrap">
      <input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatchAll"><input type="hidden" name="next" value="/app/route"><input type="hidden" name="ids" id="ids">
      <select name="driver" aria-label="Driver" required><option value="">Choose driver</option><c:forEach var="n" items="${driverNames}"><option><c:out value="${n}"/></option></c:forEach></select><button class="btn"><svg class="i"><use href="#i-truck"/></svg>Assign route</button></form>
    <p class="hint" style="margin-top:12px">Distances are straight-line estimates at about 25 km/h plus 4 minutes per stop.</p>
  </div>
</div>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css">
<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  const map = L.map('map').setView([20, 0], 2), layer = L.layerGroup().addTo(map); let start = null;
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19, attribution: '&copy; OpenStreetMap contributors' }).addTo(map);
  const el = (t, text, cls) => { const e = document.createElement(t); if (text != null) e.textContent = text; if (cls) e.className = cls; return e; };
  const pin = (n, cls) => L.divIcon({ className: '', html: '<div class="numpin ' + (cls || '') + '">' + n + '</div>', iconSize: [30, 30], iconAnchor: [15, 15] });
  function load() {
    const min = document.getElementById('min').value; document.getElementById('minv').textContent = min;
    K.json('/app/api/route?min=' + min + (start ? '&lat=' + start[0] + '&lng=' + start[1] : '')).then(d => {
      layer.clearLayers(); const list = document.getElementById('stops'); list.replaceChildren();
      document.getElementById('nStops').textContent = d.stops.length;
      document.getElementById('km').textContent = d.stops.length ? d.km + ' km' : '–';
      document.getElementById('mins').textContent = d.stops.length ? d.minutes + ' min' : '–';
      document.getElementById('assign').hidden = !d.stops.length;
      document.getElementById('ids').value = d.stops.map(s => s.id).join(',');
      if (start) L.marker(start, { icon: pin('S', 'start') }).addTo(layer);
      if (!d.stops.length) { if (start) map.setView(start, 14); const li = el('li', 'No bins are above ' + min + '% right now. Lower the threshold to see more.', 'hint'); li.style.padding = '14px 0'; list.append(li); return; }
      const pts = start ? [start] : []; 
      d.stops.forEach((s, i) => {
        pts.push([s.lat, s.lng]); L.marker([s.lat, s.lng], { icon: pin(i + 1) }).addTo(layer).bindTooltip(s.name);
        const li = el('li', null, 'stopl'); li.style.animationDelay = i * 50 + 'ms';
        const txt = el('div'); txt.append(el('b', s.name), el('small', s.zone + ' · ' + s.fill + '% · full in: ' + s.eta));
        li.append(el('span', i + 1, 'num'), txt, el('small', i === 0 && !start ? 'Start' : s.leg + ' km')); list.append(li);
      });
      L.polyline(pts, { color: '#34B27B', weight: 5, className: 'route-line' }).addTo(layer);
      map.fitBounds(pts, { padding: [50, 50], maxZoom: 16 });
    });
  }
  document.getElementById('min').addEventListener('change', load);
  document.getElementById('min').addEventListener('input', e => document.getElementById('minv').textContent = e.target.value);
  document.getElementById('locate').addEventListener('click', () => navigator.geolocation && navigator.geolocation.getCurrentPosition(p => { start = [p.coords.latitude, p.coords.longitude]; load(); }, () => { }));
  map.on('click', e => { start = [e.latlng.lat, e.latlng.lng]; load(); });
  load();
});
</script>
<%@ include file="_bottom.jspf" %>
