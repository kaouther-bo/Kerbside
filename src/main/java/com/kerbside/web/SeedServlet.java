package com.kerbside.web;

import com.kerbside.model.User;
import com.kerbside.store.SeedService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/app/seed")
public class SeedServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            if ("clear".equals(req.getParameter("action"))) {
                if (!"admin".equals(u.getRole())) { res.sendError(403, "Only the administrator can delete all data."); return; }
                SeedService.clear(); Web.flash(req, "All bins, readings and pickups were deleted."); Web.go(req, res, "/app/dashboard"); return;
            }
            double lat, lng;
            try { lat = Double.parseDouble(req.getParameter("lat")); lng = Double.parseDouble(req.getParameter("lng")); if (!com.kerbside.service.Algeria.contains(lat, lng)) throw new NumberFormatException(); }
            catch (NumberFormatException | NullPointerException e) { lat = 36.7538; lng = 3.0588; }     // fallback when the browser gives no location
            Web.flash(req, SeedService.load(lat, lng) ? "Sample data loaded: 12 bins with 10 days of readings and pickups."
                    : "Sample data can only be loaded into an empty workspace.");
            Web.go(req, res, "/app/dashboard");
        } catch (SQLException e) { throw new ServletException(e); }
    }
}
