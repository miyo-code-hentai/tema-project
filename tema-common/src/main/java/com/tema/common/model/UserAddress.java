package com.tema.common.model;

import java.sql.Timestamp;

public class UserAddress {
    private int id;
    private int userId;
    private String label;
    private String alamatLengkap;
    private boolean isDefault;
    private Timestamp createdAt;

    public UserAddress() {}

    public UserAddress(int id, int userId, String label, String alamatLengkap, boolean isDefault, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.label = label;
        this.alamatLengkap = alamatLengkap;
        this.isDefault = isDefault;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getAlamatLengkap() { return alamatLengkap; }
    public void setAlamatLengkap(String alamatLengkap) { this.alamatLengkap = alamatLengkap; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return label + (isDefault ? " (Utama)" : "") + " - " + alamatLengkap;
    }
}
