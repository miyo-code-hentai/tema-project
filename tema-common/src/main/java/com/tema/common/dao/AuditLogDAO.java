package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public void log(int adminId, String aksi, String detail) throws SQLException {
        String sql = "INSERT INTO audit_logs (admin_id, aksi, detail) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, aksi);
            ps.setString(3, detail);
            ps.executeUpdate();
        }
    }

    public List<AuditLog> findAll() throws SQLException {
        String sql = "SELECT * FROM audit_logs ORDER BY created_at DESC";
        List<AuditLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AuditLog(rs.getInt("id"), rs.getInt("admin_id"), rs.getString("aksi"),
                        rs.getString("detail"), rs.getTimestamp("created_at")));
            }
        }
        return list;
    }
}
