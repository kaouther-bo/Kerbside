package com.kerbside.web;

import com.kerbside.store.BinDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Public landing page with live totals from the database. */
@WebServlet(urlPatterns = {""})
public class HomeServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try { req.setAttribute("totals", new BinDao().totals()); } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/views/landing.jsp").forward(req, res);
    }
}
