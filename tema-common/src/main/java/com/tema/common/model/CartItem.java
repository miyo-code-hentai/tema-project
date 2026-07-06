package com.tema.common.model;

import java.math.BigDecimal;

/**
 * Representasi 1 baris di keranjang belanja. Ini murni objek di memori
 * (tidak ada tabel "cart" di database) — keranjang hidup selama sesi UI,
 * dan baru dipermanenkan jadi Order + OrderItem saat checkout berhasil.
 */
public class CartItem {
    private int productId;
    private String namaProduk;
    private BigDecimal harga;
    private int qty;
    private int merchantId;
    private String namaToko;
    private int stokTersedia;

    public CartItem(int productId, String namaProduk, BigDecimal harga, int qty,
                     int merchantId, String namaToko, int stokTersedia) {
        this.productId = productId;
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.qty = qty;
        this.merchantId = merchantId;
        this.namaToko = namaToko;
        this.stokTersedia = stokTersedia;
    }

    public int getProductId() { return productId; }
    public String getNamaProduk() { return namaProduk; }
    public BigDecimal getHarga() { return harga; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public int getMerchantId() { return merchantId; }
    public String getNamaToko() { return namaToko; }
    public int getStokTersedia() { return stokTersedia; }

    public BigDecimal getSubtotal() { return harga.multiply(BigDecimal.valueOf(qty)); }
}
