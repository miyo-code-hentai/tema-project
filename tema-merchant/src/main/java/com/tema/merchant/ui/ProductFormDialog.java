package com.tema.merchant.ui;

import com.tema.common.model.Category;
import com.tema.common.model.ProductSummary;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Form tambah/edit produk, sengaja didesain sebagai persegi panjang HORIZONTAL
 * (lebar > tinggi) alih-alih daftar field vertikal panjang ke bawah — supaya
 * muat penuh di layar laptop tanpa perlu scroll. Field dibagi 2 kolom:
 * kolom kiri untuk data ringkas (nama, kategori, harga, stok), kolom kanan
 * untuk data yang butuh ruang lebih (deskripsi, path gambar).
 */
public class ProductFormDialog extends JDialog {

    private final JComboBox<Category> categoryCombo;
    private final JTextField namaField = new JTextField();
    private final JTextField hargaField = new JTextField();
    private final JTextField stokField = new JTextField();
    private final JTextArea deskripsiField = new JTextArea();
    private final JTextField gambarField = new JTextField();
    private final JLabel statusLabel = new JLabel(" ");

    private boolean confirmed = false;

    public ProductFormDialog(Frame owner, List<Category> categories, ProductSummary existing) {
        super(owner, existing == null ? "Tambah Produk" : "Edit Produk", true);
        categoryCombo = new JComboBox<>(categories.toArray(new Category[0]));

        // Persegi panjang horizontal: lebar jauh lebih besar dari tinggi
        setSize(760, 420);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel columns = new JPanel(new GridLayout(1, 2, 24, 0));
        columns.add(buildLeftColumn());
        columns.add(buildRightColumn());

        root.add(columns, BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        if (existing != null) fillFromExisting(existing);
    }

    private JPanel buildLeftColumn() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Info Utama"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridx = 0;
        int row = 0;

        gbc.gridy = row++; panel.add(new JLabel("Nama Produk"), gbc);
        gbc.gridy = row++; panel.add(namaField, gbc);

        gbc.gridy = row++; panel.add(new JLabel("Kategori"), gbc);
        gbc.gridy = row++; panel.add(categoryCombo, gbc);

        gbc.gridy = row++; panel.add(new JLabel("Harga (Rp)"), gbc);
        gbc.gridy = row++; panel.add(hargaField, gbc);

        gbc.gridy = row++; panel.add(new JLabel("Stok"), gbc);
        gbc.gridy = row++; panel.add(stokField, gbc);

        return panel;
    }

    private JPanel buildRightColumn() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Detail Tambahan"));

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(new JLabel("Deskripsi"), BorderLayout.NORTH);
        deskripsiField.setLineWrap(true);
        deskripsiField.setWrapStyleWord(true);
        top.add(new JScrollPane(deskripsiField), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.add(new JLabel("Path Gambar"), BorderLayout.NORTH);
        bottom.add(gambarField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        statusLabel.setForeground(Color.RED);
        footer.add(statusLabel, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = new JButton("Batal");
        cancelButton.addActionListener(e -> dispose());
        JButton saveButton = new JButton("Simpan");
        saveButton.addActionListener(e -> onSave());
        buttons.add(cancelButton);
        buttons.add(saveButton);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    private void fillFromExisting(ProductSummary existing) {
        namaField.setText(existing.getNama());
        deskripsiField.setText(existing.getDeskripsi());
        hargaField.setText(existing.getHarga().toPlainString());
        stokField.setText(String.valueOf(existing.getStok()));
        gambarField.setText(existing.getGambarPath());
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).getId() == existing.getCategoryId()) {
                categoryCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        if (namaField.getText().trim().isEmpty()) {
            statusLabel.setText("Nama produk wajib diisi.");
            return;
        }
        try {
            new BigDecimal(hargaField.getText().trim());
            Integer.parseInt(stokField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Harga/stok harus berupa angka.");
            return;
        }
        confirmed = true;
        dispose();
    }

    /** Panggil setVisible(true) dulu (blocking karena modal), lalu cek ini setelahnya. */
    public boolean isConfirmed() {
        return confirmed;
    }

    public String getNama() { return namaField.getText().trim(); }
    public String getDeskripsi() { return deskripsiField.getText().trim(); }
    public BigDecimal getHarga() { return new BigDecimal(hargaField.getText().trim()); }
    public int getStok() { return Integer.parseInt(stokField.getText().trim()); }
    public String getGambarPath() { return gambarField.getText().trim(); }
    public Category getSelectedCategory() { return (Category) categoryCombo.getSelectedItem(); }
}
