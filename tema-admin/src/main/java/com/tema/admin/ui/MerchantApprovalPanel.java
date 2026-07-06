package com.tema.admin.ui;

import com.tema.common.dao.AuditLogDAO;
import com.tema.common.dao.MerchantDAO;
import com.tema.common.model.Admin;
import com.tema.common.model.Merchant;
import com.tema.common.model.Merchant.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MerchantApprovalPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(MerchantApprovalPanel.class);

    private final Admin admin;
    private final MerchantDAO merchantDAO = new MerchantDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Toko", "User ID Pemilik", "Terdaftar"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<Merchant> currentPending;

    public MerchantApprovalPanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton approveButton = new JButton("Approve Toko Terpilih");
        approveButton.addActionListener(e -> updateStatus(Status.approved));
        JButton rejectButton = new JButton("Tolak Toko Terpilih");
        rejectButton.addActionListener(e -> updateStatus(Status.rejected));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPending());
        buttonRow.add(approveButton);
        buttonRow.add(rejectButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel("<html><i>Toko baru tidak otomatis aktif — harus di-approve dulu di sini " +
                "sebelum produknya muncul di halaman Belanja user.</i></html>");
        add(note, BorderLayout.SOUTH);

        loadPending();
    }

    private void loadPending() {
        try {
            currentPending = merchantDAO.findByStatus(Status.pending);
            tableModel.setRowCount(0);
            for (Merchant m : currentPending) {
                tableModel.addRow(new Object[]{m.getId(), m.getNamaToko(), m.getUserId(), m.getCreatedAt()});
            }
        } catch (SQLException e) {
            log.error("Gagal memuat daftar merchant pending", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar toko pending: " + e.getMessage());
        }
    }

    private void updateStatus(Status newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih toko dulu.");
            return;
        }
        Merchant merchant = currentPending.get(row);
        try {
            merchantDAO.updateStatus(merchant.getId(), newStatus);
            auditLogDAO.log(admin.getId(), "MERCHANT_" + newStatus.name().toUpperCase(),
                    "Toko '" + merchant.getNamaToko() + "' (id=" + merchant.getId() + ") diubah jadi " + newStatus);
            loadPending();
            JOptionPane.showMessageDialog(this, "Toko '" + merchant.getNamaToko() + "' sekarang berstatus " + newStatus + ".");
        } catch (SQLException e) {
            log.error("Gagal update status merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal update status: " + e.getMessage());
        }
    }
}
