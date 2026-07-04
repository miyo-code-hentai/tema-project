package com.tema.user.ui;

import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.User;
import com.tema.common.ui.TemaPayPanel;
import com.tema.common.util.ThemeManager;
import com.tema.user.cart.CartModel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final CartModel cartModel = new CartModel();
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private OrderHistoryPanel orderHistoryPanel;
    private int cartTabIndex;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle("TeMa - Beranda (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());
        buildTabs();
        setContentPane(tabbedPane);

        cartModel.addListener(this::updateCartTabTitle);
    }

    private void buildTabs() {
        BrowseProductPanel browsePanel = new BrowseProductPanel(currentUser, cartModel);
        orderHistoryPanel = new OrderHistoryPanel(currentUser);
        CartPanel cartPanel = new CartPanel(currentUser, cartModel, () -> {
            orderHistoryPanel.loadOrders();
            tabbedPane.setSelectedIndex(2); // pindah ke tab riwayat pesanan setelah checkout
        });
        TemaPayPanel temaPayPanel = new TemaPayPanel(OwnerType.USER, currentUser.getId(), true);
        ProfileEditPanel profilePanel = new ProfileEditPanel(currentUser);

        tabbedPane.addTab("Belanja", browsePanel);
        cartTabIndex = 1;
        tabbedPane.addTab("Keranjang", cartPanel);
        tabbedPane.addTab("Riwayat Pesanan", orderHistoryPanel);
        tabbedPane.addTab("TeMa Pay", temaPayPanel);
        tabbedPane.addTab("Profil", profilePanel);

        // Refresh tab lain saat berpindah, biar data selalu up-to-date
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 2) orderHistoryPanel.loadOrders();
            if (idx == 3) temaPayPanel.refresh();
        });
    }

    private void updateCartTabTitle() {
        int count = cartModel.getItemCount();
        tabbedPane.setTitleAt(cartTabIndex, count > 0 ? "Keranjang (" + count + ")" : "Keranjang");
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

    public User getCurrentUser() {
        return currentUser;
    }
}
