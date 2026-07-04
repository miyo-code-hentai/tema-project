package com.tema.admin.ui;

import com.tema.common.model.Admin;
import com.tema.common.util.ThemeManager;

import javax.swing.*;

public class MainFrame extends JFrame {

    private final Admin admin;

    public MainFrame(Admin admin) {
        this.admin = admin;

        setTitle("TeMa Admin - " + admin.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", new DashboardPanel());
        tabbedPane.addTab("Kategori Master", new CategoryManagePanel());
        tabbedPane.addTab("User & Merchant", new UserMerchantManagePanel());
        tabbedPane.addTab("Transaksi TeMa Pay", new TransactionMonitorPanel());
        tabbedPane.addTab("Moderasi Review", new ReviewModerationPanel());

        setContentPane(tabbedPane);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu akunMenu = new JMenu("Akun");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        akunMenu.add(logoutItem);

        JMenu tampilanMenu = new JMenu("Tampilan");
        JMenuItem toggleThemeItem = new JMenuItem("Ganti Light/Dark");
        toggleThemeItem.addActionListener(e -> ThemeManager.toggle());
        tampilanMenu.add(toggleThemeItem);

        menuBar.add(akunMenu);
        menuBar.add(tampilanMenu);
        return menuBar;
    }
}
