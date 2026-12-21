package com.kerbside.web;

import com.kerbside.model.Bin;
import com.kerbside.service.RoutePlanner;
import com.kerbside.store.*;
import java.util.stream.Collectors;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/** JSON feeds for the map and charts (session-protected). */
@WebServlet("/app/api/*")
public class ApiServlet extends HttpServlet {
    private final BinDao bins = new BinDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String p = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            switch (p) {
                case "/bins": {
                    List<Map<String, Object>> out = new ArrayList<>();
                    for (Bin b : bins.all()) {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("id", b.getId()); m.put("name", b.getName()); m.put("zone", b.getZone()); m.put("type", b.getType());
                        m.put("lat", b.getLat()); m.put("lng", b.getLng()); m.put("fill", b.getFill()); m.put("status", b.getStatus());
                        m.put("statusLabel", b.getStatusLabel()); m.put("eta", b.getEta()); m.put("hasData", b.isHasData()); out.add(m);
                    }
                    Web.json(res, out); return;
                }
                case "/stats": {
                    List<Map<String, Object>> hourly = new ArrayList<>();
                    for (double[] h : bins.hourlyAverage(24)) hourly.add(Map.of("t", (long) h[0], "avg", Math.round(h[1] * 10) / 10.0));
                    Map<String, Integer> status = new LinkedHashMap<>();
                    for (String s : new String[]{"ok", "warning", "critical", "nodata"}) status.put(s, 0);
                    for (Bin b : bins.all()) status.merge(b.getStatus(), 1, Integer::sum);
                    Web.json(res, Map.of("hourly", hourly, "status", status)); return;
                }
                case "/history": {
                    int id = Web.intParam(req, "id", -1), hours = Math.min(Web.intParam(req, "hours", 24), 720);
                    Bin b = bins.find(id);
                    if (b == null) { res.sendError(404); return; }
                    List<Map<String, Object>> pts = new ArrayList<>();
                    for (long[] r : bins.history(id, hours)) pts.add(Map.of("x", r[0], "y", r[1]));
                    List<Map<String, Object>> fc = new ArrayList<>();
                    if (b.isHasData() && b.getRate() > 0 && b.getHoursToFull() > 0) {
                        long now = System.currentTimeMillis();
                        fc.add(Map.of("x", now, "y", b.getFill()));
                        fc.add(Map.of("x", now + (long) (b.getHoursToFull() * 3_600_000L), "y", 100));
                    }
                    Web.json(res, Map.of("points", pts, "forecast", fc)); return;
                }
                case "/route": {
                    int min = Math.max(30, Math.min(95, Web.intParam(req, "min", 60)));
                    Set<Integer> open = new PickupDao().openBinIds();
                    List<Bin> cand = bins.all().stream().filter(b -> b.isHasData() && b.getFill() >= min && !open.contains(b.getId()))
                            .sorted(Comparator.comparingDouble(Bin::getPriority).reversed()).collect(Collectors.toList());
                    double[] start = null;
                    try { start = new double[]{Double.parseDouble(req.getParameter("lat")), Double.parseDouble(req.getParameter("lng"))}; } catch (NumberFormatException | NullPointerException e) { }
                    if (start == null) start = cand.isEmpty() ? new double[]{0, 0} : new double[]{cand.get(0).getLat(), cand.get(0).getLng()};
                    List<Map<String, Object>> stops = new ArrayList<>(); double km = 0;
                    for (Map.Entry<Bin, Double> e : RoutePlanner.plan(cand, start[0], start[1]).entrySet()) {
                        Bin b = e.getKey(); km += e.getValue();
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("id", b.getId()); m.put("name", b.getName()); m.put("zone", b.getZone()); m.put("fill", b.getFill()); m.put("eta", b.getEta());
                        m.put("lat", b.getLat()); m.put("lng", b.getLng()); m.put("leg", Math.round(e.getValue() * 10) / 10.0); stops.add(m);
                    }
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("stops", stops); out.put("km", Math.round(km * 10) / 10.0); out.put("minutes", (int) Math.round(km / 25.0 * 60 + 4 * stops.size()));
                    Web.json(res, out); return;
                }
                case "/analytics": {
                    AnalyticsDao a = new AnalyticsDao(); List<Bin> all = bins.all();
                    Map<String, Double> zones = all.stream().filter(Bin::isHasData).collect(Collectors.groupingBy(Bin::getZone, TreeMap::new, Collectors.averagingInt(Bin::getFill)));
                    Map<String, Long> types = all.stream().collect(Collectors.groupingBy(Bin::getType, TreeMap::new, Collectors.counting()));
                    List<Map<String, Object>> fastest = all.stream().filter(b -> b.getRate() > 0).sorted(Comparator.comparingDouble(Bin::getRate).reversed()).limit(5)
                            .map(b -> { Map<String, Object> m = new LinkedHashMap<>(); m.put("id", b.getId()); m.put("name", b.getName()); m.put("zone", b.getZone());
                                        m.put("rate", Math.round(b.getRate() * 10) / 10.0); return m; }).collect(Collectors.toList());
                    List<Map<String, Object>> perDay = new ArrayList<>(); for (Object[] r : a.collectionsPerDay(14)) perDay.add(Map.of("d", r[0], "n", r[1]));
                    List<Map<String, Object>> hourly = new ArrayList<>(); for (double[] r : a.hourlyPattern(7)) hourly.add(Map.of("h", (int) r[0], "avg", Math.round(r[1] * 10) / 10.0));
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("zones", zones); out.put("types", types); out.put("fastest", fastest); out.put("perDay", perDay); out.put("hourly", hourly);
                    out.put("done30", a.countDone(30)); out.put("response", Math.round(a.avgResponseMinutes(30))); out.put("bins", all.size());
                    Web.json(res, out); return;
                }
                default: res.sendError(404);
            }
        } catch (SQLException e) { throw new ServletException(e); }
    }
}
