package com.kerbside.web;

import com.google.gson.Gson;
import jakarta.servlet.http.*;
import java.io.IOException;

final class Web {
    static final Gson GSON = new Gson();
    private Web() { }
    static int intParam(HttpServletRequest r, String n, int def) {
        try { return Integer.parseInt(r.getParameter(n)); } catch (NumberFormatException | NullPointerException e) { return def; }
    }
    static String clean(String s, int max) { s = s == null ? "" : s.trim(); return s.length() > max ? s.substring(0, max) : s; }
    static void flash(HttpServletRequest r, String msg) { r.getSession().setAttribute("flash", msg); }
    static void go(HttpServletRequest r, HttpServletResponse res, String path) throws IOException { res.sendRedirect(r.getContextPath() + path); }
    static void json(HttpServletResponse res, Object o) throws IOException {
        res.setContentType("application/json;charset=UTF-8"); res.setHeader("Cache-Control", "no-store"); res.getWriter().write(GSON.toJson(o));
    }
    /** Only allow redirects back into /app/ (no open redirects). */
    static String safeNext(String n, String def) { return n != null && n.startsWith("/app/") && !n.contains("//") && !n.contains("\\") ? n : def; }
}
