package com.kerbside.web;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import com.kerbside.model.*;
import com.kerbside.store.*;

/** Keyword-based assistant that answers from the live database. */
@WebServlet("/app/chat")
public class AssistantServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String q = Web.clean(req.getParameter("q"), 200).toLowerCase();
        try {
            List<Bin> bins = new ArrayList<>(new BinDao().all());
            bins.sort(Comparator.comparingDouble(Bin::getPriority).reversed());
            Web.json(res, Map.of("answer", answer(q, bins)));
        } catch (SQLException e) { throw new IOException(e); }
    }
    private String lines(List<Bin> list) {
        if (list.isEmpty()) return "No bins found.";
        StringBuilder s = new StringBuilder();
        list.stream().limit(5).forEach(b -> s.append(b.getName()).append(": ").append(b.getFill()).append("%, ").append(b.getStatusLabel()).append('\n'));
        return s.toString().trim();
    }
    private String answer(String q, List<Bin> bins) throws SQLException {
        for (Bin b : bins) if (q.contains(b.getName().toLowerCase())) return lines(List.of(b)) + "\nFull in: " + b.getEta();
        for (String z : Lists.zones()) if (q.contains(z.toLowerCase())) return lines(bins.stream().filter(b -> b.getZone().equalsIgnoreCase(z)).toList());
        if (q.contains("driver")) {
            Set<String> busy = new HashSet<>();
            for (Pickup p : new PickupDao().list(null, 500)) if (!p.isDone()) busy.add(p.getDriver());
            return "Free drivers: " + String.join(", ", Lists.drivers().stream().filter(d -> !busy.contains(d)).toList());
        }
        if (q.contains("pickup")) return new PickupDao().countOpen() + " pickups are in progress.";
        if (q.contains("first") || q.contains("urgent") || q.contains("priority") || q.contains("full")) return "Collect these first:\n" + lines(bins);
        return "I can answer about urgent bins, free drivers, open pickups, or a zone or bin by name.";
    }
}
