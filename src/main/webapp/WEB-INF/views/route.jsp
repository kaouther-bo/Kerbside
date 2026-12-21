<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Route planner"/><c:set var="active" value="route"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Route planner</h1><p class="sub">Click to set the start, then keep clicking to add stops.</p></div>
  <button class="btn ghost" id="locate" type="button"><svg class="i"><use href="#i-map"/></svg>Start from my location</button></div>
<div class="mapwrap">
  <div id="map" role="application" aria-label="Planned route"></div>
  <div class="card scroll">
    <label>Collect bins fuller than <b><span id="minv">60</span>%</b><input type="range" id="min" min="30" max="95" step="5" value="60"></label>
    <div class="inline" style="margin-top:10px"><button type="button" class="btn sm ghost" id="reset">Reset</button><button type="button" class="btn sm ghost" id="undo">Undo stop</button></div><p class="hint" id="msg" role="status"></p><div class="stats3"><div><small>Stops</small><b id="nStops">–</b></div><div><small>Distance</small><b id="km">–</b></div><div><small>Est. time</small><b id="mins">–</b></div></div>
    <ol id="stops" style="list-style:none;padding:0;margin:0"></ol>
    <form method="post" action="${ctx}/app/pickups" class="inline" id="assign" hidden style="margin-top:14px;flex-wrap:wrap">
      <input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatchAll"><input type="hidden" name="next" value="/app/route"><input type="hidden" name="ids" id="ids">
      <select name="driver" aria-label="Driver" required><option value="">Choose driver</option><c:forEach var="n" items="${driverNames}"><option><c:out value="${n}"/></option></c:forEach></select><button class="btn"><svg class="i"><use href="#i-truck"/></svg>Assign route</button></form>
    <p class="hint" style="margin-top:12px">Distances are straight-line estimates at about 25 km/h plus 4 minutes per stop.</p>
  </div>
</div>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css">
<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
<script src="${ctx}/js/dz.js?v=8"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  const map = L.map('map').setView([20, 0], 2), layer = L.layerGroup().addTo(map); K.dz.limit(map); let start = null;
  const el = (t, text, cls) => { const e = document.createElement(t); if (text != null) e.textContent = text; if (cls) e.className = cls; return e; };
  const pin = (n, cls) => L.divIcon({ className: '', html: '<div class="numpin ' + (cls || '') + '">' + n + '</div>', iconSize: [30, 30], iconAnchor: [15, 15] });
  const $ = id => document.getElementById(id), extra = []; let seq = 0;
  const say = t => $('msg').textContent = t;
  const dist = (a, b) => map.distance(a, b) / 1000;
  async function load() {
    const n = ++seq, min = $('min').value; $('minv').textContent = min; say('Planning route…');
    try {
      const d = await K.json('/app/api/route?min=' + min);
      const left = [...d.stops, ...extra.map((e, i) => ({ name: 'Extra stop ' + (i + 1), lat: e[0], lng: e[1] }))], stops = [];
      let at = start || (left[0] && [left[0].lat, left[0].lng]);
      while (left.length) { let k = 0; left.forEach((s, i) => { if (dist(at, [s.lat, s.lng]) < dist(at, [left[k].lat, left[k].lng])) k = i; });
        const s = left.splice(k, 1)[0]; s.leg = dist(at, [s.lat, s.lng]); at = [s.lat, s.lng]; stops.push(s); }
      const pts = (start ? [start] : []).concat(stops.map(s => [s.lat, s.lng]));
      let line = pts, km = stops.reduce((t, s) => t + s.leg, 0), mins = km / 25 * 60, note = '';
      if (pts.length > 1) try {
        const o = await (await fetch('https://router.project-osrm.org/route/v1/driving/' + pts.map(p => p[1] + ',' + p[0]).join(';') + '?overview=full&geometries=geojson', { signal: AbortSignal.timeout(8000) })).json();
        const rt = o.routes[0]; line = rt.geometry.coordinates.map(c => [c[1], c[0]]); km = rt.distance / 1000; mins = rt.duration / 60;
      } catch (e) { note = 'Road routing is unavailable, so straight lines are shown.'; }
      if (n !== seq) return;
      layer.clearLayers(); $('stops').replaceChildren();
      if (start) L.marker(start, { icon: pin('S', 'start') }).addTo(layer);
      stops.forEach((s, i) => {
        L.marker([s.lat, s.lng], { icon: pin(i + 1) }).addTo(layer).bindTooltip(el('span', s.name));
        const li = el('li', null, 'stopl'), txt = el('div');
        txt.append(el('b', s.name), el('small', s.id ? s.zone + ' · ' + s.fill + '%' : 'Added on map'));
        li.append(el('span', i + 1, 'num'), txt, el('small', s.leg.toFixed(1) + ' km')); $('stops').append(li);
      });
      if (pts.length > 1) { L.polyline(line, { color: '#168A46', weight: 5 }).addTo(layer); map.fitBounds(line, { padding: [50, 50], maxZoom: 16 }); }
      $('nStops').textContent = stops.length;
      $('km').textContent = stops.length ? km.toFixed(1) + ' km' : '–';
      $('mins').textContent = stops.length ? Math.round(mins + 4 * stops.length) + ' min' : '–';
      const ids = stops.filter(s => s.id).map(s => s.id); $('ids').value = ids.join(','); $('assign').hidden = !ids.length;
      say(note || (stops.length ? '' : 'No bins are above ' + min + '%. Click the map to add stops.'));
    } catch (e) { if (n === seq) say('Could not load the route. Reload the page and try again.'); }
  }
  function choose(la, ln) {
    if (!K.dz.inside(la, ln)) return say('Only locations inside Algeria can be selected.');
    if (!start) start = [la, ln]; else extra.push([la, ln]);
    load();
  }
  $('min').addEventListener('change', load);
  $('min').addEventListener('input', e => $('minv').textContent = e.target.value);
  $('reset').onclick = () => { start = null; extra.length = 0; load(); };
  $('undo').onclick = () => { extra.length ? extra.pop() : start = null; load(); };
  $('locate').onclick = () => navigator.geolocation ? navigator.geolocation.getCurrentPosition(p => { start = null; choose(p.coords.latitude, p.coords.longitude); }, () => say('Location is unavailable. Click the map instead.')) : say('Location is unavailable.');
  map.on('click', e => choose(e.latlng.lat, e.latlng.lng));
  try { $('min').value = localStorage.getItem('routeMin') || 60; } catch (e) { }
  load();
});
</script>
<%@ include file="_bottom.jspf" %>
