<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Settings"/><c:set var="active" value="settings"/>
<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Settings</h1><p class="sub">Preferences are saved in this browser. Assistant settings apply to everyone.</p></div></div>
<form class="card stack" id="gemini" style="margin-bottom:16px" method="post" action="${ctx}/app/settings"><input type="hidden" name="_csrf" value="${csrf}">
  <div class="inline"><span class="avatar"><svg class="i"><use href="#i-bot"/></svg></span><div class="grow"><h2>Gemini API key</h2><small>Powers the AI assistant. This is where to add it.</small></div><span class="badge ${hasKey ? '' : 'warning'}">${hasKey ? 'Connected key' : 'No key yet'}</span></div>
  <ol class="howto"><li>Create a free key in <a href="https://aistudio.google.com/apikey" target="_blank" rel="noopener">Google AI Studio</a>.</li><li>Paste it below and select <b>Save key</b>.</li><li>Select <b>Test connection</b> to confirm it works.</li></ol>
  <c:if test="${hasKey}"><p class="hint">Current key: <code class="key"><c:out value="${masked}"/></code> <c:if test="${fromEnv}">(from the environment or the .env file, which overrides a saved key)</c:if></p></c:if>
  <c:choose><c:when test="${sessionScope.user.role == 'admin'}"><div class="fields"><label>API key<input type="password" name="key" autocomplete="new-password" placeholder="${hasKey ? 'Paste a new key to replace it' : 'AIza…'}"></label><label>Model<input name="model" value="<c:out value='${model}'/>"></label></div>
  <div class="inline wrap"><button class="btn" name="action" value="save"><svg class="i"><use href="#i-check"/></svg>Save key</button><button class="btn ghost" name="action" value="test"><svg class="i"><use href="#i-signal"/></svg>Test connection</button><button class="btn danger" name="action" value="remove" data-confirm="Remove the saved key?">Remove key</button></div></c:when><c:otherwise><p class="hint">Only an administrator can add or change the key.</p></c:otherwise></c:choose>
  <p class="hint">Stored encrypted (AES-256) with a master key kept outside the database, and never sent to the browser. For production, put GEMINI_API_KEY=your-key in the file .kerbside/.env in your user folder (next to kerbside.db), or set it as an environment variable. Questions and dashboard data are sent to Google Gemini.</p></form>
<div class="grid g2e">
<div class="card stack"><h2>Preferences</h2>
  <label>Theme<select data-pref="theme"><option value="light">Light</option><option value="dark">Dark</option></select></label>
  <label>Pickup records per page<select data-pref="pageSize"><option>10</option><option>25</option><option>50</option></select></label>
  <label>Default route fill threshold<select data-pref="routeMin"><option value="30">30%</option><option value="50">50%</option><option value="60" selected>60%</option><option value="75">75%</option><option value="85">85%</option></select></label></div>
<div class="card stack"><h2>Account</h2><label>Name<input readonly value="<c:out value='${sessionScope.user.name}'/>"></label><label>Email<input readonly value="<c:out value='${sessionScope.user.email}'/>"></label><label>Role<input readonly value="<c:out value='${sessionScope.user.role}'/>"></label></div>

</div>
<script>
document.querySelectorAll('[data-pref]').forEach(s => { const k = s.dataset.pref; try { s.value = localStorage.getItem(k) || s.value; } catch (e) { }
  s.onchange = () => { try { localStorage.setItem(k, s.value); } catch (e) { } if (k === 'theme') document.documentElement.dataset.theme = s.value; }; });
</script>
<%@ include file="_bottom.jspf" %>
