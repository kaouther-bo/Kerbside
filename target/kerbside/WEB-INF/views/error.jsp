<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Something went wrong"/><c:set var="bodyClass" value="auth"/>
<%@ include file="_head.jspf" %>
<section class="auth-art"><a class="brand" href="${ctx}/"><span class="logo"><svg class="i"><use href="#i-leaf"/></svg></span>Kerbside</a><img src="${ctx}/img/empty.svg" alt=""></section>
<section class="auth-form"><div style="max-width:380px;display:grid;gap:14px">
  <h1><c:choose><c:when test="${code == 404}">Page not found</c:when><c:when test="${code == 403}">Session expired</c:when><c:otherwise>Something went wrong</c:otherwise></c:choose></h1>
  <p class="sub"><c:choose><c:when test="${code == 404}">That page or bin doesn't exist. It may have been deleted.</c:when><c:when test="${code == 403}">Reload the page and try again.</c:when><c:otherwise>The error was logged. Go back and try again.</c:otherwise></c:choose></p>
  <a class="btn" href="${ctx}/app/dashboard">Back to dashboard</a></div></section>
<%@ include file="_foot.jspf" %>
