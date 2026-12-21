package com.kerbside.store;

import com.kerbside.service.Passwords;
import java.sql.*;
import java.util.*;

/** Fills an empty workspace with 12 bins and 10 days of realistic readings and pickups, placed around a given point. */
public final class SeedService {
    private static final String[][] SPOTS = {
        {"Central Market", "Centre", "General"}, {"Railway Station", "Transport", "Recycling"}, {"City Park Gate", "Parks", "Organic"},
        {"Riverside Walk", "Parks", "General"}, {"Old Town Square", "Old Town", "Glass"}, {"Harbour Road", "Leisure", "General"},
        {"University Campus", "Education", "Paper"}, {"Hospital Entrance", "Medical", "Hazardous"}, {"Shopping Mall", "Centre", "Recycling"},
        {"Sports Stadium", "Leisure", "General"}, {"Bus Terminal", "Transport", "Paper"}, {"Library Square", "Education", "Glass"}};
    private static final String[] DRIVERS = {"Amira", "Karim", "Yacine", "Lina", "Samir"};
    private SeedService() { }

    /** @return false when the workspace already has bins */
    public static boolean load(double lat, double lng) throws SQLException {
        try (Connection c = Db.get()) {
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM bins")) { r.next(); if (r.getInt(1) > 0) return false; }
            c.setAutoCommit(false);
            try { run(c, lat, lng); c.commit(); } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
            return true;
        }
    }

    public static void clear() throws SQLException {
        try (Connection c = Db.get(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM pickups"); s.executeUpdate("DELETE FROM readings"); s.executeUpdate("DELETE FROM bins");
        }
    }

    private static void run(Connection c, double lat, double lng) throws SQLException {
        Random rnd = new Random();
        long now = System.currentTimeMillis();
        double cosLat = Math.max(0.2, Math.cos(Math.toRadians(lat)));
        Map<Integer, Integer> finals = new LinkedHashMap<>();
        try (PreparedStatement pb = c.prepareStatement("INSERT INTO bins(name,zone,type,lat,lng,capacity_l,api_key,created_at) VALUES(?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
             PreparedStatement pr = c.prepareStatement("INSERT INTO readings(bin_id,fill,ts) VALUES(?,?,?)");
             PreparedStatement pp = c.prepareStatement("INSERT INTO pickups(bin_id,driver,note,status,created_at,done_at) VALUES(?,?,?,?,?,?)")) {
            for (String[] spot : SPOTS) {
                pb.setString(1, spot[0]); pb.setString(2, spot[1]); pb.setString(3, spot[2]);
                pb.setDouble(4, lat + (rnd.nextDouble() - .5) * 0.03); pb.setDouble(5, lng + (rnd.nextDouble() - .5) * 0.03 / cosLat);
                pb.setInt(6, new int[]{120, 240, 360, 660, 1100}[rnd.nextInt(5)]); pb.setString(7, Passwords.token(16)); pb.setLong(8, now - 10 * 86_400_000L);
                pb.executeUpdate();
                int id; try (ResultSet k = pb.getGeneratedKeys()) { k.next(); id = k.getInt(1); }

                double rate = 0.5 + rnd.nextDouble() * 3.0, level = rnd.nextInt(40);       // % per hour
                int collectAt = 85 + rnd.nextInt(14);
                long t = now - 10 * 86_400_000L;
                while (true) {
                    long step = (30 + rnd.nextInt(31)) * 60_000L; t += step;
                    if (t >= now - 120_000L) break;
                    level += rate * (step / 3_600_000.0) * (0.8 + rnd.nextDouble() * 0.4);
                    reading(pr, id, clamp(level + rnd.nextInt(3) - 1), t);
                    if (level >= collectAt) {
                        long created = t + (5 + rnd.nextInt(40)) * 60_000L, done = created + (15 + rnd.nextInt(60)) * 60_000L;
                        if (done < now - 120_000L) {
                            pickup(pp, id, DRIVERS[rnd.nextInt(DRIVERS.length)], "DONE", created, done);
                            reading(pr, id, 0, done); level = 0; t = done;
                        }
                    }
                }
                reading(pr, id, clamp(level), now - 120_000L);
                finals.put(id, clamp(level));
            }
            int opened = 0;                                              // two pickups already on the road
            for (Map.Entry<Integer, Integer> e : finals.entrySet()) {
                if (opened < 2 && e.getValue() >= 75) { pickup(pp, e.getKey(), DRIVERS[rnd.nextInt(DRIVERS.length)], "OPEN", now - 25 * 60_000L, 0); opened++; }
            }
        }
    }
    private static int clamp(double v) { return (int) Math.max(0, Math.min(100, Math.round(v))); }
    private static void reading(PreparedStatement ps, int bin, int fill, long ts) throws SQLException { ps.setInt(1, bin); ps.setInt(2, fill); ps.setLong(3, ts); ps.executeUpdate(); }
    private static void pickup(PreparedStatement ps, int bin, String driver, String status, long created, long done) throws SQLException {
        ps.setInt(1, bin); ps.setString(2, driver); ps.setNull(3, Types.VARCHAR); ps.setString(4, status); ps.setLong(5, created);
        if (done > 0) ps.setLong(6, done); else ps.setNull(6, Types.INTEGER);
        ps.executeUpdate();
    }
}
