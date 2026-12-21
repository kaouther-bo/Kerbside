package com.kerbside.web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import com.kerbside.store.*;

@WebServlet("/app/drivers")
public class DriverServlet extends HttpServlet {
    private List<Map<String, Object>> rows(Connection c) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT d.id,d.name,d.phone,COUNT(p.id),GROUP_CONCAT(b.name, ', ') FROM drivers d LEFT JOIN pickups p ON p.driver=d.name AND p.status='OPEN' LEFT JOIN bins b ON b.id=p.bin_id GROUP BY d.id ORDER BY d.name")) {
            while (r.next()) out.add(Map.of("id", r.getInt(1), "name", r.getString(2), "phone", Objects.toString(r.getString(3), ""), "open", r.getInt(4), "duties", Objects.toString(r.getString(5), "")));
        }
        return out;
    }
    @Override protected void doGet(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        try (Connection c = Db.get()) {
            List<Map<String, Object>> d = rows(c);
            if (q.getParameter("json") != null) { Web.json(s, d.stream().map(m -> m.get("name")).toList()); return; }
            Set<Integer> open = new PickupDao().openBinIds();
            q.setAttribute("drivers", d);
            Map<String, Long> zc = new HashMap<>(); for (var b : new BinDao().all()) zc.merge(b.getZone(), 1L, Long::sum);
            q.setAttribute("zoneCounts", zc);
            q.setAttribute("bins", new BinDao().all().stream().filter(b -> !open.contains(b.getId())).toList());
        } catch (SQLException e) { throw new ServletException(e); }
        q.getRequestDispatcher("/WEB-INF/views/drivers.jsp").forward(q, s);
    }
    private void run(Connection c, String sql, Object... a) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) { for (int i = 0; i < a.length; i++) p.setObject(i + 1, a[i]); p.executeUpdate(); }
    }
    @Override protected void doPost(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        String act = Objects.toString(q.getParameter("action"), ""), name = Web.clean(q.getParameter("name"), 60), phone = Web.clean(q.getParameter("phone"), 30);
        int id = Web.intParam(q, "id", -1);
        try (Connection c = Db.get()) {
            if (act.equals("addZone")) { if (!name.isEmpty()) run(c, "INSERT OR IGNORE INTO zones VALUES(?)", name); }
            else if (act.equals("delZone")) { run(c, "DELETE FROM zones WHERE name=? AND NOT EXISTS(SELECT 1 FROM bins WHERE zone=?)", name, name); Web.flash(q, "Zones still used by bins are kept."); }
            else if (act.equals("delete")) {
                if (rows(c).stream().anyMatch(m -> m.get("id").equals(id) && (int) m.get("open") > 0)) Web.flash(q, "Finish this driver's open pickups first.");
                else { run(c, "DELETE FROM drivers WHERE id=?", id); Web.flash(q, "Driver deleted."); }
            } else if (name.isEmpty()) Web.flash(q, "Enter the driver's name.");
            else if (act.equals("update")) {
                c.setAutoCommit(false);
                run(c, "UPDATE pickups SET driver=? WHERE driver=(SELECT name FROM drivers WHERE id=?)", name, id);
                run(c, "UPDATE drivers SET name=?,phone=? WHERE id=?", name, phone, id);
                c.commit(); Web.flash(q, "Driver saved.");
            } else { run(c, "INSERT INTO drivers(name,phone) VALUES(?,?)", name, phone); Web.flash(q, "Driver added."); }
        } catch (SQLException e) {
            if (!e.getMessage().contains("UNIQUE")) throw new ServletException(e);
            Web.flash(q, "A driver with this name already exists.");
        }
        Web.go(q, s, "/app/drivers");
    }
}
