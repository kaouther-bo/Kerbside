<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Pickups"/><c:set var="active" value="pickups"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Pickups</h1><p class="sub">Assign a driver, then mark the bin collected. It resets to empty and its forecast starts again.</p></div><a class="btn ghost" href="${ctx}/app/export">Download CSV</a></div>
<c:if test="${not empty candidates}">
<form class="card inline" method="post" action="${ctx}/app/pickups" style="margin-bottom:16px;flex-wrap:wrap;align-items:flex-end">
  <input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatch">
  <label style="flex:2;min-width:220px">Bin<select name="bin" required><c:forEach var="b" items="${candidates}"><option value="${b.id}"><c:out value="${b.name}"/> (${b.hasData ? b.fill : 0}%)</option></c:forEach></select></label>
  <label style="flex:1;min-width:150px">Driver<select name="driver" aria-label="Driver" required><option value="">Choose driver</option><c:forEach var="n" items="${driverNames}"><option><c:out value="${n}"/></option></c:forEach></select></label>
  <label style="flex:2;min-width:180px">Note (optional)<input name="note" maxlength="200"></label>
  <button class="btn"><svg class="i"><use href="#i-truck"/></svg>Assign pickup</button></form></c:if>
<c:choose><c:when test="${empty pickups}">
  <div class="card empty"><img src="${ctx}/img/empty.svg" alt=""><h3>No pickups yet</h3><p>Assign a driver to a bin and it will show up here.</p></div>
</c:when><c:otherwise><div class="card">
  <div class="toolbar"><input type="search" placeholder="Search by bin or driver" aria-label="Search pickups" data-filter="#pickTable">
    <select aria-label="Filter by status" data-filter-status="#pickTable"><option value="">All</option><option value="open">In progress</option><option value="done">Collected</option></select></div>
  <div class="tablewrap"><table id="pickTable" data-paged><thead><tr><th>Bin</th><th>Driver</th><th>Assigned</th><th>Status</th><th></th></tr></thead><tbody>
  <c:forEach var="p" items="${pickups}"><tr data-status="${p.done ? 'done' : 'open'}">
    <td><a href="${ctx}/app/bin?id=${p.binId}"><b><c:out value="${p.binName}"/></b></a><small><c:out value="${p.zone}"/><c:if test="${not empty p.note}"> · <c:out value="${p.note}"/></c:if></small></td>
    <td><c:out value="${p.driver}"/></td><td>${p.created}</td>
    <td><span class="badge ${p.done ? '' : 'warning'}">${p.done ? 'Collected '.concat(p.completed) : 'In progress'}</span></td>
    <td><c:if test="${!p.done}"><form method="post" action="${ctx}/app/pickups"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="complete"><input type="hidden" name="id" value="${p.id}">
      <button class="btn sm"><svg class="i" style="width:16px;height:16px"><use href="#i-check"/></svg>Mark collected</button></form></c:if></td>
  </tr></c:forEach></tbody></table></div><div class="pager" data-pager="#pickTable"><button type="button" class="btn sm ghost">Previous</button><span aria-live="polite"></span><button type="button" class="btn sm ghost">Next</button></div></div></c:otherwise></c:choose>
<%@ include file="_bottom.jspf" %>
