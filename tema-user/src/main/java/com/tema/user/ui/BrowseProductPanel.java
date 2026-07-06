package com.tema.user.ui;

import com.tema.common.dao.CategoryDAO;
import com.tema.common.dao.ProductDAO;
import com.tema.common.dao.ProductDAO.SortOption;
import com.tema.common.model.Category;
import com.tema.common.model.PageResult;
import com.tema.common.model.ProductSummary;
import com.tema.common.model.User;
import com.tema.user.cart.CartModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private static final Logger log = LoggerFactory.getLogger(BrowseProductPanel.class);
    private static final int PAGE_SIZE = 10;

    private final User currentUser;
    private final CartModel cartModel;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ---- Checkbox filter kategori (multi-select) ----
    private final JPanel categoryCheckboxPanel = new JPanel();
    private final Map<Integer, JCheckBox> categoryCheckboxes = new LinkedHashMap<>();

    // ---- Toggle button filter stok tersedia ----
    private final JToggleButton onlyAvailableToggle = new JToggleButton("Hanya yang Tersedia");

    // ---- Filter harga & sort ----
    private final JTextField minPriceField = new JTextField(8);
    private final JTextField maxPriceField = new JTextField(8);
    private final JComboBox<SortOption> sortCombo = new JComboBox<>(SortOption.values());

    private final JTextField searchField = new JTextField(15);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Produk", "Toko", "Kategori", "Harga", "Rating", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<ProductSummary> currentResults;

    // ---- Pagination ----
    private int currentPage = 1;
    private final JLabel pageLabel = new JLabel();
    private final JButton prevPageButton = new JButton("<< Sebelumnya");
    private final JButton nextPageButton = new JButton("Berikutnya >>");

    public BrowseProductPanel(User currentUser, CartModel cartModel) {
        this.currentUser = currentUser;
        this.cartModel = cartModel;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---- Baris atas: search + rentang harga + sort + toggle ----
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.add(new JLabel("Cari:"));
        topRow.add(searchField);
        topRow.add(new JLabel("Harga Min:"));
        topRow.add(minPriceField);
        topRow.add(new JLabel("Maks:"));
        topRow.add(maxPriceField);
        topRow.add(new JLabel("Urutkan:"));
        sortCombo.setRenderer(new SortOptionRenderer());
        topRow.add(sortCombo);
        JButton searchButton = new JButton("Cari");
        searchButton.addActionListener(e -> { currentPage = 1; loadProducts(); });
        topRow.add(searchButton);

        onlyAvailableToggle.setToolTipText("Kalau aktif, produk dengan stok 0 disembunyikan");
        onlyAvailableToggle.addActionListener(e -> { currentPage = 1; loadProducts(); });
        topRow.add(onlyAvailableToggle);

        // ---- Panel kiri: checkbox kategori ----
        categoryCheckboxPanel.setLayout(new BoxLayout(categoryCheckboxPanel, BoxLayout.Y_AXIS));
        JScrollPane categoryScroll = new JScrollPane(categoryCheckboxPanel);
        categoryScroll.setBorder(BorderFactory.createTitledBorder("Kategori"));
        categoryScroll.setPreferredSize(new Dimension(180, 0));

        // ---- Bawah: tombol detail + pagination ----
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JButton detailButton = new JButton("Lihat Detail Produk");
        detailButton.addActionListener(e -> openDetail());

        JPanel paginationRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        prevPageButton.addActionListener(e -> { if (currentPage > 1) { currentPage--; loadProducts(); } });
        nextPageButton.addActionListener(e -> { currentPage++; loadProducts(); });
        paginationRow.add(prevPageButton);
        paginationRow.add(pageLabel);
        paginationRow.add(nextPageButton);

        bottomPanel.add(detailButton, BorderLayout.WEST);
        bottomPanel.add(paginationRow, BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);
        add(categoryScroll, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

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
                checkBox.addActionListener(e -> { currentPage = 1; loadProducts(); });
                categoryCheckboxes.put(c.getId(), checkBox);
                categoryCheckboxPanel.add(checkBox);
            }
        } catch (SQLException e) {
            log.error("Gagal memuat kategori", e);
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

            BigDecimal minPrice = parsePriceOrNull(minPriceField.getText());
            BigDecimal maxPrice = parsePriceOrNull(maxPriceField.getText());
            SortOption sort = (SortOption) sortCombo.getSelectedItem();

            PageResult<ProductSummary> pageResult = productDAO.browsePaged(
                    selectedCategoryIds, searchField.getText(), onlyAvailableToggle.isSelected(),
                    minPrice, maxPrice, sort, currentPage, PAGE_SIZE);

            currentResults = pageResult.getItems();
            tableModel.setRowCount(0);
            for (ProductSummary p : currentResults) {
                String hargaDisplay = p.isPromoActive()
                        ? "PROMO " + formatRupiah(p.getHargaPromo()) + " (dari " + formatRupiah(p.getHarga()) + ")"
                        : formatRupiah(p.getHarga());
                tableModel.addRow(new Object[]{
                        p.getNama(), p.getNamaToko(), p.getNamaKategori(),
                        hargaDisplay,
                        String.format("%.1f (%d)", p.getAvgRating(), p.getRatingCount()),
                        p.getStok()
                });
            }

            pageLabel.setText("Halaman " + pageResult.getPage() + " / " + pageResult.getTotalPages()
                    + " (" + pageResult.getTotalItems() + " produk)");
            prevPageButton.setEnabled(pageResult.hasPreviousPage());
            nextPageButton.setEnabled(pageResult.hasNextPage());

        } catch (SQLException e) {
            log.error("Gagal memuat produk", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + e.getMessage());
        }
    }

    private BigDecimal parsePriceOrNull(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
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

    private static class SortOptionRenderer extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                        boolean isSelected, boolean cellHasFocus) {
            String label = switch ((SortOption) value) {
                case TERBARU -> "Terbaru";
                case HARGA_TERMURAH -> "Harga Termurah";
                case HARGA_TERMAHAL -> "Harga Termahal";
                case RATING_TERTINGGI -> "Rating Tertinggi";
            };
            return super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
        }
    }
}
