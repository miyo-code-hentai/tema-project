package com.tema.admin.ui;

import com.tema.common.dao.AuditLogDAO;
import com.tema.common.dao.CategoryDAO;
import com.tema.common.model.Admin;
import com.tema.common.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CategoryManagePanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(CategoryManagePanel.class);

    private final Admin admin;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Kategori"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<Category> currentCategories;

    public CategoryManagePanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Tambah Kategori");
        addButton.addActionListener(e -> addCategory());
        JButton editButton = new JButton("Edit Kategori");
        editButton.addActionListener(e -> editCategory());
        JButton deleteButton = new JButton("Hapus Kategori");
        deleteButton.addActionListener(e -> deleteCategory());
        buttonRow.add(addButton);
        buttonRow.add(editButton);
        buttonRow.add(deleteButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadCategories();
    }

    private void loadCategories() {
        try {
            currentCategories = categoryDAO.findAll();
            tableModel.setRowCount(0);
            for (Category c : currentCategories) {
                tableModel.addRow(new Object[]{c.getId(), c.getNamaKategori()});
            }
        } catch (SQLException e) {
            log.error("Gagal memuat kategori", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori: " + e.getMessage());
        }
    }

    private void addCategory() {
        String nama = JOptionPane.showInputDialog(this, "Nama kategori baru:");
        if (nama == null || nama.trim().isEmpty()) return;
        try {
            categoryDAO.create(nama.trim());
            logAction("TAMBAH_KATEGORI", "Kategori baru: " + nama.trim());
            loadCategories();
        } catch (SQLException e) {
            log.error("Gagal menambah kategori", e);
            JOptionPane.showMessageDialog(this, "Gagal menambah kategori: " + e.getMessage());
        }
    }

    private void editCategory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dulu.");
            return;
        }
        Category category = currentCategories.get(row);
        String nama = JOptionPane.showInputDialog(this, "Nama kategori baru:", category.getNamaKategori());
        if (nama == null || nama.trim().isEmpty()) return;
        try {
            categoryDAO.update(category.getId(), nama.trim());
            logAction("EDIT_KATEGORI", "id=" + category.getId() + " -> " + nama.trim());
            loadCategories();
        } catch (SQLException e) {
            log.error("Gagal mengubah kategori id={}", category.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal mengubah kategori: " + e.getMessage());
        }
    }

    private void deleteCategory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dulu.");
            return;
        }
        Category category = currentCategories.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus kategori '" + category.getNamaKategori() + "'?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            categoryDAO.delete(category.getId());
            logAction("HAPUS_KATEGORI", "id=" + category.getId() + " (" + category.getNamaKategori() + ")");
            loadCategories();
        } catch (SQLException e) {
            log.error("Gagal menghapus kategori id={}", category.getId(), e);
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus (kemungkinan masih dipakai produk): " + e.getMessage());
        }
    }

    private void logAction(String aksi, String detail) {
        try {
            auditLogDAO.log(admin.getId(), aksi, detail);
        } catch (SQLException e) {
            log.error("Gagal mencatat audit log aksi={}", aksi, e);
        }
    }
}
