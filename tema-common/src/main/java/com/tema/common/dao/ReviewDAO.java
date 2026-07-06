package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public Review create(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (product_id, user_id, order_id, rating, komentar) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getProductId());
            ps.setInt(2, review.getUserId());
            if (review.getOrderId() != null) ps.setInt(3, review.getOrderId()); else ps.setNull(3, Types.INTEGER);
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getKomentar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) review.setId(keys.getInt(1));
            }
            return review;
        }
    }

    public List<Review> findByProduct(int productId) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE product_id = ? ORDER BY created_at DESC";
        return query(sql, productId);
    }

    /** Semua review untuk produk-produk milik merchant tertentu. */
    public List<Review> findByMerchant(int merchantId) throws SQLException {
        String sql = "SELECT r.* FROM reviews r JOIN products p ON p.id = r.product_id " +
                     "WHERE p.merchant_id = ? ORDER BY r.created_at DESC";
        return query(sql, merchantId);
    }

    public List<Review> findAll() throws SQLException {
        String sql = "SELECT * FROM reviews ORDER BY created_at DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Cek user sudah pernah review order_id + product_id ini atau belum (1 review per pembelian). */
    public boolean hasReviewed(int userId, int orderId, int productId) throws SQLException {
        String sql = "SELECT 1 FROM reviews WHERE user_id = ? AND order_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, orderId);
            ps.setInt(3, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Merchant balas review pembeli. merchantId dipakai sebagai guard lewat join ke products. */
    public void reply(int reviewId, int merchantId, String balasan) throws SQLException {
        String sql = "UPDATE reviews r JOIN products p ON p.id = r.product_id " +
                     "SET r.balasan_merchant = ?, r.balasan_at = NOW() " +
                     "WHERE r.id = ? AND p.merchant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, balasan);
            ps.setInt(2, reviewId);
            ps.setInt(3, merchantId);
            ps.executeUpdate();
        }
    }

    /** Moderasi: admin hapus komentar yang melanggar. */
    public void delete(int reviewId) throws SQLException {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            ps.executeUpdate();
        }
    }

    private List<Review> query(String sql, int param) throws SQLException {
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        int orderId = rs.getInt("order_id");
        Integer order = rs.wasNull() ? null : orderId;
        Review review = new Review(
                rs.getInt("id"), rs.getInt("product_id"), rs.getInt("user_id"), order,
                rs.getInt("rating"), rs.getString("komentar"), rs.getTimestamp("created_at")
        );
        review.setBalasanMerchant(rs.getString("balasan_merchant"));
        review.setBalasanAt(rs.getTimestamp("balasan_at"));
        return review;
    }
}
