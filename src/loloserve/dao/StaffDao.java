package loloserve.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import loloserve.database.DbConnection;
import loloserve.model.Staff;
import loloserve.util.PasswordUtil;

/**
 * Data access for staff. Path: LoloServe/src/loloserve/dao/StaffDao.java
 */
public class StaffDao {

    public int insert(Staff s, String plainPassword) throws SQLException {
        String sql = """
            INSERT INTO staffdetails (full_name, role, contact_info, username, password_hash)
            VALUES (?, ?, ?, ?, ?)""";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getRole());
            ps.setString(3, s.getContactInfo());
            ps.setString(4, s.getUsername());
            ps.setString(5, PasswordUtil.hash(plainPassword));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No generated key for staff");
    }

    public boolean existsUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM staffdetails WHERE username = ?";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Staff findByUsernameAndPassword(String username, String plainPassword) throws SQLException {
        String sql = "SELECT staff_id, full_name, role, contact_info, username, password_hash FROM staffdetails WHERE username = ?";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    if (!PasswordUtil.matches(plainPassword, hash)) {
                        return null;
                    }
                    Staff s = new Staff();
                    s.setStaffId(rs.getInt("staff_id"));
                    s.setFullName(rs.getString("full_name"));
                    s.setRole(rs.getString("role"));
                    s.setContactInfo(rs.getString("contact_info"));
                    s.setUsername(rs.getString("username"));
                    return s;
                }
            }
        }
        return null;
    }
}
