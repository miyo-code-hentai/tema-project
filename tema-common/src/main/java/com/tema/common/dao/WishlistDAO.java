package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.exception.DuplicateEntryException;
import com.tema.common.model.ProductSummary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAO {

    public void add(int userId, int productId) throws SQLException {
        String sql = "INSERT INTO wishlists (user_id, product_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateEntryException("Produk ini sudah ada di wishlist kamu.");
        }
    }

    public void remove(int userId, int productId) throws SQLException {
        String sql = "DELETE FROM wishlists WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    public boolean isWishlisted(int userId, int productId) throws SQLException {
        String sql = "SELECT 1 FROM wishlists WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Daftar produk favorit user, join langsung ke info produk lengkap (mirip ProductDAO.browse). */
    public List<ProductSummary> findByUser(int userId) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.deskripsi, p.harga, p.harga_promo, p.promo_mulai, p.promo_selesai, " +
                     "       p.stok, p.gambar_path, p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori, " +
                     "       COALESCE(AVG(r.rating), 0) AS avg_rating, COUNT(r.id) AS rating_count " +
                     "FROM wishlists w " +
                     "JOIN products p ON p.id = w.product_id " +
                     "JOIN merchants m ON m.id = p.merchant_id " +
                     "JOIN categories c ON c.id = p.category_id " +
                     "LEFT JOIN reviews r ON r.product_id = p.id " +
                     "WHERE w.user_id = ? " +
                     "GROUP BY p.id, p.nama, p.deskripsi, p.harga, p.harga_promo, p.promo_mulai, p.promo_selesai, " +
                     "         p.stok, p.gambar_path, p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori " +
                     "ORDER BY w.created_at DESC";
        List<ProductSummary> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductSummary s = new ProductSummary();
                    s.setId(rs.getInt("id"));
                    s.setNama(rs.getString("nama"));
                    s.setDeskripsi(rs.getString("deskripsi"));
                    s.setHarga(rs.getBigDecimal("harga"));
                    s.setHargaPromo(rs.getBigDecimal("harga_promo"));
                    s.setPromoMulai(rs.getTimestamp("promo_mulai"));
                    s.setPromoSelesai(rs.getTimestamp("promo_selesai"));
                    s.setStok(rs.getInt("stok"));
                    s.setGambarPath(rs.getString("gambar_path"));
                    s.setMerchantId(rs.getInt("merchant_id"));
                    s.setNamaToko(rs.getString("nama_toko"));
                    s.setCategoryId(rs.getInt("category_id"));
                    s.setNamaKategori(rs.getString("nama_kategori"));
                    s.setAvgRating(rs.getDouble("avg_rating"));
                    s.setRatingCount(rs.getInt("rating_count"));
                    list.add(s);
                }
            }
        }
        return list;
    }
}
