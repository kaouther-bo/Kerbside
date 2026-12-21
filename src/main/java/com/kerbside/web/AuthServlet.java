package com.kerbside.web;

import com.kerbside.model.User;
import com.kerbside.store.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private final UserDao users = new UserDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/logout") || req.getSession().getAttribute("user") != null) { Web.go(req, res, path.equals("/logout") ? "/login" : "/app/dashboard"); return; }
        req.getRequestDispatcher("/WEB-INF/views/" + (path.equals("/login") ? "login" : "register") + ".jsp").forward(req, res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        String email = Web.clean(req.getParameter("email"), 120), pw = req.getParameter("password") == null ? "" : req.getParameter("password");
        try {
            if (path.equals("/logout")) { HttpSession s = req.getSession(false); if (s != null) s.invalidate(); Web.go(req, res, "/login"); return; }
            User u;
            if (path.equals("/register")) {
                String name = Web.clean(req.getParameter("name"), 80);
                if (name.isEmpty() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { fail(req, res, "Enter your name and a valid email address."); return; }
                if (pw.length() < 8) { fail(req, res, "Use a password with at least 8 characters."); return; }
                u = users.create(name, email, pw);
                if (u == null) { fail(req, res, "An account with this email already exists. Sign in instead."); return; }
            } else {
                u = users.authenticate(email, pw);
                if (u == null) { fail(req, res, "Email or password is incorrect. Check them and try again."); return; }
            }
            req.changeSessionId();
            req.getSession().setAttribute("user", u);
            Web.flash(req, "Welcome, " + u.getName() + ".");
            Web.go(req, res, "/app/dashboard");
        } catch (SQLException e) { throw new ServletException(e); }
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, String msg) throws ServletException, IOException {
        req.setAttribute("error", msg); req.setAttribute("email", req.getParameter("email")); req.setAttribute("name", req.getParameter("name"));
        doGet(req, res);
    }
}
