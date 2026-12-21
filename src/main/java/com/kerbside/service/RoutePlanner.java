package com.kerbside.service;

import com.kerbside.model.Bin;
import java.util.*;

/** Orders stops with the nearest-neighbour heuristic using straight-line (haversine) distances. */
public final class RoutePlanner {
    private RoutePlanner() { }

    public static double km(double la1, double lo1, double la2, double lo2) {
        double dLa = Math.toRadians(la2 - la1), dLo = Math.toRadians(lo2 - lo1);
        double a = Math.sin(dLa / 2) * Math.sin(dLa / 2) + Math.cos(Math.toRadians(la1)) * Math.cos(Math.toRadians(la2)) * Math.sin(dLo / 2) * Math.sin(dLo / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** @return stops in visiting order, each with the distance (km) from the previous point */
    public static Map<Bin, Double> plan(List<Bin> stops, double startLat, double startLng) {
        Map<Bin, Double> out = new LinkedHashMap<>();
        List<Bin> left = new ArrayList<>(stops);
        double la = startLat, lo = startLng;
        while (!left.isEmpty()) {
            Bin best = null; double bd = Double.MAX_VALUE;
            for (Bin b : left) { double d = km(la, lo, b.getLat(), b.getLng()); if (d < bd) { bd = d; best = b; } }
            out.put(best, bd); left.remove(best); la = best.getLat(); lo = best.getLng();
        }
        return out;
    }
}
