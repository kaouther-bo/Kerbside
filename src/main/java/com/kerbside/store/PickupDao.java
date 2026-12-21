package com.kerbside.store;

import com.kerbside.model.Pickup;
import java.sql.*;
import java.util.*;

public class PickupDao {
    private static final String SEL = "SELECT p.id,p.bin_id,b.name,b.zone,p.driver,p.note,p.status,p.created_at,COALESCE(p.done_at,0) FROM pickups p JOIN bins b ON b.id=p.bin_id ";

    public List<Pickup> list(Integer binId, int limit) throws SQLException {
        List<Pickup> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SEL + (binId != null ? "WHERE p.bin_id=? " : "") + "ORDER BY (p.status='OPEN') DESC, p.created_at DESC LIMIT ?")) {
            int i = 1; if (binId != null) ps.setInt(i++, binId); ps.setInt(i, limit);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) out.add(new Pickup(r.getInt(1), r.getInt(2), r.getString(3), r.getString(4), r.getString(5), r.getString(6), r.getString(7), r.getLong(8), r.getLong(9)));
            }
        }
        return out;
    }
    public Set<Integer> openBinIds() throws SQLException {
        Set<Integer> s = new HashSet<>();
        try (Connection c = Db.get(); Statement st = c.createStatement(); ResultSet r = st.executeQuery("SELECT bin_id FROM pickups WHERE status='OPEN'")) { while (r.next()) s.add(r.getInt(1)); }
        return s;
    }
    /** @return false when the bin already has an open pickup */
    public boolean dispatch(int binId, String driver, String note) throws SQLException {
        if (openBinIds().contains(binId)) return false;
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("INSERT INTO pickups(bin_id,driver,note,created_at) VALUES(?,?,?,?)")) {
            ps.setInt(1, binId); ps.setString(2, driver); ps.setString(3, note); ps.setLong(4, System.currentTimeMillis()); ps.executeUpdate();
        }
        return true;
    }
    /** Marks the pickup collected and records an empty reading so the bin's forecast restarts from zero. */
    public void complete(int id) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                int bin = -1;
                try (PreparedStatement ps = c.prepareStatement("SELECT bin_id FROM pickups WHERE id=? AND status='OPEN'")) {
                    ps.setInt(1, id); try (ResultSet r = ps.executeQuery()) { if (r.next()) bin = r.getInt(1); }
                }
                if (bin > 0) {
                    long now = System.currentTimeMillis();
                    try (PreparedStatement ps = c.prepareStatement("UPDATE pickups SET status='DONE',done_at=? WHERE id=?")) { ps.setLong(1, now); ps.setInt(2, id); ps.executeUpdate(); }
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO readings(bin_id,fill,ts) VALUES(?,0,?)")) { ps.setInt(1, bin); ps.setLong(2, now); ps.executeUpdate(); }
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public int countOpen() throws SQLException { return count("status='OPEN'", 0); }
    public int countDoneSince(long ms) throws SQLException { return count("status='DONE' AND done_at>=?", ms); }
    private int count(String where, long arg) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM pickups WHERE " + where)) {
            if (where.contains("?")) ps.setLong(1, arg);
            try (ResultSet r = ps.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
}
