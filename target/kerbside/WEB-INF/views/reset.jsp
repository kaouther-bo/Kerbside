<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reset password"/><c:set var="bodyClass" value="auth"/>
<%@ include file="_head.jspf" %>
<section class="auth-art"><a class="brand" href="${ctx}/">Kerbside</a><img src="${ctx}/img/truck.svg" alt=""></section>
<section class="auth-form"><form method="post" action="${ctx}/${empty param.token ? 'forgot' : 'reset'}"><input type="hidden" name="_csrf" value="${csrf}">
  <h1>Reset password</h1><c:if test="${not empty msg}"><div class="alert" role="status"><c:out value="${msg}"/></div></c:if>
  <c:choose><c:when test="${empty param.token}"><label>Email<input name="email" type="email" required></label></c:when>
  <c:otherwise><input type="hidden" name="token" value="<c:out value='${param.token}'/>"><label>New password<input name="password" type="password" minlength="8" required></label></c:otherwise></c:choose>
  <button class="btn lg">${empty param.token ? 'Get reset link' : 'Save password'}</button><a href="${ctx}/login">Back to sign in</a>
</form></section>
<%@ include file="_foot.jspf" %>
