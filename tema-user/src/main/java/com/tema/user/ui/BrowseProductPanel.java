package com.tema.user.ui;

import com.tema.common.dao.CategoryDAO;
import com.tema.common.dao.ProductDAO;
import com.tema.common.model.Category;
import com.tema.common.model.ProductSummary;
import com.tema.common.model.User;
import com.tema.user.cart.CartModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BrowseProductPanel extends JPanel {

    private final User currentUser;
    private final CartModel cartModel;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ---- Checkbox filter kategori (multi-select) ----
    private final JPanel categoryCheckboxPanel = new JPanel();
    private final Map<Integer, JCheckBox> categoryCheckboxes = new LinkedHashMap<>();

    // ---- Toggle button filter stok tersedia ----
    private final JToggleButton onlyAvailableToggle = new JToggleButton("Hanya yang Tersedia");

    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Produk", "Toko", "Kategori", "Harga", "Rating", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<ProductSummary> currentResults;

    public BrowseProductPanel(User currentUser, CartModel cartModel) {
        this.currentUser = currentUser;
        this.cartModel = cartModel;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---- Baris atas: search + toggle ----
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.add(new JLabel("Cari:"));
        topRow.add(searchField);
        JButton searchButton = new JButton("Cari");
        searchButton.addActionListener(e -> loadProducts());
        topRow.add(searchButton);

        onlyAvailableToggle.setToolTipText("Kalau aktif, produk dengan stok 0 disembunyikan");
        onlyAvailableToggle.addActionListener(e -> loadProducts());
        topRow.add(onlyAvailableToggle);

        // ---- Panel kiri: checkbox kategori ----
        categoryCheckboxPanel.setLayout(new BoxLayout(categoryCheckboxPanel, BoxLayout.Y_AXIS));
        JScrollPane categoryScroll = new JScrollPane(categoryCheckboxPanel);
        categoryScroll.setBorder(BorderFactory.createTitledBorder("Kategori"));
        categoryScroll.setPreferredSize(new Dimension(180, 0));

        JButton detailButton = new JButton("Lihat Detail Produk");
        detailButton.addActionListener(e -> openDetail());

        add(topRow, BorderLayout.NORTH);
        add(categoryScroll, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(detailButton, BorderLayout.SOUTH);

        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        loadCategories();
        loadProducts();
    }

    private void loadCategories() {
        categoryCheckboxPanel.removeAll();
        categoryCheckboxes.clear();
        try {
            for (Category c : categoryDAO.findAll()) {
                JCheckBox checkBox = new JCheckBox(c.getNamaKategori());
                checkBox.addActionListener(e -> loadProducts());
                categoryCheckboxes.put(c.getId(), checkBox);
                categoryCheckboxPanel.add(checkBox);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori: " + e.getMessage());
        }
        categoryCheckboxPanel.revalidate();
        categoryCheckboxPanel.repaint();
    }

    private void loadProducts() {
        try {
            List<Integer> selectedCategoryIds = new ArrayList<>();
            for (Map.Entry<Integer, JCheckBox> entry : categoryCheckboxes.entrySet()) {
                if (entry.getValue().isSelected()) selectedCategoryIds.add(entry.getKey());
            }
            // kalau tidak ada checkbox yang dicentang, artinya tampilkan semua kategori
            currentResults = productDAO.browse(selectedCategoryIds, searchField.getText(), onlyAvailableToggle.isSelected());

            tableModel.setRowCount(0);
            for (ProductSummary p : currentResults) {
                tableModel.addRow(new Object[]{
                        p.getNama(), p.getNamaToko(), p.getNamaKategori(),
                        formatRupiah(p.getHarga()),
                        String.format("%.1f (%d)", p.getAvgRating(), p.getRatingCount()),
                        p.getStok()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + e.getMessage());
        }
    }

    private void openDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu.");
            return;
        }
        ProductSummary selected = currentResults.get(row);
        ProductDetailDialog dialog = new ProductDetailDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), currentUser, selected, cartModel);
        dialog.setVisible(true);
        loadProducts(); // refresh rating rata-rata kalau ada review baru
    }

    public static String formatRupiah(BigDecimal value) {
        return "Rp " + String.format("%,.0f", value).replace(',', '.');
    }
}
