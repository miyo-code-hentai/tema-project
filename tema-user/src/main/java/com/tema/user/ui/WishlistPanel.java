package com.tema.user.ui;

import com.tema.common.dao.WishlistDAO;
import com.tema.common.model.ProductSummary;
import com.tema.common.model.User;
import com.tema.user.cart.CartModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class WishlistPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(WishlistPanel.class);

    private final User currentUser;
    private final CartModel cartModel;
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Produk", "Toko", "Harga", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<ProductSummary> currentItems;

    public WishlistPanel(User currentUser, CartModel cartModel) {
        this.currentUser = currentUser;
        this.cartModel = cartModel;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton detailButton = new JButton("Lihat Detail");
        detailButton.addActionListener(e -> openDetail());
        JButton removeButton = new JButton("Hapus dari Wishlist");
        removeButton.addActionListener(e -> removeSelected());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadWishlist());
        buttonRow.add(detailButton);
        buttonRow.add(removeButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadWishlist();
    }

    public void loadWishlist() {
        try {
            currentItems = wishlistDAO.findByUser(currentUser.getId());
            tableModel.setRowCount(0);
            for (ProductSummary p : currentItems) {
                tableModel.addRow(new Object[]{
                        p.getNama(), p.getNamaToko(), BrowseProductPanel.formatRupiah(p.getHargaEfektif()), p.getStok()
                });
            }
        } catch (SQLException e) {
            log.error("Gagal memuat wishlist", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat wishlist: " + e.getMessage());
        }
    }

    private void openDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu.");
            return;
        }
        ProductSummary selected = currentItems.get(row);
        ProductDetailDialog dialog = new ProductDetailDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), currentUser, selected, cartModel);
        dialog.setVisible(true);
        loadWishlist();
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        ProductSummary selected = currentItems.get(row);
        try {
            wishlistDAO.remove(currentUser.getId(), selected.getId());
            loadWishlist();
        } catch (SQLException e) {
            log.error("Gagal menghapus wishlist", e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus dari wishlist: " + e.getMessage());
        }
    }
}
