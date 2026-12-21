package com.kerbside.service;

import java.util.List;

/** Learns a bin's fill rate (% per hour) from its own readings using least-squares regression. */
public final class Forecast {
    private Forecast() { }

    /** @param pts readings in ascending time order, each {timestampMs, fillPercent}
     *  @return rate in %/hour (never negative), or -1 when there is not enough data yet */
    public static double rate(List<long[]> pts) {
        int start = 0;                                    // ignore everything before the last collection (a drop of 15+ points)
        for (int i = 1; i < pts.size(); i++) if (pts.get(i - 1)[1] - pts.get(i)[1] >= 15) start = i;
        List<long[]> p = pts.subList(start, pts.size());
        if (p.size() < 2) return -1;
        double spanH = (p.get(p.size() - 1)[0] - p.get(0)[0]) / 3_600_000.0;
        if (spanH < 0.1) return -1;
        double t0 = p.get(0)[0], sx = 0, sy = 0, sxx = 0, sxy = 0;
        int n = p.size();
        for (long[] q : p) { double x = (q[0] - t0) / 3_600_000.0, y = q[1]; sx += x; sy += y; sxx += x * x; sxy += x * y; }
        double d = n * sxx - sx * sx;
        if (Math.abs(d) < 1e-9) return -1;
        return Math.max(0, (n * sxy - sx * sy) / d);
    }
}
