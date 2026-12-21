package com.kerbside.store;

import com.kerbside.model.Bin;
import com.kerbside.service.*;
import java.sql.*;
import java.util.*;

public class BinDao {
    private static final String COLS = "id,name,zone,type,lat,lng,capacity_l,api_key";

    public List<Bin> all() throws SQLException {
        try (Connection c = Db.get()) {
            Map<Integer, Bin> m = new LinkedHashMap<>();
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT " + COLS + " FROM bins ORDER BY name COLLATE NOCASE")) {
                while (r.next()) { Bin b = map(r); m.put(b.getId(), b); }
            }
            attach(c, m, null);
            return new ArrayList<>(m.values());
        }
    }

    public Bin find(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM bins WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return null;
                Bin b = map(r); attach(c, Map.of(b.getId(), b), id); return b;
            }
        }
    }

    /** Loads the last 72 h of readings, learns each bin's rate, and records its latest reading. */
    private void attach(Connection c, Map<Integer, Bin> bins, Integer only) throws SQLException {
        Map<Integer, List<long[]>> pts = new HashMap<>();
        String sql = "SELECT bin_id,ts,fill FROM readings WHERE ts>=?" + (only != null ? " AND bin_id=?" : "") + " ORDER BY bin_id,ts";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, System.currentTimeMillis() - 72 * 3_600_000L);
            if (only != null) ps.setInt(2, only);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) pts.computeIfAbsent(r.getInt(1), k -> new ArrayList<>()).add(new long[]{r.getLong(2), r.getInt(3)});
            }
        }
        for (Bin b : bins.values()) {
            List<long[]> p = pts.get(b.getId());
            if (p != null && !p.isEmpty()) { long[] last = p.get(p.size() - 1); b.setReading((int) last[1], last[0], Forecast.rate(p)); continue; }
            try (PreparedStatement ps = c.prepareStatement("SELECT ts,fill FROM readings WHERE bin_id=? ORDER BY ts DESC LIMIT 1")) {
                ps.setInt(1, b.getId());
                try (ResultSet r = ps.executeQuery()) { if (r.next()) b.setReading(r.getInt(2), r.getLong(1), -1); }
            }
        }
    }

    public int create(String name, String zone, String type, double lat, double lng, int cap) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO bins(name,zone,type,lat,lng,capacity_l,api_key,created_at) VALUES(?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name); ps.setString(2, zone); ps.setString(3, type); ps.setDouble(4, lat); ps.setDouble(5, lng);
            ps.setInt(6, cap); ps.setString(7, Passwords.token(16)); ps.setLong(8, System.currentTimeMillis());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }
    public void update(int id, String name, String zone, String type, double lat, double lng, int cap) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("UPDATE bins SET name=?,zone=?,type=?,lat=?,lng=?,capacity_l=? WHERE id=?")) {
            ps.setString(1, name); ps.setString(2, zone); ps.setString(3, type); ps.setDouble(4, lat); ps.setDouble(5, lng); ps.setInt(6, cap); ps.setInt(7, id);
            ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM bins WHERE id=?")) { ps.setInt(1, id); ps.executeUpdate(); }
    }
    public void addReading(int binId, int fill, long ts) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("INSERT INTO readings(bin_id,fill,ts) VALUES(?,?,?)")) {
            ps.setInt(1, binId); ps.setInt(2, fill); ps.setLong(3, ts); ps.executeUpdate();
        }
    }
    public Integer idByApiKey(String key) throws SQLException {
        if (key == null || key.isEmpty()) return null;
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT id FROM bins WHERE api_key=?")) {
            ps.setString(1, key);
            try (ResultSet r = ps.executeQuery()) { return r.next() ? r.getInt(1) : null; }
        }
    }
    public List<long[]> history(int binId, int hours) throws SQLException {
        List<long[]> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT ts,fill FROM readings WHERE bin_id=? AND ts>=? ORDER BY ts")) {
            ps.setInt(1, binId); ps.setLong(2, System.currentTimeMillis() - hours * 3_600_000L);
            try (ResultSet r = ps.executeQuery()) { while (r.next()) out.add(new long[]{r.getLong(1), r.getInt(2)}); }
        }
        return out;
    }
    /** Average fill across all bins, bucketed per hour. Each row: {hourStartMs, avgFill}. */
    public List<double[]> hourlyAverage(int hours) throws SQLException {
        List<double[]> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "SELECT (ts/3600000)*3600000 AS h, AVG(fill) FROM readings WHERE ts>=? GROUP BY h ORDER BY h")) {
            ps.setLong(1, System.currentTimeMillis() - hours * 3_600_000L);
            try (ResultSet r = ps.executeQuery()) { while (r.next()) out.add(new double[]{r.getLong(1), r.getDouble(2)}); }
        }
        return out;
    }
    public long[] totals() throws SQLException {
        try (Connection c = Db.get(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT (SELECT COUNT(*) FROM bins),(SELECT COUNT(*) FROM readings),(SELECT COUNT(*) FROM pickups WHERE status='DONE')")) {
            r.next(); return new long[]{r.getLong(1), r.getLong(2), r.getLong(3)};
        }
    }
    private Bin map(ResultSet r) throws SQLException {
        return new Bin(r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getDouble(5), r.getDouble(6), r.getInt(7), r.getString(8));
    }
}
