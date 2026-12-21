package com.kerbside.web;

import com.kerbside.service.Passwords;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** Every browser form carries a per-session token (_csrf); POSTs without it are rejected. */
@WebFilter({"/login", "/register", "/logout", "/forgot", "/reset", "/app/*"})
public class CsrfFilter implements Filter {
    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) rq;
        r.setCharacterEncoding("UTF-8");
        HttpSession s = r.getSession(true);
        String t = (String) s.getAttribute("csrf");
        if (t == null) { t = Passwords.token(24); s.setAttribute("csrf", t); }
        if ("POST".equals(r.getMethod())) {
            String p = r.getParameter("_csrf");
            if (p == null || !MessageDigest.isEqual(p.getBytes(StandardCharsets.UTF_8), t.getBytes(StandardCharsets.UTF_8))) {
                ((HttpServletResponse) rs).sendError(403, "Your session expired. Reload the page and try again."); return;
            }
        }
        chain.doFilter(rq, rs);
    }
}
