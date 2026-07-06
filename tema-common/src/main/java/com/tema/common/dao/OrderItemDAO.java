package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.OrderItem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDAO {

    public void insert(Connection conn, int orderId, int productId, int qty, BigDecimal hargaSaatBeli) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, qty, harga_saat_beli) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setBigDecimal(4, hargaSaatBeli);
            ps.executeUpdate();
        }
    }

    public List<OrderItem> findByOrder(int orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                            rs.getInt("id"), rs.getInt("order_id"), rs.getInt("product_id"),
                            rs.getInt("qty"), rs.getBigDecimal("harga_saat_beli")
                    ));
                }
            }
        }
        return list;
    }

    /** Item pesanan yang produknya milik merchant tertentu, untuk order tertentu (dipakai di panel merchant). */
    public List<OrderItem> findByOrderAndMerchant(int orderId, int merchantId) throws SQLException {
        String sql = "SELECT oi.* FROM order_items oi JOIN products p ON p.id = oi.product_id " +
                     "WHERE oi.order_id = ? AND p.merchant_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                            rs.getInt("id"), rs.getInt("order_id"), rs.getInt("product_id"),
                            rs.getInt("qty"), rs.getBigDecimal("harga_saat_beli")
                    ));
                }
            }
        }
        return list;
    }
}
