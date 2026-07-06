package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Product {
    private int id;
    private int merchantId;
    private int categoryId;
    private String nama;
    private String deskripsi;
    private BigDecimal harga;
    private BigDecimal hargaPromo;     // nullable
    private Timestamp promoMulai;      // nullable
    private Timestamp promoSelesai;    // nullable
    private int stok;
    private String gambarPath;
    private Timestamp createdAt;

    public Product() {}

    public Product(int id, int merchantId, int categoryId, String nama, String deskripsi,
                    BigDecimal harga, int stok, String gambarPath, Timestamp createdAt) {
        this.id = id;
        this.merchantId = merchantId;
        this.categoryId = categoryId;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.stok = stok;
        this.gambarPath = gambarPath;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMerchantId() { return merchantId; }
    public void setMerchantId(int merchantId) { this.merchantId = merchantId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) { this.harga = harga; }

    public BigDecimal getHargaPromo() { return hargaPromo; }
    public void setHargaPromo(BigDecimal hargaPromo) { this.hargaPromo = hargaPromo; }

    public Timestamp getPromoMulai() { return promoMulai; }
    public void setPromoMulai(Timestamp promoMulai) { this.promoMulai = promoMulai; }

    public Timestamp getPromoSelesai() { return promoSelesai; }
    public void setPromoSelesai(Timestamp promoSelesai) { this.promoSelesai = promoSelesai; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getGambarPath() { return gambarPath; }
    public void setGambarPath(String gambarPath) { this.gambarPath = gambarPath; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** true kalau produk lagi promo aktif (ada harga_promo & sekarang di antara promo_mulai - promo_selesai). */
    public boolean isPromoActive() {
        if (hargaPromo == null) return false;
        long now = System.currentTimeMillis();
        boolean afterStart = promoMulai == null || promoMulai.getTime() <= now;
        boolean beforeEnd = promoSelesai == null || promoSelesai.getTime() >= now;
        return afterStart && beforeEnd;
    }

    /** Harga efektif yang harus dibayar user: harga promo kalau lagi aktif, harga normal kalau tidak. */
    public BigDecimal getHargaEfektif() {
        return isPromoActive() ? hargaPromo : harga;
    }
}
