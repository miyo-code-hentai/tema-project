package com.tema.merchant.ui;

import com.tema.common.dao.ReviewDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.Review;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReviewsViewPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(ReviewsViewPanel.class);

    private final Merchant merchant;
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> reviewJList = new JList<>(listModel);
    private List<Review> currentReviews;

    public ReviewsViewPanel(Merchant merchant) {
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton replyButton = new JButton("Balas Review Terpilih");
        replyButton.addActionListener(e -> replySelected());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReviews());
        buttonRow.add(replyButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(reviewJList), BorderLayout.CENTER);

        loadReviews();
    }

    private void loadReviews() {
        try {
            currentReviews = reviewDAO.findByMerchant(merchant.getId());
            listModel.clear();
            if (currentReviews.isEmpty()) {
                listModel.addElement("Belum ada ulasan masuk untuk produk toko Anda.");
            }
            for (Review r : currentReviews) {
                listModel.addElement("Product ID " + r.getProductId() + " — "
                        + "★".repeat(r.getRating()) + " — " + (r.getKomentar() == null ? "" : r.getKomentar())
                        + (r.hasBalasan() ? "  [sudah dibalas]" : ""));
            }
        } catch (SQLException e) {
            log.error("Gagal memuat ulasan merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal memuat ulasan: " + e.getMessage());
        }
    }

    private void replySelected() {
        int index = reviewJList.getSelectedIndex();
        if (currentReviews == null || index < 0 || index >= currentReviews.size()) {
            JOptionPane.showMessageDialog(this, "Pilih review dulu.");
            return;
        }
        Review review = currentReviews.get(index);

        String initialText = review.hasBalasan() ? review.getBalasanMerchant() : "";
        String balasan = JOptionPane.showInputDialog(this, "Balasan untuk review ini:", initialText);
        if (balasan == null || balasan.trim().isEmpty()) return;

        try {
            reviewDAO.reply(review.getId(), merchant.getId(), balasan.trim());
            loadReviews();
        } catch (SQLException e) {
            log.error("Gagal membalas review id={}", review.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal membalas review: " + e.getMessage());
        }
    }
}
