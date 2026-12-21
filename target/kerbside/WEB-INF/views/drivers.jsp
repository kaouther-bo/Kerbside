<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Drivers"/><c:set var="active" value="drivers"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Drivers</h1><p class="sub">Manage your team and give each driver their duties.</p></div><img src="${ctx}/img/truck.svg" alt="" width="180"></div>
<form class="card inline" method="post" action="${ctx}/app/drivers" style="margin-bottom:16px;flex-wrap:wrap"><input type="hidden" name="_csrf" value="${csrf}">
  <input name="name" placeholder="Name" aria-label="Name" required><input name="phone" placeholder="Phone" aria-label="Phone"><button class="btn" name="action" value="add">Add driver</button></form>
<c:if test="${not empty drivers and not empty bins}"><form class="card inline" method="post" action="${ctx}/app/pickups" style="margin-bottom:16px;flex-wrap:wrap"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="dispatch"><input type="hidden" name="next" value="/app/drivers">
  <select name="driver" aria-label="Driver"><c:forEach var="d" items="${drivers}"><option><c:out value="${d.name}"/></option></c:forEach></select>
  <select name="bin" aria-label="Bin"><c:forEach var="b" items="${bins}"><option value="${b.id}"><c:out value="${b.name}"/> (${b.fill}%)</option></c:forEach></select><button class="btn">Assign duty</button></form></c:if>
<div class="card" style="margin-bottom:16px"><h2>Zones</h2><form class="inline" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><input name="name" placeholder="New zone" aria-label="New zone" required><button class="btn sm" name="action" value="addZone">Add zone</button></form>
<c:forEach var="z" items="${zones}"><form class="inline" style="display:inline-flex;margin:8px 8px 0 0" method="post" action="${ctx}/app/drivers"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="name" value="<c:out value='${z}'/>"><button class="btn sm ghost" name="action" value="delZone" title="Remove zone"><c:out value="${z}"/> &times;</button></form></c:forEach></div>
<div class="card"><c:if test="${empty drivers}"><p class="empty">No drivers yet. Add your first one above.</p></c:if>
<c:forEach var="d" items="${drivers}"><div style="padding:12px 0;border-top:1px solid var(--line)">
  <form class="inline" method="post" action="${ctx}/app/drivers" style="flex-wrap:wrap"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="id" value="${d.id}">
    <input name="name" aria-label="Name" value="<c:out value='${d.name}'/>" required><input name="phone" aria-label="Phone" value="<c:out value='${d.phone}'/>">
    <button class="btn sm" name="action" value="update">Save</button><button class="btn sm danger" name="action" value="delete">Delete</button></form>
  <small>${d.open} open: <c:out value="${empty d.duties ? 'free' : d.duties}"/></small></div></c:forEach></div>
<%@ include file="_bottom.jspf" %>
