package com.tema.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loader konfigurasi terpusat. Urutan prioritas nilai (yang belakangan menimpa yang duluan):
 *   1. application.properties yang di-bundle di dalam jar (default/fallback)
 *   2. config/application.properties di working directory tempat aplikasi dijalankan
 *      (TIDAK perlu rebuild project kalau cuma ganti kredensial DB, misalnya)
 *
 * Ini dipakai supaya kredensial database tidak hardcode di source code Java.
 */
public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);
    private static final Properties props = new Properties();

    static {
        // 1. Muat default dari classpath (dalam jar)
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
                log.info("Konfigurasi default dimuat dari classpath application.properties");
            } else {
                log.warn("application.properties tidak ditemukan di classpath, memakai nilai kosong.");
            }
        } catch (IOException e) {
            log.error("Gagal memuat application.properties dari classpath", e);
        }

        // 2. Timpa dengan file eksternal kalau ada (config/application.properties)
        Path externalPath = Paths.get("config", "application.properties");
        if (Files.exists(externalPath)) {
            try (InputStream in = Files.newInputStream(externalPath)) {
                Properties external = new Properties();
                external.load(in);
                props.putAll(external);
                log.info("Konfigurasi eksternal dimuat dan menimpa default: {}", externalPath.toAbsolutePath());
            } catch (IOException e) {
                log.error("Gagal memuat konfigurasi eksternal di {}", externalPath, e);
            }
        }
    }

    private AppConfig() {}

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(props.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            log.warn("Nilai konfigurasi '{}' bukan angka, pakai default {}", key, defaultValue);
            return defaultValue;
        }
    }
}
