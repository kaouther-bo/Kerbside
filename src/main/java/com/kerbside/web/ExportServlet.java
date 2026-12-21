package com.kerbside.web;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import com.kerbside.model.Pickup;
import com.kerbside.store.PickupDao;

@WebServlet("/app/export")
public class ExportServlet extends HttpServlet {
    private static String cell(String v) { v = v == null ? "" : v; if (v.matches("(?s)^[=+@-].*")) v = "'" + v; return "\"" + v.replace("\"", "\"\"") + "\""; }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/csv;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=pickups.csv");
        PrintWriter w = res.getWriter(); w.println("Bin,Zone,Driver,Status");
        try { for (Pickup p : new PickupDao().list(null, 10000)) w.println(cell(p.getBinName()) + "," + cell(p.getZone()) + "," + cell(p.getDriver()) + "," + (p.isDone() ? "Collected" : "In progress")); }
        catch (SQLException e) { throw new IOException(e); }
    }
}
