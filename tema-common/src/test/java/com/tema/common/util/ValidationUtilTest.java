package com.tema.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void email_valid_diterima() {
        assertTrue(ValidationUtil.isValidEmail("udin@example.com"));
        assertTrue(ValidationUtil.isValidEmail("udin.dev+test@mail.co.id"));
    }

    @Test
    void email_tanpa_at_ditolak() {
        assertFalse(ValidationUtil.isValidEmail("udin.example.com"));
    }

    @Test
    void email_null_ditolak() {
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    void username_valid_3sampai20_karakter_diterima() {
        assertTrue(ValidationUtil.isValidUsername("udin_123"));
    }

    @Test
    void username_terlalu_pendek_ditolak() {
        assertFalse(ValidationUtil.isValidUsername("ab"));
    }

    @Test
    void username_dengan_spasi_ditolak() {
        assertFalse(ValidationUtil.isValidUsername("udin keren"));
    }

    @Test
    void password_minimal_6_karakter() {
        assertTrue(ValidationUtil.isValidPassword("123456"));
        assertFalse(ValidationUtil.isValidPassword("12345"));
    }

    @Test
    void password_null_ditolak() {
        assertFalse(ValidationUtil.isValidPassword(null));
    }

    @Test
    void isNotEmpty_mendeteksi_string_kosong_dan_whitespace() {
        assertFalse(ValidationUtil.isNotEmpty(""));
        assertFalse(ValidationUtil.isNotEmpty("   "));
        assertFalse(ValidationUtil.isNotEmpty(null));
        assertTrue(ValidationUtil.isNotEmpty("ada isinya"));
    }
}
