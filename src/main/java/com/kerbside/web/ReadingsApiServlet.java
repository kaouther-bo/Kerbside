package com.kerbside.web;

import com.google.gson.*;
import com.kerbside.store.BinDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Public ingestion endpoint for sensors. Authenticated by the bin's own API key.
 *   curl -X POST -H "X-API-Key: KEY" -H "Content-Type: application/json" -d '{"fill":72}' http://host/kerbside/api/readings
 */
@WebServlet("/api/readings")
public class ReadingsApiServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String key = req.getHeader("X-API-Key"); int fill;
        try {
            String ct = req.getContentType();
            if (ct != null && ct.contains("json")) {
                JsonObject o = JsonParser.parseReader(req.getReader()).getAsJsonObject();
                fill = o.get("fill").getAsInt();
                if (key == null && o.has("key")) key = o.get("key").getAsString();
            } else {
                fill = Integer.parseInt(req.getParameter("fill"));
                if (key == null) key = req.getParameter("key");
            }
            if (fill < 0 || fill > 100) throw new IllegalArgumentException();
        } catch (RuntimeException e) {
            res.setStatus(400); Web.json(res, Map.of("ok", false, "error", "Send fill as a whole number from 0 to 100.")); return;
        }
        try {
            BinDao dao = new BinDao(); Integer id = dao.idByApiKey(key);
            if (id == null) { res.setStatus(401); Web.json(res, Map.of("ok", false, "error", "Unknown API key.")); return; }
            dao.addReading(id, fill, System.currentTimeMillis());
            Web.json(res, Map.of("ok", true, "binId", id, "fill", fill));
        } catch (SQLException e) { throw new ServletException(e); }
    }
}
