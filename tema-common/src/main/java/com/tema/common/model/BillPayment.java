package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class BillPayment {
    private int id;
    private int userId;
    private int billerId;
    private String nomorPelanggan;
    private BigDecimal jumlah;
    private Integer walletTransactionId;
    private Timestamp createdAt;

    public BillPayment() {}

    public BillPayment(int id, int userId, int billerId, String nomorPelanggan, BigDecimal jumlah,
                        Integer walletTransactionId, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.billerId = billerId;
        this.nomorPelanggan = nomorPelanggan;
        this.jumlah = jumlah;
        this.walletTransactionId = walletTransactionId;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getBillerId() { return billerId; }
    public void setBillerId(int billerId) { this.billerId = billerId; }
    public String getNomorPelanggan() { return nomorPelanggan; }
    public void setNomorPelanggan(String nomorPelanggan) { this.nomorPelanggan = nomorPelanggan; }
    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal jumlah) { this.jumlah = jumlah; }
    public Integer getWalletTransactionId() { return walletTransactionId; }
    public void setWalletTransactionId(Integer walletTransactionId) { this.walletTransactionId = walletTransactionId; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
