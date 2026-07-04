package com.tema.user;

import com.tema.common.util.ThemeManager;
import com.tema.user.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Terapkan theme (light/dark) yang tersimpan sebelum UI apapun dibuat
        ThemeManager.applySavedTheme();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
