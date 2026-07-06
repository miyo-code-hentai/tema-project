package com.tema.common.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Menyediakan koneksi ke MySQL lewat connection pool (HikariCP), bukan
 * DriverManager.getConnection() langsung. Alasan: membuka koneksi baru
 * dari nol itu mahal (handshake TCP + autentikasi tiap kali); pool menjaga
 * sejumlah koneksi tetap terbuka dan dipakai ulang, jauh lebih cepat untuk
 * aplikasi yang sering query seperti TeMa.
 *
 * Semua DAO tetap tidak berubah caranya pakai class ini: panggil getConnection(),
 * lalu try-with-resources seperti biasa. Bedanya method close() sekarang
 * "mengembalikan" koneksi ke pool, bukan benar-benar menutup socket.
 */
public class DatabaseConnection {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DBConfig.getUrl());
        config.setUsername(DBConfig.USER);
        config.setPassword(DBConfig.PASSWORD);
        config.setMaximumPoolSize(DBConfig.POOL_MAX_SIZE);
        config.setMinimumIdle(DBConfig.POOL_MIN_IDLE);
        config.setPoolName("TeMaPool");
        dataSource = new HikariDataSource(config);
        log.info("HikariCP pool siap: maxSize={}, minIdle={}", DBConfig.POOL_MAX_SIZE, DBConfig.POOL_MIN_IDLE);
    }

    private DatabaseConnection() {
        // utility class, tidak boleh di-instantiate
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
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
