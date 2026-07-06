package com.tema.common.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.Window;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Mengelola theme FlatLaf (Light/Dark) dan menyimpan preferensi user
 * ke file properties di folder home, supaya pilihan theme konsisten
 * setiap kali salah satu dari 3 aplikasi TeMa dibuka lagi.
 */
public class ThemeManager {

    private static final Logger log = LoggerFactory.getLogger(ThemeManager.class);

    public enum Theme { LIGHT, DARK }

    private static final Path CONFIG_DIR = Paths.get(System.getProperty("user.home"), ".tema");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("theme.properties");
    private static final String KEY_THEME = "theme";

    private ThemeManager() {}

    /** Panggil sekali di awal main(), sebelum bikin frame apapun. */
    public static void applySavedTheme() {
        apply(loadSavedTheme());
    }

    public static Theme loadSavedTheme() {
        Properties props = new Properties();
        if (Files.exists(CONFIG_FILE)) {
            try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                props.load(in);
                String val = props.getProperty(KEY_THEME, Theme.LIGHT.name());
                return Theme.valueOf(val);
            } catch (IOException | IllegalArgumentException e) {
                return Theme.LIGHT;
            }
        }
        return Theme.LIGHT;
    }

    public static void apply(Theme theme) {
        try {
            if (theme == Theme.DARK) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }
        } catch (UnsupportedLookAndFeelException e) {
            log.error("Gagal apply theme {}", theme, e);
        }
        save(theme);
    }

    /** Toggle theme lalu refresh semua window yang sedang terbuka. */
    public static void toggle() {
        Theme current = loadSavedTheme();
        Theme next = current == Theme.LIGHT ? Theme.DARK : Theme.LIGHT;
        apply(next);
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
        }
    }

    private static void save(Theme theme) {
        try {
            Files.createDirectories(CONFIG_DIR);
            Properties props = new Properties();
            props.setProperty(KEY_THEME, theme.name());
            try (OutputStream out = Files.newOutputStream(CONFIG_FILE)) {
                props.store(out, "TeMa theme preference");
            }
        } catch (IOException e) {
            log.error("Gagal menyimpan preferensi theme ke {}", CONFIG_FILE, e);
        }
    }
}
