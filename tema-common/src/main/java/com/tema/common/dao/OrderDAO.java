package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Order;
import com.tema.common.model.Order.Status;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public Order createOrder(Connection conn, int userId, BigDecimal totalHarga) throws SQLException {
        String sql = "INSERT INTO orders (user_id, total_harga, status) VALUES (?, ?, 'diproses')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setBigDecimal(2, totalHarga);
            ps.executeUpdate();
            Order order = new Order();
            order.setUserId(userId);
            order.setTotalHarga(totalHarga);
            order.setStatus(Status.diproses);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) order.setId(keys.getInt(1));
            }
            return order;
        }
    }

    public List<Order> findByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Order findById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Pesanan masuk untuk merchant tertentu (join lewat order_items -> products). */
    public List<Order> findByMerchant(int merchantId) throws SQLException {
        String sql = "SELECT DISTINCT o.* FROM orders o " +
                     "JOIN order_items oi ON oi.order_id = o.id " +
                     "JOIN products p ON p.id = oi.product_id " +
                     "WHERE p.merchant_id = ? ORDER BY o.created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void updateStatus(int orderId, Status status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    /** Order selesai milik user yang mengandung produk tertentu — syarat supaya user boleh kasih rating. */
    public List<Integer> findCompletedOrderIdsForUserProduct(int userId, int productId) throws SQLException {
        String sql = "SELECT o.id FROM orders o JOIN order_items oi ON oi.order_id = o.id " +
                     "WHERE o.user_id = ? AND oi.product_id = ? AND o.status = 'selesai'";
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getBigDecimal("total_harga"),
                Status.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at")
        );
    }
}
