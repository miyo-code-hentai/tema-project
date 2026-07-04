package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Query-query agregasi (SUM, COUNT, AVG, GROUP BY) untuk kebutuhan
 * dashboard/laporan di TeMa Merchant dan TeMa Admin. Dipisah dari DAO
 * entitas biasa supaya DAO lain tetap fokus pada satu tabel/CRUD saja.
 */
public class ReportDAO {

    // ---------------- Dashboard Merchant ----------------

    public BigDecimal merchantTotalSales(int merchantId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(oi.harga_saat_beli * oi.qty), 0) AS total " +
                     "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "JOIN orders o ON o.id = oi.order_id " +
                     "WHERE p.merchant_id = ? AND o.status <> 'batal'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal("total") : BigDecimal.ZERO;
            }
        }
    }

    /** Map nama produk -> total qty terjual, diurutkan dari yang paling laris. */
    public Map<String, Integer> merchantTopProducts(int merchantId, int limit) throws SQLException {
        String sql = "SELECT p.nama, SUM(oi.qty) AS total_qty " +
                     "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "JOIN orders o ON o.id = oi.order_id " +
                     "WHERE p.merchant_id = ? AND o.status <> 'batal' " +
                     "GROUP BY p.id, p.nama ORDER BY total_qty DESC LIMIT ?";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getString("nama"), rs.getInt("total_qty"));
            }
        }
        return result;
    }

    // ---------------- Dashboard Admin ----------------

    public int adminTotalUsers() throws SQLException {
        return singleCount("SELECT COUNT(*) FROM users");
    }

    public int adminTotalMerchants() throws SQLException {
        return singleCount("SELECT COUNT(*) FROM merchants");
    }

    public int adminTotalTransactions() throws SQLException {
        return singleCount("SELECT COUNT(*) FROM orders WHERE status <> 'batal'");
    }

    public BigDecimal adminTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_harga), 0) AS total FROM orders WHERE status <> 'batal'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal("total") : BigDecimal.ZERO;
        }
    }

    public double adminAverageRating() throws SQLException {
        String sql = "SELECT COALESCE(AVG(rating), 0) AS avg_rating FROM reviews";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("avg_rating") : 0;
        }
    }

    /** Ringkasan transaksi per bulan (untuk grafik tren), 12 bulan terakhir. */
    public Map<String, BigDecimal> monthlyRevenue() throws SQLException {
        String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') AS bulan, SUM(total_harga) AS total " +
                     "FROM orders WHERE status <> 'batal' " +
                     "GROUP BY bulan ORDER BY bulan DESC LIMIT 12";
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> bulanList = new ArrayList<>();
            List<BigDecimal> totalList = new ArrayList<>();
            while (rs.next()) {
                bulanList.add(rs.getString("bulan"));
                totalList.add(rs.getBigDecimal("total"));
            }
            // balik urutan supaya kronologis (lama -> baru) waktu ditampilkan di grafik
            for (int i = bulanList.size() - 1; i >= 0; i--) {
                result.put(bulanList.get(i), totalList.get(i));
            }
        }
        return result;
    }

    private int singleCount(String sql) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
