package com.kerbside.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Pages whose data is loaded client-side from /app/api/*. */
@WebServlet({"/app/map", "/app/route", "/app/analytics"})
public class PageServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + req.getServletPath().substring(5) + ".jsp").forward(req, res);
    }
}
