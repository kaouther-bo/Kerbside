package com.kerbside.store;

import com.kerbside.model.User;
import com.kerbside.service.Passwords;
import java.sql.*;

public class UserDao {
    /** Creates a user; the very first account becomes admin. Returns null if the email is taken. */
    public User create(String name, String email, String password) throws SQLException {
        try (Connection c = Db.get()) {
            int count; try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM users")) { r.next(); count = r.getInt(1); }
            String role = count == 0 ? "admin" : "operator";
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO users(name,email,pass_hash,role,created_at) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name); ps.setString(2, email); ps.setString(3, Passwords.hash(password)); ps.setString(4, role); ps.setLong(5, System.currentTimeMillis());
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return new User(k.getInt(1), name, email, role); }
            } catch (SQLException e) { if (e.getMessage().contains("UNIQUE")) return null; throw e; }
        }
    }
    public boolean setPassword(String email, String password) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("UPDATE users SET pass_hash=? WHERE email=?")) {
            ps.setString(1, Passwords.hash(password)); ps.setString(2, email); return ps.executeUpdate() > 0;
        }
    }
    public User authenticate(String email, String password) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("SELECT id,name,email,role,pass_hash FROM users WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next() && Passwords.verify(password, r.getString(5))) return new User(r.getInt(1), r.getString(2), r.getString(3), r.getString(4));
            }
        }
        return null;
    }
}
