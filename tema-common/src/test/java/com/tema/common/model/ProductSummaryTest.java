package com.tema.common.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ProductSummaryTest {

    private ProductSummary buildProduct(BigDecimal harga, BigDecimal hargaPromo,
                                         Timestamp mulai, Timestamp selesai) {
        ProductSummary p = new ProductSummary();
        p.setHarga(harga);
        p.setHargaPromo(hargaPromo);
        p.setPromoMulai(mulai);
        p.setPromoSelesai(selesai);
        return p;
    }

    @Test
    void tanpa_harga_promo_tidak_dianggap_promo_aktif() {
        ProductSummary p = buildProduct(new BigDecimal("100000"), null, null, null);
        assertFalse(p.isPromoActive());
        assertEquals(new BigDecimal("100000"), p.getHargaEfektif());
    }

    @Test
    void harga_promo_tanpa_batas_tanggal_selalu_aktif() {
        ProductSummary p = buildProduct(new BigDecimal("100000"), new BigDecimal("80000"), null, null);
        assertTrue(p.isPromoActive());
        assertEquals(new BigDecimal("80000"), p.getHargaEfektif());
    }

    @Test
    void promo_yang_belum_mulai_tidak_dianggap_aktif() {
        Timestamp mulaiBesok = Timestamp.valueOf(LocalDateTime.now().plusDays(1));
        ProductSummary p = buildProduct(new BigDecimal("100000"), new BigDecimal("80000"), mulaiBesok, null);
        assertFalse(p.isPromoActive());
        assertEquals(new BigDecimal("100000"), p.getHargaEfektif());
    }

    @Test
    void promo_yang_sudah_lewat_tidak_dianggap_aktif() {
        Timestamp selesaiKemarin = Timestamp.valueOf(LocalDateTime.now().minusDays(1));
        ProductSummary p = buildProduct(new BigDecimal("100000"), new BigDecimal("80000"), null, selesaiKemarin);
        assertFalse(p.isPromoActive());
    }

    @Test
    void promo_yang_sedang_berjalan_dianggap_aktif() {
        Timestamp mulaiKemarin = Timestamp.valueOf(LocalDateTime.now().minusDays(1));
        Timestamp selesaiBesok = Timestamp.valueOf(LocalDateTime.now().plusDays(1));
        ProductSummary p = buildProduct(new BigDecimal("100000"), new BigDecimal("80000"), mulaiKemarin, selesaiBesok);
        assertTrue(p.isPromoActive());
        assertEquals(new BigDecimal("80000"), p.getHargaEfektif());
    }
}
