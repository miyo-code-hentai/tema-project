package com.tema.common.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * DTO gabungan Product + nama toko + nama kategori + rata-rata rating + info promo.
 * Dipakai untuk list/browse produk supaya tidak perlu query berkali-kali per baris.
 * Bukan representasi tabel database.
 */
public class ProductSummary {
    private int id;
    private String nama;
    private BigDecimal harga;
    private BigDecimal hargaPromo;
    private Timestamp promoMulai;
    private Timestamp promoSelesai;
    private int stok;
    private String gambarPath;
    private String deskripsi;
    private int merchantId;
    private String namaToko;
    private int categoryId;
    private String namaKategori;
    private double avgRating;
    private int ratingCount;

    public ProductSummary() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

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

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public int getMerchantId() { return merchantId; }
    public void setMerchantId(int merchantId) { this.merchantId = merchantId; }

    public String getNamaToko() { return namaToko; }
    public void setNamaToko(String namaToko) { this.namaToko = namaToko; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public boolean isPromoActive() {
        if (hargaPromo == null) return false;
        long now = System.currentTimeMillis();
        boolean afterStart = promoMulai == null || promoMulai.getTime() <= now;
        boolean beforeEnd = promoSelesai == null || promoSelesai.getTime() >= now;
        return afterStart && beforeEnd;
    }

    /** Harga yang harus dibayar sekarang: harga promo kalau aktif, harga normal kalau tidak. */
    public BigDecimal getHargaEfektif() {
        return isPromoActive() ? hargaPromo : harga;
    }
}
