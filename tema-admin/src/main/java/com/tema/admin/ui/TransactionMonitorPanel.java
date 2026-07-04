package com.tema.admin.ui;

import com.tema.common.dao.TemaPayTransactionDAO;
import com.tema.common.model.TemaPayTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class TransactionMonitorPanel extends JPanel {

    private final TemaPayTransactionDAO txDAO = new TemaPayTransactionDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Wallet ID", "Tipe", "Jumlah", "Wallet Terkait", "Keterangan"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    public TransactionMonitorPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadData());

        add(refreshButton, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            tableModel.setRowCount(0);
            for (TemaPayTransaction tx : txDAO.findAll()) {
                tableModel.addRow(new Object[]{
                        tx.getCreatedAt(), tx.getWalletId(), tx.getTipe().name(),
                        tx.getJumlah(), tx.getRelatedWalletId(), tx.getKeterangan()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi: " + e.getMessage());
        }
    }
}
