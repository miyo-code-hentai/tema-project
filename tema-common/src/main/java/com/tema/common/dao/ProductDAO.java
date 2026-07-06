package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.exception.OutOfStockException;
import com.tema.common.model.PageResult;
import com.tema.common.model.Product;
import com.tema.common.model.ProductSummary;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductDAO {

    /** Opsi sorting untuk browse produk (pelengkap filter kategori/harga/stok). */
    public enum SortOption {
        TERBARU("p.created_at DESC"),
        HARGA_TERMURAH("p.harga ASC"),
        HARGA_TERMAHAL("p.harga DESC"),
        RATING_TERTINGGI("avg_rating DESC");

        private final String orderByClause;
        SortOption(String orderByClause) { this.orderByClause = orderByClause; }
        public String getOrderByClause() { return orderByClause; }
    }

    private static final String SUMMARY_SELECT =
            "SELECT p.id, p.nama, p.deskripsi, p.harga, p.harga_promo, p.promo_mulai, p.promo_selesai, " +
            "       p.stok, p.gambar_path, " +
            "       p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori, " +
            "       COALESCE(AVG(r.rating), 0) AS avg_rating, COUNT(r.id) AS rating_count " +
            "FROM products p " +
            "JOIN merchants m ON m.id = p.merchant_id " +
            "JOIN categories c ON c.id = p.category_id " +
            "LEFT JOIN reviews r ON r.product_id = p.id ";

    private static final String SUMMARY_GROUP_BY =
            " GROUP BY p.id, p.nama, p.deskripsi, p.harga, p.harga_promo, p.promo_mulai, p.promo_selesai, " +
            "          p.stok, p.gambar_path, p.merchant_id, m.nama_toko, p.category_id, c.nama_kategori ";

    /**
     * Browse produk dengan pagination + semua filter (kategori jamak, search,
     * hanya tersedia, rentang harga) + sorting. Dipakai oleh halaman Belanja.
     *
     * @param minPrice nullable, harga minimum (memakai kolom harga normal, bukan harga promo)
     * @param maxPrice nullable, harga maksimum
     * @param page     1-based
     */
    public PageResult<ProductSummary> browsePaged(List<Integer> categoryIds, String keyword, boolean onlyAvailable,
                                                   BigDecimal minPrice, BigDecimal maxPrice, SortOption sort,
                                                   int page, int pageSize) throws SQLException {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(whereClause, params, categoryIds, keyword, onlyAvailable, minPrice, maxPrice);
        // Produk dari toko yang belum di-approve admin tidak boleh muncul di halaman Belanja publik
        whereClause.append(" AND m.status = 'approved' ");

        long totalItems = countFiltered(whereClause.toString(), params);

        StringBuilder sql = new StringBuilder(SUMMARY_SELECT).append(whereClause).append(SUMMARY_GROUP_BY);
        sql.append(" ORDER BY ").append((sort == null ? SortOption.TERBARU : sort).getOrderByClause());
        sql.append(" LIMIT ? OFFSET ?");

        int safePage = Math.max(1, page);
        List<Object> fullParams = new ArrayList<>(params);
        fullParams.add(pageSize);
        fullParams.add((safePage - 1) * pageSize);

        List<ProductSummary> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < fullParams.size(); i++) ps.setObject(i + 1, fullParams.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(mapSummaryRow(rs));
            }
        }
        return new PageResult<>(items, safePage, pageSize, totalItems);
    }

    /** Versi tanpa pagination, dipertahankan untuk kompatibilitas kode lama / dataset kecil (misal panel merchant). */
    public List<ProductSummary> browse(List<Integer> categoryIds, String keyword, boolean onlyAvailable) throws SQLException {
        return browsePaged(categoryIds, keyword, onlyAvailable, null, null, SortOption.TERBARU, 1, Integer.MAX_VALUE).getItems();
    }

    private void appendFilters(StringBuilder whereClause, List<Object> params, List<Integer> categoryIds,
                                String keyword, boolean onlyAvailable, BigDecimal minPrice, BigDecimal maxPrice) {
        if (categoryIds != null && !categoryIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
            whereClause.append(" AND p.category_id IN (").append(placeholders).append(") ");
            params.addAll(categoryIds);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            whereClause.append(" AND p.nama LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        if (onlyAvailable) {
            whereClause.append(" AND p.stok > 0 ");
        }
        if (minPrice != null) {
            whereClause.append(" AND p.harga >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            whereClause.append(" AND p.harga <= ? ");
            params.add(maxPrice);
        }
    }

    private long countFiltered(String whereClause, List<Object> params) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products p JOIN merchants m ON m.id = p.merchant_id " + whereClause;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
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

    /** Set/ubah promo produk. Kirim hargaPromo=null untuk menghapus promo. */
    public void setPromo(int productId, int merchantId, BigDecimal hargaPromo,
                          Timestamp promoMulai, Timestamp promoSelesai) throws SQLException {
        String sql = "UPDATE products SET harga_promo=?, promo_mulai=?, promo_selesai=? WHERE id=? AND merchant_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hargaPromo != null) ps.setBigDecimal(1, hargaPromo); else ps.setNull(1, Types.DECIMAL);
            if (promoMulai != null) ps.setTimestamp(2, promoMulai); else ps.setNull(2, Types.TIMESTAMP);
            if (promoSelesai != null) ps.setTimestamp(3, promoSelesai); else ps.setNull(3, Types.TIMESTAMP);
            ps.setInt(4, productId);
            ps.setInt(5, merchantId);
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
                throw new OutOfStockException("Stok produk id=" + productId + " tidak mencukupi.");
            }
        }
    }

    private ProductSummary mapSummaryRow(ResultSet rs) throws SQLException {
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
        return s;
    }
}
