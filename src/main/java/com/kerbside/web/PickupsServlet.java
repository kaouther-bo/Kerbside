package com.kerbside.web;

import com.kerbside.model.Bin;
import com.kerbside.store.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/app/pickups")
public class PickupsServlet extends HttpServlet {
    private final PickupDao pickups = new PickupDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Set<Integer> open = pickups.openBinIds();
            req.setAttribute("pickups", pickups.list(null, 5000));
            req.setAttribute("candidates", new BinDao().all().stream().filter(b -> !open.contains(b.getId()))
                    .sorted(Comparator.comparingDouble(Bin::getPriority).reversed()).collect(Collectors.toList()));
        } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/views/pickups.jsp").forward(req, res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String next = Web.safeNext(req.getParameter("next"), "/app/pickups");
        try {
            String chosen = Web.clean(req.getParameter("driver"), 60);
            if (!"complete".equals(req.getParameter("action")) && !com.kerbside.store.Lists.drivers().contains(chosen)) {
                Web.flash(req, "Choose a driver from the list. Add drivers on the Drivers page."); Web.go(req, res, next); return;
            }
            if ("dispatch".equals(req.getParameter("action"))) {
                String driver = Web.clean(req.getParameter("driver"), 60);
                if (driver.isEmpty()) Web.flash(req, "Enter the driver's name.");
                else Web.flash(req, pickups.dispatch(Web.intParam(req, "bin", -1), driver, Web.clean(req.getParameter("note"), 200))
                        ? "Pickup assigned to " + driver + "." : "This bin already has an open pickup.");
            } else if ("dispatchAll".equals(req.getParameter("action"))) {
                String driver = Web.clean(req.getParameter("driver"), 60); int n = 0;
                if (driver.isEmpty()) Web.flash(req, "Enter the driver's name.");
                else {
                    for (String part : Web.clean(req.getParameter("ids"), 600).split(",")) {
                        try { if (pickups.dispatch(Integer.parseInt(part.trim()), driver, "Planned route")) n++; } catch (NumberFormatException ignored) { }
                    }
                    Web.flash(req, n + " pickups assigned to " + driver + ".");
                }
            } else if ("complete".equals(req.getParameter("action"))) {
                pickups.complete(Web.intParam(req, "id", -1)); Web.flash(req, "Marked as collected. The bin is reset to empty.");
            }
        } catch (SQLException e) { throw new ServletException(e); }
        Web.go(req, res, next);
    }
}
