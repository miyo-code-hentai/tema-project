package com.tema.common.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageResultTest {

    @Test
    void totalPages_dibulatkan_ke_atas() {
        PageResult<String> page = new PageResult<>(List.of("a", "b"), 1, 10, 25);
        assertEquals(3, page.getTotalPages()); // 25 item, 10 per halaman -> 3 halaman
    }

    @Test
    void hasNextPage_dan_hasPreviousPage_bekerja_di_halaman_tengah() {
        PageResult<String> page = new PageResult<>(List.of("a"), 2, 10, 25);
        assertTrue(page.hasNextPage());
        assertTrue(page.hasPreviousPage());
    }

    @Test
    void halaman_pertama_tidak_punya_halaman_sebelumnya() {
        PageResult<String> page = new PageResult<>(List.of("a"), 1, 10, 25);
        assertFalse(page.hasPreviousPage());
        assertTrue(page.hasNextPage());
    }

    @Test
    void halaman_terakhir_tidak_punya_halaman_berikutnya() {
        PageResult<String> page = new PageResult<>(List.of("a"), 3, 10, 25);
        assertFalse(page.hasNextPage());
    }

    @Test
    void totalItems_nol_tetap_menghasilkan_minimal_1_halaman() {
        PageResult<String> page = new PageResult<>(List.of(), 1, 10, 0);
        assertEquals(1, page.getTotalPages());
    }
}
