<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Drivers"/><c:set var="active" value="drivers"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Drivers</h1><p class="sub">Manage your team, duties and zones.</p></div></div>
<div class="seg tabs"><button type="button" class="on" data-tab="team"><svg class="i"><use href="#i-users"/></svg>Drivers</button><button type="button" data-tab="duty"><svg class="i"><use href="#i-truck"/></svg>Assign duty</button><button type="button" data-tab="zones"><svg class="i"><use href="#i-map"/></svg>Zones</button></div>
<section data-panel="team">
<form class="card row" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><label>Name<input name="name" required></label><label>Phone<input name="phone" type="tel"></label><button class="btn" name="action" value="add"><svg class="i"><use href="#i-plus"/></svg>Add driver</button></form>
<c:if test="${empty drivers}"><p class="card empty">No drivers yet. Add your first one above.</p></c:if>
<div class="cards scrollbox"><c:forEach var="d" items="${drivers}"><article class="card dcard">
  <div class="inline"><span class="avatar"><svg class="i"><use href="#i-users"/></svg></span><div class="grow"><h3><c:out value="${d.name}"/></h3><small><c:out value="${empty d.phone ? 'No phone' : d.phone}"/></small></div><span class="badge ${d.open > 0 ? 'warning' : ''}">${d.open > 0 ? 'On duty' : 'Free'}</span></div>
  <div class="cardbody"><p class="hint">${d.open} open: <c:out value="${empty d.duties ? 'none' : d.duties}"/></p>
  <details><summary>Manage</summary><form class="stack" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="id" value="${d.id}"><label>Name<input name="name" value="<c:out value='${d.name}'/>" required></label><label>Phone<input name="phone" value="<c:out value='${d.phone}'/>"></label>
    <div class="inline"><button class="btn sm" name="action" value="update">Save</button><button class="btn sm danger" name="action" value="delete" data-confirm="Delete this driver?">Delete</button></div></form></details></div></article></c:forEach></div>
</section>
<section data-panel="duty" hidden><c:choose><c:when test="${not empty drivers and not empty bins}"><form class="card row" method="post" action="${ctx}/app/pickups"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatch"><input type="hidden" name="next" value="/app/drivers">
  <label>Driver<select name="driver"><c:forEach var="d" items="${drivers}"><option><c:out value="${d.name}"/></option></c:forEach></select></label>
  <label>Bin<select name="bin"><c:forEach var="b" items="${bins}"><option value="${b.id}"><c:out value="${b.name}"/> (${b.fill}%)</option></c:forEach></select></label><button class="btn"><svg class="i"><use href="#i-truck"/></svg>Assign duty</button></form></c:when><c:otherwise><p class="card empty">You need at least one driver and one unassigned bin.</p></c:otherwise></c:choose></section>
<section data-panel="zones" hidden><form class="card row" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><label>New zone<input name="name" required></label><button class="btn" name="action" value="addZone"><svg class="i"><use href="#i-plus"/></svg>Add zone</button></form>
<div class="cards scrollbox"><c:forEach var="z" items="${zones}"><form class="card inline zcard" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="name" value="<c:out value='${z}'/>"><span class="avatar"><svg class="i"><use href="#i-map"/></svg></span><div class="grow"><h3><c:out value="${z}"/></h3><small>${empty zoneCounts[z] ? 0 : zoneCounts[z]} bins</small></div><button class="btn sm danger" name="action" value="delZone" data-confirm="Remove this zone?" ${empty zoneCounts[z] ? '' : 'disabled title="Zone has bins"'}>Remove</button></form></c:forEach></div></section>
<%@ include file="_bottom.jspf" %>
