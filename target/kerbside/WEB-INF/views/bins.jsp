<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Bins"/><c:set var="active" value="bins"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Bins</h1><p class="sub">${bins.size()} bins. Fill levels are forecast from each bin's latest reading.</p></div>
  <a class="btn" href="${ctx}/app/map"><svg class="i"><use href="#i-plus"/></svg>Add a bin</a></div>
<c:choose><c:when test="${empty bins}">
  <div class="card empty"><img src="${ctx}/img/empty.svg" alt=""><h3>No bins yet</h3><p>Bins you add on the map will be listed here.</p><a class="btn" href="${ctx}/app/map">Open the map</a></div>
</c:when><c:otherwise>
<div class="card">
  <div class="toolbar"><input type="search" placeholder="Search by name, zone or type" aria-label="Search bins" data-filter="#binTable">
    <select aria-label="Filter by status" data-filter-status="#binTable"><option value="">All statuses</option><option value="critical">Collect now</option><option value="warning">Filling up</option><option value="ok">Healthy</option><option value="nodata">No data</option></select></div>
  <div class="tablewrap"><table id="binTable"><thead><tr><th>Bin</th><th>Fill</th><th>Full in</th><th>Last reading</th><th>Status</th><th></th></tr></thead><tbody>
  <c:forEach var="b" items="${bins}"><tr data-status="${b.status}">
    <td><a href="${ctx}/app/bin?id=${b.id}"><b><c:out value="${b.name}"/></b></a><small><svg class="i" style="width:14px;height:14px;vertical-align:-2px"><use href="#i-t-${b.type}"/></svg> <c:out value="${b.zone}"/> · <c:out value="${b.type}"/></small></td>
    <td style="min-width:140px"><div class="meter ${b.status}"><i data-w="${b.fill}"></i></div><small><c:choose><c:when test="${b.hasData}">${b.fill}%</c:when><c:otherwise>–</c:otherwise></c:choose></small></td>
    <td>${b.eta}</td><td>${b.lastSeen}</td><td><span class="badge ${b.status}">${b.statusLabel}</span></td>
    <td><c:if test="${open.contains(b.id)}"><span class="badge">Pickup assigned</span></c:if></td>
  </tr></c:forEach></tbody></table></div>
</div></c:otherwise></c:choose>
<c:if test="${sessionScope.user.role == 'admin' and not empty bins}"><div class="card" style="margin-top:16px"><h2>Workspace data</h2><p class="sub">Start over with an empty workspace.</p>
  <form method="post" action="${ctx}/app/seed" data-confirm="Delete ALL bins, readings and pickups? This can't be undone." style="margin-top:12px"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="clear"><button class="btn danger">Delete all data</button></form></div></c:if>
<%@ include file="_bottom.jspf" %>
