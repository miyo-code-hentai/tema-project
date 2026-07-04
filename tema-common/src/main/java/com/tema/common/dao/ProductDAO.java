package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Product;
import com.tema.common.model.ProductSummary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String SUMMARY_SELECT =
            "SELECT p.id, p.nama, p.deskripsi, p.harga, p.stok, p.gambar_path, " +
            "       p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori, " +
            "       COALESCE(AVG(r.rating), 0) AS avg_rating, COUNT(r.id) AS rating_count " +
            "FROM products p " +
            "JOIN merchants m ON m.id = p.merchant_id " +
            "JOIN categories c ON c.id = p.category_id " +
            "LEFT JOIN reviews r ON r.product_id = p.id ";

    private static final String SUMMARY_GROUP_BY =
            " GROUP BY p.id, p.nama, p.deskripsi, p.harga, p.stok, p.gambar_path, " +
            "          p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori ";

    /**
     * Browse produk dengan filter kategori jamak (dari checkbox, nullable/kosong = semua),
     * search bar di nama produk (nullable), dan filter "hanya yang stok tersedia" (dari toggle button).
     */
    public List<ProductSummary> browse(List<Integer> categoryIds, String keyword, boolean onlyAvailable) throws SQLException {
        StringBuilder sql = new StringBuilder(SUMMARY_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (categoryIds != null && !categoryIds.isEmpty()) {
            String placeholders = String.join(",", java.util.Collections.nCopies(categoryIds.size(), "?"));
            sql.append(" AND p.category_id IN (").append(placeholders).append(") ");
            params.addAll(categoryIds);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND p.nama LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        if (onlyAvailable) {
            sql.append(" AND p.stok > 0 ");
        }
        sql.append(SUMMARY_GROUP_BY).append(" ORDER BY p.created_at DESC");

        List<ProductSummary> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapSummaryRow(rs));
            }
        }
        return result;
    }

    public ProductSummary findSummaryById(int id) throws SQLException {
        String sql = SUMMARY_SELECT + " WHERE p.id = ? " + SUMMARY_GROUP_BY;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSummaryRow(rs) : null;
            }
        }
    }

    public List<ProductSummary> findByMerchant(int merchantId) throws SQLException {
        String sql = SUMMARY_SELECT + " WHERE p.merchant_id = ? " + SUMMARY_GROUP_BY + " ORDER BY p.created_at DESC";
        List<ProductSummary> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapSummaryRow(rs));
            }
        }
        return result;
    }

    public Product create(Product p) throws SQLException {
        String sql = "INSERT INTO products (merchant_id, category_id, nama, deskripsi, harga, stok, gambar_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getMerchantId());
            ps.setInt(2, p.getCategoryId());
            ps.setString(3, p.getNama());
            ps.setString(4, p.getDeskripsi());
            ps.setBigDecimal(5, p.getHarga());
            ps.setInt(6, p.getStok());
            ps.setString(7, p.getGambarPath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getInt(1));
            }
            return p;
        }
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET category_id=?, nama=?, deskripsi=?, harga=?, stok=?, gambar_path=? WHERE id=? AND merchant_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getCategoryId());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getDeskripsi());
            ps.setBigDecimal(4, p.getHarga());
            ps.setInt(5, p.getStok());
            ps.setString(6, p.getGambarPath());
            ps.setInt(7, p.getId());
            ps.setInt(8, p.getMerchantId());
            ps.executeUpdate();
        }
    }

    /** merchantId dipakai sebagai guard supaya merchant tidak bisa hapus produk toko lain. */
    public void delete(int productId, int merchantId) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ? AND merchant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, merchantId);
            ps.executeUpdate();
        }
    }

    public void decreaseStock(Connection conn, int productId, int qty) throws SQLException {
        String sql = "UPDATE products SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Stok produk id=" + productId + " tidak mencukupi.");
            }
        }
    }

    private ProductSummary mapSummaryRow(ResultSet rs) throws SQLException {
        ProductSummary s = new ProductSummary();
        s.setId(rs.getInt("id"));
        s.setNama(rs.getString("nama"));
        s.setDeskripsi(rs.getString("deskripsi"));
        s.setHarga(rs.getBigDecimal("harga"));
        s.setStok(rs.getInt("stok"));
        s.setGambarPath(rs.getString("gambar_path"));
        s.setMerchantId(rs.getInt("merchant_id"));
        s.setNamaToko(rs.getString("nama_toko"));
        s.setCategoryId(rs.getInt("category_id"));
        s.setNamaKategori(rs.getString("nama_kategori"));
        s.setAvgRating(rs.getDouble("avg_rating"));
        s.setRatingCount(rs.getInt("rating_count"));
        return s;
    }
}
