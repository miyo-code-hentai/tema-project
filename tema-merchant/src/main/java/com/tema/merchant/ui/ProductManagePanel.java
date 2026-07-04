package com.tema.merchant.ui;

import com.tema.common.dao.CategoryDAO;
import com.tema.common.dao.ProductDAO;
import com.tema.common.model.Category;
import com.tema.common.model.Merchant;
import com.tema.common.model.Product;
import com.tema.common.model.ProductSummary;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductManagePanel extends JPanel {

    private final Merchant merchant;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Nama", "Kategori", "Harga", "Stok", "Rating"}, 0) {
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
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadProducts());
        buttonRow.add(addButton);
        buttonRow.add(editButton);
        buttonRow.add(deleteButton);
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
                        BrowseHelper.formatRupiah(p.getHarga()), p.getStok(),
                        String.format("%.1f (%d)", p.getAvgRating(), p.getRatingCount())
                });
            }
        } catch (SQLException e) {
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

            JComboBox<Category> categoryCombo = new JComboBox<>(categories.toArray(new Category[0]));
            JTextField namaField = new JTextField(20);
            JTextArea deskripsiField = new JTextArea(3, 20);
            JTextField hargaField = new JTextField(20);
            JTextField stokField = new JTextField(20);
            JTextField gambarField = new JTextField(20);

            if (existing != null) {
                namaField.setText(existing.getNama());
                deskripsiField.setText(existing.getDeskripsi());
                hargaField.setText(existing.getHarga().toPlainString());
                stokField.setText(String.valueOf(existing.getStok()));
                gambarField.setText(existing.getGambarPath());
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).getId() == existing.getCategoryId()) {
                        categoryCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }

            JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
            form.add(new JLabel("Nama Produk")); form.add(namaField);
            form.add(new JLabel("Kategori")); form.add(categoryCombo);
            form.add(new JLabel("Deskripsi")); form.add(new JScrollPane(deskripsiField));
            form.add(new JLabel("Harga (Rp)")); form.add(hargaField);
            form.add(new JLabel("Stok")); form.add(stokField);
            form.add(new JLabel("Path Gambar")); form.add(gambarField);

            int result = JOptionPane.showConfirmDialog(this, form,
                    existing == null ? "Tambah Produk" : "Edit Produk", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            Product product = new Product();
            product.setMerchantId(merchant.getId());
            product.setCategoryId(((Category) categoryCombo.getSelectedItem()).getId());
            product.setNama(namaField.getText().trim());
            product.setDeskripsi(deskripsiField.getText().trim());
            product.setHarga(new BigDecimal(hargaField.getText().trim()));
            product.setStok(Integer.parseInt(stokField.getText().trim()));
            product.setGambarPath(gambarField.getText().trim());

            if (existing == null) {
                productDAO.create(product);
            } else {
                product.setId(existing.getId());
                productDAO.update(product);
            }
            loadProducts();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga/stok harus berupa angka.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan produk: " + e.getMessage());
        }
    }
}
