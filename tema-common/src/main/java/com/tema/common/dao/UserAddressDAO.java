package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.UserAddress;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserAddressDAO {

    public UserAddress create(UserAddress address) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (address.isDefault()) {
                    clearDefaultFlag(conn, address.getUserId());
                }
                String sql = "INSERT INTO user_addresses (user_id, label, alamat_lengkap, is_default) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, address.getUserId());
                    ps.setString(2, address.getLabel());
                    ps.setString(3, address.getAlamatLengkap());
                    ps.setBoolean(4, address.isDefault());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) address.setId(keys.getInt(1));
                    }
                }
                conn.commit();
                return address;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<UserAddress> findByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM user_addresses WHERE user_id = ? ORDER BY is_default DESC, created_at DESC";
        List<UserAddress> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void setAsDefault(int userId, int addressId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                clearDefaultFlag(conn, userId);
                String sql = "UPDATE user_addresses SET is_default = TRUE WHERE id = ? AND user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, addressId);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void delete(int addressId, int userId) throws SQLException {
        String sql = "DELETE FROM user_addresses WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void clearDefaultFlag(Connection conn, int userId) throws SQLException {
        String sql = "UPDATE user_addresses SET is_default = FALSE WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private UserAddress mapRow(ResultSet rs) throws SQLException {
        return new UserAddress(
                rs.getInt("id"), rs.getInt("user_id"), rs.getString("label"),
                rs.getString("alamat_lengkap"), rs.getBoolean("is_default"), rs.getTimestamp("created_at")
        );
    }
}
