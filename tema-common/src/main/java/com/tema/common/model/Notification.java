package com.tema.common.model;

import java.sql.Timestamp;

public class Notification {
    private int id;
    private int userId;
    private String judul;
    private String pesan;
    private boolean isRead;
    private Timestamp createdAt;

    public Notification() {}

    public Notification(int id, int userId, String judul, String pesan, boolean isRead, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.judul = judul;
        this.pesan = pesan;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getPesan() { return pesan; }
    public void setPesan(String pesan) { this.pesan = pesan; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
