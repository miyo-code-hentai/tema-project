package com.tema.common.db;

import com.tema.common.config.AppConfig;

/**
 * Konfigurasi koneksi database. Nilai diambil lewat AppConfig, yang berarti
 * bisa di-override tanpa rebuild lewat file config/application.properties
 * di working directory. Lihat README bagian "Konfigurasi" untuk detail.
 */
public class DBConfig {
    public static final String HOST = AppConfig.get("db.host", "localhost");
    public static final int PORT = AppConfig.getInt("db.port", 3306);
    public static final String DB_NAME = AppConfig.get("db.name", "tema_db");
    public static final String USER = AppConfig.get("db.user", "tema_app");
    public static final String PASSWORD = AppConfig.get("db.password", "tema123");

    public static final int POOL_MAX_SIZE = AppConfig.getInt("db.pool.maxSize", 10);
    public static final int POOL_MIN_IDLE = AppConfig.getInt("db.pool.minIdle", 2);

    public static String getUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
                + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    }
}
