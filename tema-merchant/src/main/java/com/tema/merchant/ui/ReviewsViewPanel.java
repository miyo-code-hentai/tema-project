package com.tema.merchant.ui;

import com.tema.common.dao.ReviewDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.Review;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ReviewsViewPanel extends JPanel {

    private final Merchant merchant;
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();

    public ReviewsViewPanel(Merchant merchant) {
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReviews());

        add(refreshButton, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(listModel)), BorderLayout.CENTER);

        loadReviews();
    }

    private void loadReviews() {
        try {
            listModel.clear();
            for (Review r : reviewDAO.findByMerchant(merchant.getId())) {
                listModel.addElement("Product ID " + r.getProductId() + " — "
                        + "★".repeat(r.getRating()) + " — " + (r.getKomentar() == null ? "" : r.getKomentar()));
            }
            if (listModel.isEmpty()) listModel.addElement("Belum ada ulasan masuk untuk produk toko Anda.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat ulasan: " + e.getMessage());
        }
    }
}
