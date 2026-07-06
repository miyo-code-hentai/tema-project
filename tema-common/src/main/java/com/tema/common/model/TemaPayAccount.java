package com.tema.common.model;

import java.sql.Timestamp;

/**
 * Akun TeMa Pay (PIN 6 digit) milik satu USER. Sengaja diikat ke user_id,
 * bukan ke wallet tertentu — supaya kalau user itu juga jadi merchant,
 * PIN yang sama otomatis berlaku untuk wallet toko-nya juga (tidak perlu
 * daftar TeMa Pay dua kali).
 */
public class TemaPayAccount {
    private int userId;
    private String pinHash;
    private Timestamp createdAt;

    public TemaPayAccount() {}

    public TemaPayAccount(int userId, String pinHash, Timestamp createdAt) {
        this.userId = userId;
        this.pinHash = pinHash;
        this.createdAt = createdAt;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
