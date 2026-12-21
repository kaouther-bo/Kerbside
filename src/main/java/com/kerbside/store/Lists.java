package com.kerbside.store;
import java.sql.*;
import java.util.*;

public final class Lists {
    private static List<String> q(String sql) throws SQLException {
        List<String> out = new ArrayList<>();
        try (Connection c = Db.get(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) { while (r.next()) out.add(r.getString(1)); }
        return out;
    }
    public static List<String> zones() throws SQLException { return q("SELECT name FROM zones ORDER BY name"); }
    public static List<String> drivers() throws SQLException { return q("SELECT name FROM drivers ORDER BY name"); }
}
