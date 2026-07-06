package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.PasswordResetOtp;

import java.sql.*;
import java.time.LocalDateTime;

public class PasswordResetOtpDAO {

    public PasswordResetOtp create(int userId, String otpCode, int validMinutes) throws SQLException {
        String sql = "INSERT INTO password_reset_otp (user_id, otp_code, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Timestamp expiresAt = Timestamp.valueOf(LocalDateTime.now().plusMinutes(validMinutes));
            ps.setInt(1, userId);
            ps.setString(2, otpCode);
            ps.setTimestamp(3, expiresAt);
            ps.executeUpdate();

            PasswordResetOtp otp = new PasswordResetOtp();
            otp.setUserId(userId);
            otp.setOtpCode(otpCode);
            otp.setExpiresAt(expiresAt);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) otp.setId(keys.getInt(1));
            }
            return otp;
        }
    }

    /** Cari OTP yang masih valid (belum dipakai & belum kedaluwarsa) untuk userId + kode tertentu. */
    public PasswordResetOtp findValid(int userId, String otpCode) throws SQLException {
        String sql = "SELECT * FROM password_reset_otp WHERE user_id = ? AND otp_code = ? " +
                     "AND used = FALSE AND expires_at >= NOW() ORDER BY created_at DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, otpCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void markUsed(int otpId) throws SQLException {
        String sql = "UPDATE password_reset_otp SET used = TRUE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, otpId);
            ps.executeUpdate();
        }
    }

    private PasswordResetOtp mapRow(ResultSet rs) throws SQLException {
        return new PasswordResetOtp(
                rs.getInt("id"), rs.getInt("user_id"), rs.getString("otp_code"),
                rs.getTimestamp("expires_at"), rs.getBoolean("used"), rs.getTimestamp("created_at")
        );
    }
}
