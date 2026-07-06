package com.tema.admin.ui;

import com.tema.common.dao.AuditLogDAO;
import com.tema.common.dao.MerchantDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.Admin;
import com.tema.common.model.Merchant;
import com.tema.common.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UserMerchantManagePanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(UserMerchantManagePanel.class);

    private final Admin admin;
    private final UserDAO userDAO = new UserDAO();
    private final MerchantDAO merchantDAO = new MerchantDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    // Toggle button: kalau aktif, tabel cuma nampilin user yang statusnya aktif
    private final JToggleButton onlyActiveToggle = new JToggleButton("Hanya yang Aktif");

    private final DefaultTableModel userTableModel = new DefaultTableModel(
            new Object[]{"ID", "Username", "Email", "Aktif?"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable userTable = new JTable(userTableModel);
    private List<User> currentUsers;

    private final DefaultTableModel merchantTableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Toko", "User ID Pemilik"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable merchantTable = new JTable(merchantTableModel);

    public UserMerchantManagePanel(Admin admin) {
        this.admin = admin;
        setLayout(new GridLayout(2, 1, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildUserSection());
        add(buildMerchantSection());

        loadUsers();
        loadMerchants();
    }

    private JPanel buildUserSection() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Akun User"));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton toggleActiveButton = new JButton("Aktifkan/Nonaktifkan Akun Terpilih");
        toggleActiveButton.addActionListener(e -> toggleUserActive());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadUsers());

        onlyActiveToggle.setToolTipText("Kalau aktif, user yang dinonaktifkan disembunyikan dari tabel");
        onlyActiveToggle.addActionListener(e -> renderUserTable());

        buttonRow.add(toggleActiveButton);
        buttonRow.add(refreshButton);
        buttonRow.add(onlyActiveToggle);

        panel.add(buttonRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMerchantSection() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Akun Merchant (Toko)"));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadMerchants());
        panel.add(refreshButton, BorderLayout.NORTH);
        panel.add(new JScrollPane(merchantTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadUsers() {
        try {
            currentUsers = userDAO.findAll();
            renderUserTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat user: " + e.getMessage());
        }
    }

    /** Render ulang tabel dari currentUsers, difilter sesuai status toggle "Hanya yang Aktif". */
    private void renderUserTable() {
        if (currentUsers == null) return;
        userTableModel.setRowCount(0);
        for (User u : currentUsers) {
            if (onlyActiveToggle.isSelected() && !u.isActive()) continue; // disembunyikan
            userTableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getEmail(),
                    u.isActive() ? "Ya" : "Tidak (nonaktif)"});
        }
    }

    private void loadMerchants() {
        try {
            List<Merchant> merchants = merchantDAO.findAll();
            merchantTableModel.setRowCount(0);
            for (Merchant m : merchants) {
                merchantTableModel.addRow(new Object[]{m.getId(), m.getNamaToko(), m.getUserId()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat merchant: " + e.getMessage());
        }
    }

    private void toggleUserActive() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih user dulu.");
            return;
        }
        // Perhatian: index row di tabel bisa beda dari index currentUsers kalau toggle filter aktif,
        // jadi kita cari user berdasarkan ID yang tampil di kolom pertama, bukan index langsung.
        int userId = (int) userTableModel.getValueAt(row, 0);
        User user = currentUsers.stream().filter(u -> u.getId() == userId).findFirst().orElse(null);
        if (user == null) return;

        boolean newState = !user.isActive();
        try {
            userDAO.setActive(user.getId(), newState);
            auditLogDAO.log(admin.getId(), newState ? "AKTIFKAN_USER" : "NONAKTIFKAN_USER",
                    "User " + user.getUsername() + " (id=" + user.getId() + ")");
            loadUsers();
        } catch (SQLException e) {
            log.error("Gagal mengubah status user id={}", user.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal mengubah status: " + e.getMessage());
        }
    }
}
