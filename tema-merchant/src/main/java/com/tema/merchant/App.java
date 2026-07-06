package com.tema.merchant;

import com.tema.common.util.ThemeManager;
import com.tema.merchant.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        ThemeManager.applySavedTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
