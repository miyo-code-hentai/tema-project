package com.tema.admin.ui;

import com.tema.common.model.Admin;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.ui.TemaPayPanel;
import com.tema.common.util.ThemeManager;

import javax.swing.*;

public class MainFrame extends JFrame {

    private final Admin admin;

    public MainFrame(Admin admin) {
        this.admin = admin;

        setTitle("TeMa Admin - " + admin.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", new DashboardPanel());
        tabbedPane.addTab("Approval Merchant", new MerchantApprovalPanel(admin));
        tabbedPane.addTab("Kategori Master", new CategoryManagePanel(admin));
        tabbedPane.addTab("User & Merchant", new UserMerchantManagePanel(admin));
        tabbedPane.addTab("Transaksi TeMa Pay", new TransactionMonitorPanel());
        tabbedPane.addTab("TeMa Pay Platform", new TemaPayPanel(OwnerType.ADMIN, 0, false, null));
        tabbedPane.addTab("Moderasi Review", new ReviewModerationPanel(admin));
        tabbedPane.addTab("Pengumuman", new BroadcastAnnouncementPanel(admin));
        tabbedPane.addTab("Audit Log", new AuditLogPanel());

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
