package com.kerbside.store;

import java.sql.*;
import java.util.*;

public class AnalyticsDao {
    private static long since(int days) { return System.currentTimeMillis() - days * 86_400_000L; }

    /** Completed pickups per calendar day: {"2026-12-18", 7} */
    public List<Object[]> collectionsPerDay(int days) throws SQLException {
        List<Object[]> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "SELECT date(done_at/1000,'unixepoch','localtime') d, COUNT(*) FROM pickups WHERE status='DONE' AND done_at>=? GROUP BY d ORDER BY d")) {
            ps.setLong(1, since(days));
            try (ResultSet r = ps.executeQuery()) { while (r.next()) out.add(new Object[]{r.getString(1), r.getInt(2)}); }
        }
        return out;
    }
    /** Average fill by hour of day: {hour, avgFill} */
    public List<double[]> hourlyPattern(int days) throws SQLException {
        List<double[]> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "SELECT CAST(strftime('%H', ts/1000,'unixepoch','localtime') AS INTEGER) h, AVG(fill) FROM readings WHERE ts>=? GROUP BY h ORDER BY h")) {
            ps.setLong(1, since(days));
            try (ResultSet r = ps.executeQuery()) { while (r.next()) out.add(new double[]{r.getInt(1), r.getDouble(2)}); }
        }
        return out;
    }
    public int countDone(int days) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM pickups WHERE status='DONE' AND done_at>=?")) {
            ps.setLong(1, since(days)); try (ResultSet r = ps.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
    /** Average minutes between assigning a pickup and collecting the bin. */
    public double avgResponseMinutes(int days) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT AVG(done_at-created_at)/60000.0 FROM pickups WHERE status='DONE' AND done_at>=?")) {
            ps.setLong(1, since(days)); try (ResultSet r = ps.executeQuery()) { r.next(); return r.getDouble(1); }
        }
    }
}
