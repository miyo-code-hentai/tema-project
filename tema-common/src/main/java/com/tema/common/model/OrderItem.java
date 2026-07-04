package com.tema.common.model;

import java.math.BigDecimal;

public class OrderItem {
    private int id;
    private int orderId;
    private int productId;
    private int qty;
    private BigDecimal hargaSaatBeli;

    public OrderItem() {}

    public OrderItem(int id, int orderId, int productId, int qty, BigDecimal hargaSaatBeli) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.qty = qty;
        this.hargaSaatBeli = hargaSaatBeli;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public BigDecimal getHargaSaatBeli() { return hargaSaatBeli; }
    public void setHargaSaatBeli(BigDecimal hargaSaatBeli) { this.hargaSaatBeli = hargaSaatBeli; }
}
