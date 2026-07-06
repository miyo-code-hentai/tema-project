package com.tema.common.model;

import java.sql.Timestamp;

public class Review {
    private int id;
    private int productId;
    private int userId;
    private Integer orderId; // nullable
    private int rating; // 1-5
    private String komentar;
    private String balasanMerchant; // nullable
    private Timestamp balasanAt;    // nullable
    private Timestamp createdAt;

    public Review() {}

    public Review(int id, int productId, int userId, Integer orderId, int rating,
                   String komentar, Timestamp createdAt) {
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.orderId = orderId;
        this.rating = rating;
        this.komentar = komentar;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getKomentar() { return komentar; }
    public void setKomentar(String komentar) { this.komentar = komentar; }

    public String getBalasanMerchant() { return balasanMerchant; }
    public void setBalasanMerchant(String balasanMerchant) { this.balasanMerchant = balasanMerchant; }

    public Timestamp getBalasanAt() { return balasanAt; }
    public void setBalasanAt(Timestamp balasanAt) { this.balasanAt = balasanAt; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean hasBalasan() { return balasanMerchant != null && !balasanMerchant.isBlank(); }
}
