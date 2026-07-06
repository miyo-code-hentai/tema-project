package com.tema.common.model;

import java.sql.Timestamp;

public class PasswordResetOtp {
    private int id;
    private int userId;
    private String otpCode;
    private Timestamp expiresAt;
    private boolean used;
    private Timestamp createdAt;

    public PasswordResetOtp() {}

    public PasswordResetOtp(int id, int userId, String otpCode, Timestamp expiresAt, boolean used, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.otpCode = otpCode;
        this.expiresAt = expiresAt;
        this.used = used;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
    public Timestamp getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Timestamp expiresAt) { this.expiresAt = expiresAt; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
