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

@WebServlet("/app/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            PickupDao pd = new PickupDao();
            List<Bin> bins = new BinDao().all();
            Set<Integer> open = pd.openBinIds();
            req.setAttribute("openIds", open);
            req.setAttribute("total", bins.size());
            req.setAttribute("critical", bins.stream().filter(b -> b.getStatus().equals("critical")).count());
            req.setAttribute("avgFill", (int) Math.round(bins.stream().filter(Bin::isHasData).mapToInt(Bin::getFill).average().orElse(0)));
            req.setAttribute("open", pd.countOpen());
            req.setAttribute("weekDone", pd.countDoneSince(System.currentTimeMillis() - 7 * 86_400_000L));
            req.setAttribute("route", bins.stream().filter(b -> b.isHasData())
                    .sorted(Comparator.comparingDouble(Bin::getPriority).reversed()).limit(10).collect(Collectors.toList()));
            req.setAttribute("attention", bins.stream().filter(b -> !b.isHasData() || b.isStale()).limit(5).collect(Collectors.toList()));
        } catch (SQLException e) { throw new ServletException(e); }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, res);
    }
}
