package com.kerbside.store;
import java.sql.*;
public final class Settings {
    public static String get(String k, String def) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement("SELECT v FROM settings WHERE k=?")) {
            p.setString(1, k); try (ResultSet r = p.executeQuery()) { return r.next() ? r.getString(1) : def; }
        }
    }
    public static void set(String k, String v) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement("INSERT OR REPLACE INTO settings VALUES(?,?)")) { p.setString(1, k); p.setString(2, v); p.executeUpdate(); }
    }
}
