package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TemaPayTransaction {
    public enum Tipe { TOPUP, TRANSFER_IN, TRANSFER_OUT, PAYMENT, RECEIVE_PAYMENT, BILL_PAYMENT, BILL_REVENUE }

    private int id;
    private int walletId;
    private Tipe tipe;
    private BigDecimal jumlah;
    private Integer relatedWalletId; // nullable
    private String keterangan;
    private Timestamp createdAt;

    public TemaPayTransaction() {}

    public TemaPayTransaction(int id, int walletId, Tipe tipe, BigDecimal jumlah,
                               Integer relatedWalletId, String keterangan, Timestamp createdAt) {
        this.id = id;
        this.walletId = walletId;
        this.tipe = tipe;
        this.jumlah = jumlah;
        this.relatedWalletId = relatedWalletId;
        this.keterangan = keterangan;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getWalletId() { return walletId; }
    public void setWalletId(int walletId) { this.walletId = walletId; }

    public Tipe getTipe() { return tipe; }
    public void setTipe(Tipe tipe) { this.tipe = tipe; }

    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal jumlah) { this.jumlah = jumlah; }

    public Integer getRelatedWalletId() { return relatedWalletId; }
    public void setRelatedWalletId(Integer relatedWalletId) { this.relatedWalletId = relatedWalletId; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
