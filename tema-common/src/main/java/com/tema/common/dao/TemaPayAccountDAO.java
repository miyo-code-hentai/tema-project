package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.exception.DuplicateEntryException;
import com.tema.common.exception.InvalidPinException;
import com.tema.common.model.TemaPayAccount;
import com.tema.common.util.PasswordUtil;

import java.sql.*;

/**
 * PIN TeMa Pay diikat ke user_id (bukan ke wallet), supaya satu kali daftar
 * di aplikasi TeMa (user) otomatis berlaku juga untuk wallet toko kalau user
 * itu belakangan jadi merchant. PIN di-hash pakai BCrypt, sama seperti password.
 */
public class TemaPayAccountDAO {

    public boolean isRegistered(int userId) throws SQLException {
        String sql = "SELECT 1 FROM tema_pay_accounts WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void register(int userId, String pin) throws SQLException {
        if (isRegistered(userId)) {
            throw new DuplicateEntryException("Akun ini sudah terdaftar di TeMa Pay.");
        }
        String sql = "INSERT INTO tema_pay_accounts (user_id, pin_hash) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, PasswordUtil.hash(pin));
            ps.executeUpdate();
        }
    }

    /** Lempar InvalidPinException kalau belum terdaftar atau PIN salah; tidak melempar apa-apa kalau valid. */
    public void verifyPin(int userId, String pin) throws SQLException {
        String sql = "SELECT pin_hash FROM tema_pay_accounts WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidPinException("Kamu belum daftar TeMa Pay.");
                }
                String hash = rs.getString("pin_hash");
                if (!PasswordUtil.verify(pin, hash)) {
                    throw new InvalidPinException("PIN TeMa Pay salah.");
                }
            }
        }
    }

    public void changePin(int userId, String oldPin, String newPin) throws SQLException {
        verifyPin(userId, oldPin);
        String sql = "UPDATE tema_pay_accounts SET pin_hash = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(newPin));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public TemaPayAccount findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM tema_pay_accounts WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new TemaPayAccount(rs.getInt("user_id"), rs.getString("pin_hash"), rs.getTimestamp("created_at"));
            }
        }
    }
}
