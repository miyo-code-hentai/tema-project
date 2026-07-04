package com.tema.common.db;

/**
 * Konfigurasi koneksi database terpusat.
 * Ubah nilai di sini kalau host/nama db/user/password MySQL kamu beda.
 */
public class DBConfig {
    public static final String HOST = "localhost";
    public static final int    PORT = 3306;
    public static final String DB_NAME = "tema_db";

    // Sengaja tidak pakai root langsung — buat user khusus di MySQL (lihat README)
    // supaya aplikasi hanya punya akses ke database tema_db, bukan seluruh server.
    public static final String USER = "tema_app";
    public static final String PASSWORD = "tema123"; // samakan dengan password waktu CREATE USER

    public static String getUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
                + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    }
}
