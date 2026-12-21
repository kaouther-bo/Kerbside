package com.kerbside.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/error")
public class ErrorServlet extends HttpServlet {
    @Override protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Object code = req.getAttribute("jakarta.servlet.error.status_code");
        req.setAttribute("code", code == null ? 500 : code);
        res.setStatus(code instanceof Integer ? (Integer) code : 500);
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
    }
}
