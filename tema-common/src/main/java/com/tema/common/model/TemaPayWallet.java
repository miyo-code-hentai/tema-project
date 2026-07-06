package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TemaPayWallet {
    public enum OwnerType { USER, MERCHANT, ADMIN }

    private int id;
    private OwnerType ownerType;
    private int ownerId;
    private BigDecimal saldo;
    private Timestamp updatedAt;

    public TemaPayWallet() {}

    public TemaPayWallet(int id, OwnerType ownerType, int ownerId, BigDecimal saldo, Timestamp updatedAt) {
        this.id = id;
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.saldo = saldo;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public OwnerType getOwnerType() { return ownerType; }
    public void setOwnerType(OwnerType ownerType) { this.ownerType = ownerType; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
