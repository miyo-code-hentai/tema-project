package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Merchant;

import java.sql.*;

public class MerchantDAO {

    public Merchant register(Merchant merchant) throws SQLException {
        String sql = "INSERT INTO merchants (user_id, nama_toko, deskripsi_toko, alamat_toko, logo_toko) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, merchant.getUserId());
            ps.setString(2, merchant.getNamaToko());
            ps.setString(3, merchant.getDeskripsiToko());
            ps.setString(4, merchant.getAlamatToko());
            ps.setString(5, merchant.getLogoToko());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) merchant.setId(keys.getInt(1));
            }
            return merchant;
        }
    }

    public Merchant findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM merchants WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Merchant findByNamaToko(String namaToko) throws SQLException {
        String sql = "SELECT * FROM merchants WHERE nama_toko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaToko);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Merchant findById(int id) throws SQLException {
        String sql = "SELECT * FROM merchants WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean isMerchant(int userId) throws SQLException {
        return findByUserId(userId) != null;
    }

    public void updateProfile(Merchant merchant) throws SQLException {
        String sql = "UPDATE merchants SET nama_toko=?, deskripsi_toko=?, alamat_toko=?, logo_toko=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, merchant.getNamaToko());
            ps.setString(2, merchant.getDeskripsiToko());
            ps.setString(3, merchant.getAlamatToko());
            ps.setString(4, merchant.getLogoToko());
            ps.setInt(5, merchant.getId());
            ps.executeUpdate();
        }
    }

    public java.util.List<Merchant> findAll() throws SQLException {
        String sql = "SELECT * FROM merchants ORDER BY created_at DESC";
        java.util.List<Merchant> list = new java.util.ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Merchant mapRow(ResultSet rs) throws SQLException {
        return new Merchant(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("nama_toko"),
                rs.getString("deskripsi_toko"),
                rs.getString("alamat_toko"),
                rs.getString("logo_toko"),
                rs.getTimestamp("created_at")
        );
    }
}
