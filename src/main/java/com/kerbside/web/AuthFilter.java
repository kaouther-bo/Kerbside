package com.kerbside.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter("/app/*")
public class AuthFilter implements Filter {
    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = r.getSession(false);
        if (s != null && s.getAttribute("user") != null) { res.setHeader("Cache-Control", "no-store"); 
            try { rq.setAttribute("zones", com.kerbside.store.Lists.zones()); try { rq.setAttribute("aiReady", !Gemini.key().isEmpty()); } catch (Exception e) { }
                rq.setAttribute("driverNames", com.kerbside.store.Lists.drivers()); }
            catch (java.sql.SQLException e) { throw new ServletException(e); }
            chain.doFilter(rq, rs); return; }
        if (r.getRequestURI().contains("/app/api/")) res.sendError(401); else res.sendRedirect(r.getContextPath() + "/login");
    }
}
