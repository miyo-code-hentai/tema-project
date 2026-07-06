package com.tema.user.ui;

import com.tema.common.dao.NotificationDAO;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.User;
import com.tema.common.ui.TemaPayPanel;
import com.tema.common.util.ThemeManager;
import com.tema.user.cart.CartModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.sql.SQLException;

public class MainFrame extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(MainFrame.class);

    private final User currentUser;
    private final CartModel cartModel = new CartModel();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private OrderHistoryPanel orderHistoryPanel;
    private WishlistPanel wishlistPanel;
    private NotificationPanel notificationPanel;
    private int cartTabIndex;
    private int notifTabIndex;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle("TeMa - Beranda (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());
        buildTabs();
        setContentPane(tabbedPane);

        cartModel.addListener(this::updateCartTabTitle);
        updateNotifTabTitle();
    }

    private void buildTabs() {
        BrowseProductPanel browsePanel = new BrowseProductPanel(currentUser, cartModel);
        wishlistPanel = new WishlistPanel(currentUser, cartModel);
        orderHistoryPanel = new OrderHistoryPanel(currentUser);
        CartPanel cartPanel = new CartPanel(currentUser, cartModel, () -> {
            orderHistoryPanel.loadOrders();
            tabbedPane.setSelectedIndex(3); // pindah ke tab riwayat pesanan setelah checkout
        });
        TemaPayPanel temaPayPanel = new TemaPayPanel(OwnerType.USER, currentUser.getId(), true, currentUser.getId());
        BillPaymentPanel billPaymentPanel = new BillPaymentPanel(currentUser);
        AddressManagePanel addressPanel = new AddressManagePanel(currentUser);
        notificationPanel = new NotificationPanel(currentUser, this::updateNotifTabTitle);
        ProfileEditPanel profilePanel = new ProfileEditPanel(currentUser);

        tabbedPane.addTab("Belanja", browsePanel);
        tabbedPane.addTab("Wishlist", wishlistPanel);
        cartTabIndex = 2;
        tabbedPane.addTab("Keranjang", cartPanel);
        tabbedPane.addTab("Riwayat Pesanan", orderHistoryPanel);
        tabbedPane.addTab("TeMa Pay", temaPayPanel);
        tabbedPane.addTab("Bayar Tagihan", billPaymentPanel);
        tabbedPane.addTab("Alamat", addressPanel);
        notifTabIndex = 7;
        tabbedPane.addTab("Notifikasi", notificationPanel);
        tabbedPane.addTab("Profil", profilePanel);

        // Refresh tab lain saat berpindah, biar data selalu up-to-date
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1) wishlistPanel.loadWishlist();
            if (idx == 3) orderHistoryPanel.loadOrders();
            if (idx == 4) temaPayPanel.refresh();
            if (idx == notifTabIndex) notificationPanel.loadNotifications();
        });
    }

    private void updateCartTabTitle() {
        int count = cartModel.getItemCount();
        tabbedPane.setTitleAt(cartTabIndex, count > 0 ? "Keranjang (" + count + ")" : "Keranjang");
    }

    private void updateNotifTabTitle() {
        try {
            int unread = notificationDAO.countUnread(currentUser.getId());
            tabbedPane.setTitleAt(notifTabIndex, unread > 0 ? "Notifikasi (" + unread + ")" : "Notifikasi");
        } catch (SQLException e) {
            log.error("Gagal hitung notifikasi belum dibaca untuk userId={}", currentUser.getId(), e);
        }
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
