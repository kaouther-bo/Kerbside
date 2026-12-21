package com.kerbside.web;

import com.kerbside.store.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/app/bins")
public class BinsServlet extends HttpServlet {
    private final BinDao bins = new BinDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try { req.setAttribute("bins", bins.all()); req.setAttribute("open", new PickupDao().openBinIds()); } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/views/bins.jsp").forward(req, res);
    }

    /** Creates a bin (the form lives on the map page, where the location is picked). */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String name = Web.clean(req.getParameter("name"), 80), zone = Web.clean(req.getParameter("zone"), 60), type = Web.clean(req.getParameter("type"), 30);
            double lat = Double.parseDouble(req.getParameter("lat")), lng = Double.parseDouble(req.getParameter("lng"));
            int cap = Web.intParam(req, "capacity", 240);
            if (name.isEmpty() || !com.kerbside.store.Lists.zones().contains(zone) || !com.kerbside.service.Algeria.contains(lat, lng) || cap < 20 || cap > 20000) throw new NumberFormatException();
            int id = bins.create(name, zone, type, lat, lng, cap);
            Web.flash(req, "Bin added. Send readings from a sensor, or record one by hand.");
            Web.go(req, res, "/app/bin?id=" + id);
        } catch (NumberFormatException | NullPointerException e) {
            Web.flash(req, "The bin was not saved. Enter a name, a zone and a location in Algeria picked on the map.");
            Web.go(req, res, "/app/map");
        } catch (SQLException e) { throw new ServletException(e); }
    }
}
