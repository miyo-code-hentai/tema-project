package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.TemaPayTransaction;
import com.tema.common.model.TemaPayTransaction.Tipe;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TemaPayTransactionDAO {

    /** Insert transaksi dalam konteks Connection yang sama (dipakai di dalam transaksi/service). Return id yang di-generate. */
    public int insert(Connection conn, int walletId, Tipe tipe, BigDecimal jumlah,
                        Integer relatedWalletId, String keterangan) throws SQLException {
        String sql = "INSERT INTO tema_pay_transactions (wallet_id, tipe, jumlah, related_wallet_id, keterangan) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, walletId);
            ps.setString(2, tipe.name());
            ps.setBigDecimal(3, jumlah);
            if (relatedWalletId != null) ps.setInt(4, relatedWalletId); else ps.setNull(4, Types.INTEGER);
            ps.setString(5, keterangan);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            return -1;
        }
    }

    public List<TemaPayTransaction> findByWallet(int walletId) throws SQLException {
        String sql = "SELECT * FROM tema_pay_transactions WHERE wallet_id = ? ORDER BY created_at DESC";
        List<TemaPayTransaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, walletId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Semua transaksi TeMa Pay di seluruh platform, untuk monitoring admin. */
    public List<TemaPayTransaction> findAll() throws SQLException {
        String sql = "SELECT * FROM tema_pay_transactions ORDER BY created_at DESC";
        List<TemaPayTransaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private TemaPayTransaction mapRow(ResultSet rs) throws SQLException {
        int relatedWalletId = rs.getInt("related_wallet_id");
        Integer related = rs.wasNull() ? null : relatedWalletId;
        return new TemaPayTransaction(
                rs.getInt("id"),
                rs.getInt("wallet_id"),
                Tipe.valueOf(rs.getString("tipe")),
                rs.getBigDecimal("jumlah"),
                related,
                rs.getString("keterangan"),
                rs.getTimestamp("created_at")
        );
    }
}
