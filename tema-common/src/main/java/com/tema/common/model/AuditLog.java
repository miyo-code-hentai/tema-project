package com.tema.common.model;

import java.sql.Timestamp;

public class AuditLog {
    private int id;
    private int adminId;
    private String aksi;
    private String detail;
    private Timestamp createdAt;

    public AuditLog() {}

    public AuditLog(int id, int adminId, String aksi, String detail, Timestamp createdAt) {
        this.id = id;
        this.adminId = adminId;
        this.aksi = aksi;
        this.detail = detail;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }
    public String getAksi() { return aksi; }
    public void setAksi(String aksi) { this.aksi = aksi; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
