package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {
    public enum Status { diproses, dikirim, selesai, batal }

    private int id;
    private int userId;
    private BigDecimal totalHarga;
    private Status status;
    private Timestamp createdAt;

    public Order() {}

    public Order(int id, int userId, BigDecimal totalHarga, Status status, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.totalHarga = totalHarga;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public BigDecimal getTotalHarga() { return totalHarga; }
    public void setTotalHarga(BigDecimal totalHarga) { this.totalHarga = totalHarga; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
