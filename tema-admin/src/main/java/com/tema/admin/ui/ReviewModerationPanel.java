package com.tema.admin.ui;

import com.tema.common.dao.ReviewDAO;
import com.tema.common.model.Review;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReviewModerationPanel extends JPanel {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Product ID", "User ID", "Rating", "Komentar", "Tanggal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<Review> currentReviews;

    public ReviewModerationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton deleteButton = new JButton("Hapus Review Terpilih (Melanggar)");
        deleteButton.addActionListener(e -> deleteSelected());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReviews());
        buttonRow.add(deleteButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadReviews();
    }

    private void loadReviews() {
        try {
            currentReviews = reviewDAO.findAll();
            tableModel.setRowCount(0);
            for (Review r : currentReviews) {
                tableModel.addRow(new Object[]{
                        r.getId(), r.getProductId(), r.getUserId(), r.getRating(), r.getKomentar(), r.getCreatedAt()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat review: " + e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih review dulu.");
            return;
        }
        Review review = currentReviews.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus review ini karena melanggar?",
                "Konfirmasi Moderasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            reviewDAO.delete(review.getId());
            loadReviews();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus review: " + e.getMessage());
        }
    }
}
