package com.tema.merchant.ui;

import com.tema.common.dao.CategoryDAO;
import com.tema.common.dao.ProductDAO;
import com.tema.common.model.Category;
import com.tema.common.model.Merchant;
import com.tema.common.model.Product;
import com.tema.common.model.ProductSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ProductManagePanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(ProductManagePanel.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Merchant merchant;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Nama", "Kategori", "Harga", "Promo?", "Stok", "Rating"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<ProductSummary> currentProducts;

    public ProductManagePanel(Merchant merchant) {
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Tambah Produk");
        addButton.addActionListener(e -> openForm(null));
        JButton editButton = new JButton("Edit Produk");
        editButton.addActionListener(e -> editSelected());
        JButton deleteButton = new JButton("Hapus Produk");
        deleteButton.addActionListener(e -> deleteSelected());
        JButton promoButton = new JButton("Atur Promo");
        promoButton.addActionListener(e -> openPromoForm());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadProducts());
        buttonRow.add(addButton);
        buttonRow.add(editButton);
        buttonRow.add(deleteButton);
        buttonRow.add(promoButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadProducts();
    }

    public void loadProducts() {
        try {
            currentProducts = productDAO.findByMerchant(merchant.getId());
            tableModel.setRowCount(0);
            for (ProductSummary p : currentProducts) {
                tableModel.addRow(new Object[]{
                        p.getNama(), p.getNamaKategori(),
                        BrowseHelper.formatRupiah(p.getHarga()),
                        p.isPromoActive() ? "Aktif: " + BrowseHelper.formatRupiah(p.getHargaPromo()) : "-",
                        p.getStok(),
                        String.format("%.1f (%d)", p.getAvgRating(), p.getRatingCount())
                });
            }
        } catch (SQLException e) {
            log.error("Gagal memuat produk merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + e.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu.");
            return;
        }
        openForm(currentProducts.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu.");
            return;
        }
        ProductSummary p = currentProducts.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus produk '" + p.getNama() + "'?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            productDAO.delete(p.getId(), merchant.getId());
            loadProducts();
        } catch (SQLException e) {
            log.error("Gagal menghapus produk id={}", p.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void openForm(ProductSummary existing) {
        try {
            List<Category> categories = categoryDAO.findAll();
            if (categories.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Belum ada kategori. Minta admin buat kategori dulu.");
                return;
            }

            ProductFormDialog dialog = new ProductFormDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), categories, existing);
            dialog.setVisible(true); // modal, blocking sampai ditutup

            if (!dialog.isConfirmed()) return;

            Product product = new Product();
            product.setMerchantId(merchant.getId());
            product.setCategoryId(dialog.getSelectedCategory().getId());
            product.setNama(dialog.getNama());
            product.setDeskripsi(dialog.getDeskripsi());
            product.setHarga(dialog.getHarga());
            product.setStok(dialog.getStok());
            product.setGambarPath(dialog.getGambarPath());

            if (existing == null) {
                productDAO.create(product);
            } else {
                product.setId(existing.getId());
                productDAO.update(product);
            }
            loadProducts();

        } catch (SQLException e) {
            log.error("Gagal menyimpan produk merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan produk: " + e.getMessage());
        }
    }

    private void openPromoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu.");
            return;
        }
        ProductSummary existing = currentProducts.get(row);

        JTextField hargaPromoField = new JTextField(20);
        JTextField mulaiField = new JTextField(20);
        JTextField selesaiField = new JTextField(20);

        if (existing.getHargaPromo() != null) hargaPromoField.setText(existing.getHargaPromo().toPlainString());
        if (existing.getPromoMulai() != null) mulaiField.setText(existing.getPromoMulai().toLocalDateTime().format(DATE_FORMAT));
        if (existing.getPromoSelesai() != null) selesaiField.setText(existing.getPromoSelesai().toLocalDateTime().format(DATE_FORMAT));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Harga Promo (Rp) — kosongkan untuk hapus promo:"));
        form.add(hargaPromoField);
        form.add(new JLabel("Mulai (yyyy-MM-dd HH:mm) — kosongkan = langsung aktif:"));
        form.add(mulaiField);
        form.add(new JLabel("Selesai (yyyy-MM-dd HH:mm) — kosongkan = tanpa batas:"));
        form.add(selesaiField);

        int result = JOptionPane.showConfirmDialog(this, form, "Atur Promo: " + existing.getNama(),
                JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            BigDecimal hargaPromo = hargaPromoField.getText().trim().isEmpty()
                    ? null : new BigDecimal(hargaPromoField.getText().trim());
            Timestamp mulai = parseDateTimeOrNull(mulaiField.getText().trim());
            Timestamp selesai = parseDateTimeOrNull(selesaiField.getText().trim());

            if (hargaPromo != null && hargaPromo.compareTo(existing.getHarga()) >= 0) {
                JOptionPane.showMessageDialog(this, "Harga promo harus lebih murah dari harga normal.");
                return;
            }

            productDAO.setPromo(existing.getId(), merchant.getId(), hargaPromo, mulai, selesai);
            loadProducts();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga promo harus berupa angka.");
        } catch (DateTimeParseException dtpe) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah, pakai yyyy-MM-dd HH:mm (contoh: 2026-07-10 00:00).");
        } catch (SQLException e) {
            log.error("Gagal mengatur promo produk id={}", existing.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal mengatur promo: " + e.getMessage());
        }
    }

    private Timestamp parseDateTimeOrNull(String text) {
        if (text == null || text.isEmpty()) return null;
        return Timestamp.valueOf(LocalDateTime.parse(text, DATE_FORMAT));
    }
}
