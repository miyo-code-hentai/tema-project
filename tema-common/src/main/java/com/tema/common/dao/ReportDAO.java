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

    /** Map nama_toko -> total revenue, untuk grafik "top merchant" di dashboard admin. */
    public Map<String, BigDecimal> topMerchantsByRevenue(int limit) throws SQLException {
        String sql = "SELECT m.nama_toko, SUM(oi.harga_saat_beli * oi.qty) AS total " +
                     "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "JOIN merchants m ON m.id = p.merchant_id " +
                     "JOIN orders o ON o.id = oi.order_id " +
                     "WHERE o.status <> 'batal' " +
                     "GROUP BY m.id, m.nama_toko ORDER BY total DESC LIMIT ?";
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getString("nama_toko"), rs.getBigDecimal("total"));
            }
        }
        return result;
    }

    /** Jumlah user baru per bulan (12 bulan terakhir), untuk grafik pertumbuhan platform. */
    public Map<String, Integer> userGrowthByMonth() throws SQLException {
        String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') AS bulan, COUNT(*) AS jumlah " +
                     "FROM users GROUP BY bulan ORDER BY bulan DESC LIMIT 12";
        List<String> bulanList = new ArrayList<>();
        List<Integer> jumlahList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bulanList.add(rs.getString("bulan"));
                jumlahList.add(rs.getInt("jumlah"));
            }
        }
        Map<String, Integer> result = new LinkedHashMap<>();
        for (int i = bulanList.size() - 1; i >= 0; i--) {
            result.put(bulanList.get(i), jumlahList.get(i));
        }
        return result;
    }

    /** Total penjualan merchant dalam rentang tanggal tertentu (untuk laporan periode). */
    public BigDecimal merchantSalesInPeriod(int merchantId, Timestamp start, Timestamp end) throws SQLException {
        String sql = "SELECT COALESCE(SUM(oi.harga_saat_beli * oi.qty), 0) AS total " +
                     "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "JOIN orders o ON o.id = oi.order_id " +
                     "WHERE p.merchant_id = ? AND o.status <> 'batal' AND o.created_at BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            ps.setTimestamp(2, start);
            ps.setTimestamp(3, end);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal("total") : BigDecimal.ZERO;
            }
        }
    }

    /** Detail transaksi merchant dalam rentang tanggal, untuk di-export ke CSV. Setiap baris: [tanggal, produk, qty, subtotal]. */
    public List<Object[]> merchantSalesDetailInPeriod(int merchantId, Timestamp start, Timestamp end) throws SQLException {
        String sql = "SELECT o.created_at, p.nama, oi.qty, (oi.harga_saat_beli * oi.qty) AS subtotal " +
                     "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "JOIN orders o ON o.id = oi.order_id " +
                     "WHERE p.merchant_id = ? AND o.status <> 'batal' AND o.created_at BETWEEN ? AND ? " +
                     "ORDER BY o.created_at ASC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            ps.setTimestamp(2, start);
            ps.setTimestamp(3, end);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getTimestamp("created_at"), rs.getString("nama"),
                            rs.getInt("qty"), rs.getBigDecimal("subtotal")
                    });
                }
            }
        }
        return rows;
    }

    /** Total revenue platform dari fitur bayar tagihan (PPOB simulasi), masuk ke wallet admin. */
    public BigDecimal adminBillRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(tpt.jumlah), 0) AS total " +
                     "FROM tema_pay_transactions tpt " +
                     "JOIN tema_pay_wallets w ON w.id = tpt.wallet_id " +
                     "WHERE w.owner_type = 'ADMIN' AND tpt.tipe = 'BILL_REVENUE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal("total") : BigDecimal.ZERO;
        }
    }

    private int singleCount(String sql) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
