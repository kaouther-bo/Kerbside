<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Create account"/><c:set var="bodyClass" value="auth"/>
<%@ include file="_head.jspf" %>
<section class="auth-art"><a class="brand" href="${ctx}/"><span class="logo"><svg class="i"><use href="#i-leaf"/></svg></span>Kerbside</a>
  <h1>Collect when it's full, not when it's scheduled.</h1><p>Live fill levels, forecasts and a ranked pickup route for every bin you manage.</p>
  <img src="${ctx}/img/hero.svg" alt=""></section>
<section class="auth-form"><button class="iconbtn" id="theme" type="button" aria-label="Switch light or dark mode"><svg class="i"><use href="#i-moon"/></svg></button>
  <form method="post" action="${ctx}/register">
    <input type="hidden" name="_csrf" value="${csrf}">
    <div><h1>Create your workspace</h1><p class="sub">The first account becomes the administrator.</p></div>
    <c:if test="${not empty error}"><div class="alert" role="alert"><c:out value="${error}"/></div></c:if>
    <label>Full name<input name="name" value="${fn:escapeXml(name)}" autocomplete="name" required autofocus></label>
    <label>Email<input name="email" type="email" value="${fn:escapeXml(email)}" autocomplete="email" required ></label>
    <label>Password<input name="password" type="password" autocomplete="new-password" minlength="8" required></label>
    <button class="btn lg">Create account</button>
    <p class="sub">Already registered? <a href="${ctx}/login">Sign in</a></p>
  </form>
</section>
<%@ include file="_foot.jspf" %>
