package com.tema.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Helper untuk membuka koneksi baru ke MySQL.
 * Dipakai oleh semua DAO. Setiap DAO membuka & menutup koneksinya sendiri
 * lewat try-with-resources supaya tidak ada connection leak.
 */
public class DatabaseConnection {

    private DatabaseConnection() {
        // utility class, tidak boleh di-instantiate
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DBConfig.getUrl(),
                DBConfig.USER,
                DBConfig.PASSWORD
        );
    }

    /** Tes cepat koneksi database, berguna untuk debugging awal. */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Koneksi ke database BERHASIL: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi ke database GAGAL: " + e.getMessage());
        }
    }
}
