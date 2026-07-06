package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.exception.InsufficientBalanceException;
import com.tema.common.model.TemaPayWallet;
import com.tema.common.model.TemaPayWallet.OwnerType;

import java.math.BigDecimal;
import java.sql.*;

public class TemaPayWalletDAO {

    /** Dipanggil otomatis saat user/merchant baru dibuat, saldo awal 0. */
    public TemaPayWallet createWallet(OwnerType ownerType, int ownerId) throws SQLException {
        String sql = "INSERT INTO tema_pay_wallets (owner_type, owner_id, saldo) VALUES (?, ?, 0)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ownerType.name());
            ps.setInt(2, ownerId);
            ps.executeUpdate();

            TemaPayWallet wallet = new TemaPayWallet();
            wallet.setOwnerType(ownerType);
            wallet.setOwnerId(ownerId);
            wallet.setSaldo(BigDecimal.ZERO);

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) wallet.setId(keys.getInt(1));
            }
            return wallet;
        }
    }

    public TemaPayWallet findByOwner(OwnerType ownerType, int ownerId) throws SQLException {
        String sql = "SELECT * FROM tema_pay_wallets WHERE owner_type = ? AND owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerType.name());
            ps.setInt(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public TemaPayWallet findById(int id) throws SQLException {
        String sql = "SELECT * FROM tema_pay_wallets WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Tambah/kurangi saldo wallet di dalam Connection transaksi yang sama.
     * Kalau delta negatif, query hanya berhasil jika saldo mencukupi (WHERE saldo >= amount),
     * sehingga aman dari saldo minus akibat race condition.
     */
    public void adjustBalance(Connection conn, int walletId, BigDecimal delta) throws SQLException {
        String sql;
        if (delta.compareTo(BigDecimal.ZERO) < 0) {
            sql = "UPDATE tema_pay_wallets SET saldo = saldo + ? WHERE id = ? AND saldo >= ?";
        } else {
            sql = "UPDATE tema_pay_wallets SET saldo = saldo + ? WHERE id = ?";
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, delta);
            ps.setInt(2, walletId);
            if (delta.compareTo(BigDecimal.ZERO) < 0) {
                ps.setBigDecimal(3, delta.negate());
            }
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new InsufficientBalanceException("Saldo tidak mencukupi pada wallet id=" + walletId);
            }
        }
    }

    private TemaPayWallet mapRow(ResultSet rs) throws SQLException {
        return new TemaPayWallet(
                rs.getInt("id"),
                OwnerType.valueOf(rs.getString("owner_type")),
                rs.getInt("owner_id"),
                rs.getBigDecimal("saldo"),
                rs.getTimestamp("updated_at")
        );
    }
}
