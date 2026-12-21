<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Map"/><c:set var="active" value="map"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Map</h1><p class="sub">Every bin, colored by urgency. Click an empty spot to place a new bin.</p></div>
  <button class="btn ghost" id="locate" type="button"><svg class="i"><use href="#i-map"/></svg>Use my location</button></div>
<div class="mapwrap">
  <div id="map" role="application" aria-label="Map of bins"></div>
  <form class="card" method="post" action="${ctx}/app/bins" style="display:grid;gap:14px">
    <input type="hidden" name="_csrf" value="${csrf}">
    <div><h2>Add a bin</h2><p class="hint" id="pickHint">Click the map to choose the location.</p></div>
    <label>Name<input name="name" placeholder="e.g. Market Square" maxlength="80" required></label>
    <div class="fields"><label>Zone<select name="zone" required><c:forEach var="z" items="${zones}"><option ><c:out value="${z}"/></option></c:forEach></select></label>
      <label>Waste type<select name="type"><option>General</option><option>Recycling</option><option>Organic</option><option>Glass</option><option>Paper</option><option>Hazardous</option></select></label></div>
    <label>Capacity (litres)<input name="capacity" type="number" min="20" max="20000" value="240"></label>
    <div class="fields"><label>Latitude<input name="lat" id="lat" readonly required></label><label>Longitude<input name="lng" id="lng" readonly required></label></div>
    <button class="btn" id="save" disabled><svg class="i"><use href="#i-plus"/></svg>Save bin</button>
    <div class="hint"><span class="dot" style="background:var(--leaf)"></span> Healthy &nbsp;<span class="dot" style="background:var(--sun)"></span> Filling &nbsp;<span class="dot" style="background:var(--coral)"></span> Collect now</div>
  </form>
</div>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css">
<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
<script src="${ctx}/js/dz.js?v=8"></script>
<script>
window.addEventListener('DOMContentLoaded', () => {
  const map = L.map('map').setView([20, 0], 2); K.dz.limit(map);
  const el = (tag, text, cls) => { const e = document.createElement(tag); e.textContent = text; if (cls) e.className = cls; return e; };
  K.json('/app/api/bins').then(bins => {
    const pts = [];
    bins.forEach(b => {
      const icon = L.divIcon({ className: '', html: '<div class="pin ' + b.status + '"><span>' + (b.hasData ? b.fill + '%' : '–') + '</span></div>', iconSize: [38, 38], iconAnchor: [19, 38], popupAnchor: [0, -36] });
      const pop = document.createElement('div');
      pop.append(el('b', b.name), el('br'), el('span', b.zone + ' · ' + b.type), el('br'), el('span', b.statusLabel + ' · full in: ' + b.eta), el('br'));
      const a = el('a', 'Open bin'); a.href = K.ctx + '/app/bin?id=' + b.id; pop.append(a);
      L.marker([b.lat, b.lng], { icon }).addTo(map).bindPopup(pop); pts.push([b.lat, b.lng]);
    });
    if (pts.length) map.fitBounds(pts, { padding: [50, 50], maxZoom: 16 }); else locate();
  });
  let pick = null;
  const lat = document.getElementById('lat'), lng = document.getElementById('lng'), save = document.getElementById('save');
  function setPick(ll) {
    if (!pick) { pick = L.marker(ll, { draggable: true }).addTo(map); pick.on('dragend', () => { const p = pick.getLatLng(); K.dz.inside(p.lat, p.lng) ? setPick(p) : pick.setLatLng([+lat.value, +lng.value]); }); } else pick.setLatLng(ll);
    lat.value = ll.lat.toFixed(6); lng.value = ll.lng.toFixed(6); save.disabled = false; document.getElementById('pickHint').textContent = 'Location chosen. Drag the marker to adjust it.';
  }
  map.on('click', e => K.dz.inside(e.latlng.lat, e.latlng.lng) ? setPick(e.latlng) : (document.getElementById('pickHint').textContent = 'Only locations inside Algeria can be selected.'));
  function locate() { if (navigator.geolocation) navigator.geolocation.getCurrentPosition(p => K.dz.inside(p.coords.latitude, p.coords.longitude) && map.setView([p.coords.latitude, p.coords.longitude], 15), () => {}); }
  document.getElementById('locate').addEventListener('click', locate);
});
</script>
<%@ include file="_bottom.jspf" %>
