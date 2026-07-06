package com.tema.admin.ui;

import com.tema.common.dao.AuditLogDAO;
import com.tema.common.model.AuditLog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class AuditLogPanel extends JPanel {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Admin ID", "Aksi", "Detail"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    public AuditLogPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadLogs());

        add(refreshButton, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        loadLogs();
    }

    private void loadLogs() {
        try {
            tableModel.setRowCount(0);
            for (AuditLog log : auditLogDAO.findAll()) {
                tableModel.addRow(new Object[]{log.getCreatedAt(), log.getAdminId(), log.getAksi(), log.getDetail()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat audit log: " + e.getMessage());
        }
    }
}
