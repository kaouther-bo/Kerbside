package com.kerbside.web;

import com.kerbside.model.Bin;
import com.kerbside.store.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/app/bin")
public class BinDetailServlet extends HttpServlet {
    private final BinDao bins = new BinDao(); private final PickupDao pickups = new PickupDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Bin b = bins.find(Web.intParam(req, "id", -1));
            if (b == null) { res.sendError(404); return; }
            req.setAttribute("bin", b);
            req.setAttribute("hasOpen", pickups.openBinIds().contains(b.getId()));
            req.setAttribute("pickups", pickups.list(b.getId(), 6));
        } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/views/bin.jsp").forward(req, res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int id = Web.intParam(req, "id", -1); String action = req.getParameter("action");
        try {
            if (bins.find(id) == null) { res.sendError(404); return; }
            switch (action == null ? "" : action) {
                case "reading": {
                    int fill = Web.intParam(req, "fill", -1);
                    if (fill < 0 || fill > 100) { Web.flash(req, "Enter a fill level between 0 and 100."); break; }
                    bins.addReading(id, fill, System.currentTimeMillis()); Web.flash(req, "Reading saved. The forecast is updated."); break;
                }
                case "update": {
                    try {
                        if (!com.kerbside.store.Lists.zones().contains(Web.clean(req.getParameter("zone"), 60))) { Web.flash(req, "Choose a zone from the list."); break; }
                        bins.update(id, Web.clean(req.getParameter("name"), 80), Web.clean(req.getParameter("zone"), 60), Web.clean(req.getParameter("type"), 30),
                                Double.parseDouble(req.getParameter("lat")), Double.parseDouble(req.getParameter("lng")), Web.intParam(req, "capacity", 240));
                        Web.flash(req, "Changes saved.");
                    } catch (NumberFormatException | NullPointerException e) { Web.flash(req, "Latitude and longitude must be numbers."); }
                    break;
                }
                case "delete": bins.delete(id); Web.flash(req, "Bin deleted with all its readings."); Web.go(req, res, "/app/bins"); return;
                default: break;
            }
        } catch (SQLException e) { throw new ServletException(e); }
        Web.go(req, res, "/app/bin?id=" + id);
    }
}
