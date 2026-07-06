package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.BillPayment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillPaymentDAO {

    public void insert(Connection conn, int userId, int billerId, String nomorPelanggan,
                        BigDecimal jumlah, int walletTransactionId) throws SQLException {
        String sql = "INSERT INTO bill_payments (user_id, biller_id, nomor_pelanggan, jumlah, wallet_transaction_id) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, billerId);
            ps.setString(3, nomorPelanggan);
            ps.setBigDecimal(4, jumlah);
            ps.setInt(5, walletTransactionId);
            ps.executeUpdate();
        }
    }

    public List<BillPayment> findByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM bill_payments WHERE user_id = ? ORDER BY created_at DESC";
        List<BillPayment> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int walletTxId = rs.getInt("wallet_transaction_id");
                    Integer walletTx = rs.wasNull() ? null : walletTxId;
                    list.add(new BillPayment(
                            rs.getInt("id"), rs.getInt("user_id"), rs.getInt("biller_id"),
                            rs.getString("nomor_pelanggan"), rs.getBigDecimal("jumlah"),
                            walletTx, rs.getTimestamp("created_at")
                    ));
                }
            }
        }
        return list;
    }
}
