<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Smart waste management"/><c:set var="bodyClass" value="land"/>
<%@ include file="_head.jspf" %>
<div class="hero-wrap">
<nav>
  <a class="brand" href="${ctx}/"><span class="logo"><svg class="i"><use href="#i-leaf"/></svg></span>Kerbside</a>
  <div class="links"><a href="#features">Features</a><a href="#types">Waste types</a><a href="#api">Sensor API</a>
    <button class="iconbtn" id="theme" type="button" aria-label="Switch light or dark mode" style="color:var(--muted)"><svg class="i"><use href="#i-moon"/></svg></button>
    <c:choose><c:when test="${not empty sessionScope.user}"><a class="btn" href="${ctx}/app/dashboard">Open dashboard</a></c:when>
    <c:otherwise><a href="${ctx}/login">Sign in</a><a class="btn" href="${ctx}/register">Get started</a></c:otherwise></c:choose></div>
</nav>
<header class="hero">
  <div>
    <h1>Empty bins when they're full, not on a fixed round.</h1>
    <p>Kerbside tracks every bin on a live map, learns how fast each one fills, and plans the shortest route to the ones that matter, so trucks stop driving to bins that are half empty.</p>
    <div class="cta"><a class="btn sun lg" href="${ctx}/register">Create your workspace</a><a class="btn ghost lg" href="#features">See what's inside</a></div>
  </div>
  <div class="hero-art">
    <img src="${ctx}/img/hero.svg" alt="Smart bins filling while a collection truck drives past">
    <div class="glass a"><small>Old Town Square</small><b>92% full</b><small>Collect within 2 h</small></div>
    <div class="glass b"><small>Planned route</small><b>6 stops · 11.4 km</b><small>Shortest order found</small></div>
  </div>
</header>
</div>
<section class="livebar" aria-label="Live totals"><div>
  <p><b data-count="${totals[0]}">0</b><span>bins on the map</span></p>
  <p><b data-count="${totals[1]}">0</b><span>sensor readings recorded</span></p>
  <p><b data-count="${totals[2]}">0</b><span>pickups completed</span></p>
</div></section>
<section class="section" id="features">
  <h2 class="reveal">Everything a collection team needs to plan the day</h2>
  <div class="feat">
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-pulse"/></svg></div><h3>Forecasts that learn</h3><p>Each bin's fill rate is calculated from its own readings, so you see when it will be full, not just how full it is now.</p></div>
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-route"/></svg></div><h3>Shortest-route planner</h3><p>Pick how full is "full enough" and get the stops in the best order, with distance and time, drawn on the map.</p></div>
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-chart"/></svg></div><h3>Analytics that explain</h3><p>See collections per day, response times, the fastest-filling bins and when each zone peaks.</p></div>
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-map"/></svg></div><h3>Live city map</h3><p>Every bin is a pin colored by urgency. Click the map to place a new bin where it actually stands.</p></div>
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-truck"/></svg></div><h3>One-click dispatch</h3><p>Assign a driver to one bin or a whole route. The bin resets itself when it's collected.</p></div>
    <div class="card reveal"><div class="ic"><svg class="i"><use href="#i-signal"/></svg></div><h3>Open sensor API</h3><p>Any device that can send a web request can report a fill level. No special hardware needed.</p></div>
  </div>
</section>
<section class="section" id="types">
  <h2 class="reveal">Built for every kind of waste stream</h2>
  <div class="types">
    <c:forTokens items="General,Recycling,Organic,Glass,Paper,Hazardous" delims="," var="t">
      <div class="type t-${t} reveal"><svg class="i"><use href="#i-t-${t}"/></svg><div><b>${t}</b><small>Tracked separately</small></div></div>
    </c:forTokens>
  </div>
</section>
<section class="section" id="api">
  <div class="api-grid">
    <div><h2 class="reveal">Connect a sensor in one request</h2>
<pre class="reveal">curl -X POST ${ctx}/api/readings \
  -H "X-API-Key: YOUR_BIN_KEY" \
  -H "Content-Type: application/json" \
  -d '{"fill": 72}'</pre></div>
    <img class="reveal" src="${ctx}/img/sensor.svg" alt="A sensor on a bin sending its fill level to the cloud">
  </div>
</section>
<div class="cta-band reveal"><h2>Plan tomorrow's route from today's data.</h2><a class="btn sun lg" href="${ctx}/register">Create your workspace</a></div>
<footer class="land-foot">Kerbside · Smart waste management</footer>
<%@ include file="_foot.jspf" %>
