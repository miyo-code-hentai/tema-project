package com.tema.merchant.ui;

import com.tema.common.model.Merchant;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.User;
import com.tema.common.ui.TemaPayPanel;
import com.tema.common.util.ThemeManager;

import javax.swing.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final Merchant merchant;

    public MainFrame(User currentUser, Merchant merchant) {
        this.currentUser = currentUser;
        this.merchant = merchant;

        setTitle("TeMa Merchant - " + merchant.getNamaToko());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Produk", new ProductManagePanel(merchant));
        tabbedPane.addTab("Pesanan Masuk", new OrdersManagePanel(merchant));
        tabbedPane.addTab("Dashboard", new DashboardPanel(merchant));
        tabbedPane.addTab("Ulasan", new ReviewsViewPanel(merchant));
        tabbedPane.addTab("TeMa Pay", new TemaPayPanel(OwnerType.MERCHANT, merchant.getId(), false, merchant.getUserId()));
        tabbedPane.addTab("Profil", new ProfileEditPanel(currentUser, merchant));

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
