package com.tema.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hash_menghasilkan_string_berbeda_dari_password_asli() {
        String hash = PasswordUtil.hash("rahasia123");
        assertNotEquals("rahasia123", hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$"));
    }

    @Test
    void verify_password_benar_mengembalikan_true() {
        String hash = PasswordUtil.hash("rahasia123");
        assertTrue(PasswordUtil.verify("rahasia123", hash));
    }

    @Test
    void verify_password_salah_mengembalikan_false() {
        String hash = PasswordUtil.hash("rahasia123");
        assertFalse(PasswordUtil.verify("passwordSalah", hash));
    }

    @Test
    void verify_hash_rusak_tidak_melempar_exception() {
        assertFalse(PasswordUtil.verify("apapun", "hash-tidak-valid"));
    }

    @Test
    void dua_hash_dari_password_sama_tetap_berbeda_karena_salt_acak() {
        String hash1 = PasswordUtil.hash("samaSaja");
        String hash2 = PasswordUtil.hash("samaSaja");
        assertNotEquals(hash1, hash2, "BCrypt harus pakai salt acak tiap kali hash");
        // tapi keduanya tetap valid untuk password yang sama
        assertTrue(PasswordUtil.verify("samaSaja", hash1));
        assertTrue(PasswordUtil.verify("samaSaja", hash2));
    }
}
