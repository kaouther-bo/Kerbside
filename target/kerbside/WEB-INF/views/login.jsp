<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Sign in"/><c:set var="bodyClass" value="auth"/>
<%@ include file="_head.jspf" %>
<section class="auth-art"><a class="brand" href="${ctx}/"><span class="logo"><svg class="i"><use href="#i-leaf"/></svg></span>Kerbside</a>
  <h1>Collect when it's full, not when it's scheduled.</h1><p>Live fill levels, forecasts and a ranked pickup route for every bin you manage.</p>
  <img src="${ctx}/img/hero.svg" alt=""></section>
<section class="auth-form"><button class="iconbtn" id="theme" type="button" aria-label="Switch light or dark mode"><svg class="i"><use href="#i-moon"/></svg></button>
  <form method="post" action="${ctx}/login">
    <input type="hidden" name="_csrf" value="${csrf}">
    <div><h1>Welcome back</h1><p class="sub">Sign in to see which bins need collecting today.</p></div>
    <c:if test="${not empty error}"><div class="alert" role="alert"><c:out value="${error}"/></div></c:if>
    
    <label>Email<input name="email" type="email" value="${fn:escapeXml(email)}" autocomplete="email" required autofocus></label>
    <label>Password<input name="password" type="password" autocomplete="current-password"  required></label>
    <a href="${ctx}/forgot">Forgot password?</a>
    <button class="btn lg">Sign in</button>
    <p class="sub">New here? <a href="${ctx}/register">Create an account</a></p>
  </form>
</section>
<%@ include file="_foot.jspf" %>
