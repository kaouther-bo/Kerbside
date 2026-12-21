package com.kerbside.web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.kerbside.service.Passwords;
import com.kerbside.store.UserDao;

/** No mail server is configured, so the reset link is written to the Tomcat log. */
@WebServlet({"/forgot", "/reset"})
public class ResetServlet extends HttpServlet {
    private record Ticket(String email, long expires) { }
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    private void show(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        q.getRequestDispatcher("/WEB-INF/views/reset.jsp").forward(q, s);
    }
    @Override protected void doGet(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException { show(q, s); }

    @Override protected void doPost(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        if (q.getServletPath().equals("/forgot")) {
            String email = Web.clean(q.getParameter("email"), 120), t = Passwords.token(24);
            tickets.put(t, new Ticket(email, System.currentTimeMillis() + 900_000));
            log("Password reset for " + email + ": " + q.getContextPath() + "/reset?token=" + t);
            q.setAttribute("msg", "A reset link valid for 15 minutes was written to the server log. Ask your administrator for it.");
        } else {
            String t = Web.clean(q.getParameter("token"), 80), pw = Objects.toString(q.getParameter("password"), "");
            Ticket k = tickets.get(t);
            if (pw.length() < 8) q.setAttribute("msg", "Use at least 8 characters.");
            else if (k == null || k.expires() < System.currentTimeMillis()) q.setAttribute("msg", "This link has expired. Request a new one.");
            else try {
                tickets.remove(t); new UserDao().setPassword(k.email(), pw);
                Web.flash(q, "Password changed. Sign in with the new one."); Web.go(q, s, "/login"); return;
            } catch (SQLException e) { throw new ServletException(e); }
        }
        show(q, s);
    }
}
