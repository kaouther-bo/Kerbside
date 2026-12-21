package com.kerbside.store;

import java.nio.file.*;
import java.sql.*;

/** SQLite access. File: -Dkerbside.db=/path/file.db, default ~/.kerbside/kerbside.db */
public final class Db {
    private static String url;
    private Db() { }

    public static synchronized void init() {
        try {
            Class.forName("org.sqlite.JDBC");
            Path p = Paths.get(System.getProperty("kerbside.db", System.getProperty("user.home") + "/.kerbside/kerbside.db")).toAbsolutePath();
            Files.createDirectories(p.getParent());
            url = "jdbc:sqlite:" + p;
            try (Connection c = get(); Statement s = c.createStatement()) {
                s.execute("PRAGMA journal_mode=WAL");
                for (String sql : SCHEMA) s.execute(sql);
                s.execute("INSERT OR IGNORE INTO zones SELECT zone FROM bins");
                s.execute("INSERT OR IGNORE INTO zones VALUES('Centre'),('Transport'),('Parks'),('Old Town'),('Leisure'),('Education'),('Medical')");
            }
        } catch (Exception e) { throw new IllegalStateException("Database initialisation failed", e); }
    }

    public static Connection get() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); s.execute("PRAGMA busy_timeout=5000"); }
        return c;
    }

    private static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS settings(k TEXT PRIMARY KEY, v TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS zones(name TEXT PRIMARY KEY COLLATE NOCASE)",
        "CREATE TABLE IF NOT EXISTS drivers(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE COLLATE NOCASE, phone TEXT)",
        "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT NOT NULL UNIQUE COLLATE NOCASE, pass_hash TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'operator', created_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS bins(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, zone TEXT NOT NULL, type TEXT NOT NULL, lat REAL NOT NULL, lng REAL NOT NULL, capacity_l INTEGER NOT NULL DEFAULT 240, api_key TEXT NOT NULL UNIQUE, created_at INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS readings(id INTEGER PRIMARY KEY AUTOINCREMENT, bin_id INTEGER NOT NULL REFERENCES bins(id) ON DELETE CASCADE, fill INTEGER NOT NULL CHECK(fill BETWEEN 0 AND 100), ts INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS idx_readings_bin_ts ON readings(bin_id, ts)",
        "CREATE TABLE IF NOT EXISTS pickups(id INTEGER PRIMARY KEY AUTOINCREMENT, bin_id INTEGER NOT NULL REFERENCES bins(id) ON DELETE CASCADE, driver TEXT NOT NULL, note TEXT, status TEXT NOT NULL DEFAULT 'OPEN', created_at INTEGER NOT NULL, done_at INTEGER)"
    };
}
