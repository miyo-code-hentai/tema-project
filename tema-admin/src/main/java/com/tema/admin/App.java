package com.tema.admin;

import com.tema.common.util.ThemeManager;
import com.tema.admin.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        ThemeManager.applySavedTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
