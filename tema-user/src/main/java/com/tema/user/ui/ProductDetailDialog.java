package com.tema.user.ui;

import com.tema.common.dao.OrderDAO;
import com.tema.common.dao.ReviewDAO;
import com.tema.common.model.CartItem;
import com.tema.common.model.ProductSummary;
import com.tema.common.model.Review;
import com.tema.common.model.User;
import com.tema.user.cart.CartModel;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProductDetailDialog extends JDialog {

    private final User currentUser;
    private final ProductSummary product;
    private final CartModel cartModel;

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private final DefaultListModel<String> reviewListModel = new DefaultListModel<>();

    public ProductDetailDialog(Frame owner, User currentUser, ProductSummary product, CartModel cartModel) {
        super(owner, "Detail Produk", true);
        this.currentUser = currentUser;
        this.product = product;
        this.cartModel = cartModel;

        setSize(520, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        root.add(buildInfoPanel(), BorderLayout.NORTH);
        root.add(buildReviewPanel(), BorderLayout.CENTER);
        root.add(buildActionPanel(), BorderLayout.SOUTH);

        setContentPane(root);
        loadReviews();
    }

    private JPanel buildInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel nama = new JLabel(product.getNama());
        nama.setFont(nama.getFont().deriveFont(Font.BOLD, 20f));
        JLabel toko = new JLabel("Dijual oleh: " + product.getNamaToko());
        JLabel kategori = new JLabel("Kategori: " + product.getNamaKategori());
        JLabel harga = new JLabel("Harga: " + BrowseProductPanel.formatRupiah(product.getHarga()));
        JLabel stok = new JLabel("Stok: " + product.getStok());
        JLabel rating = new JLabel(String.format("Rating: %.1f / 5 (%d ulasan)", product.getAvgRating(), product.getRatingCount()));

        JTextArea deskripsi = new JTextArea(product.getDeskripsi());
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setEditable(false);
        deskripsi.setOpaque(false);
        deskripsi.setRows(3);

        for (JLabel l : new JLabel[]{nama, toko, kategori, harga, stok, rating}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(l);
        }
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(6));
        panel.add(deskripsi);
        return panel;
    }

    private JPanel buildReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Ulasan Pembeli"));
        JList<String> reviewList = new JList<>(reviewListModel);
        panel.add(new JScrollPane(reviewList), BorderLayout.CENTER);
        return panel;
    }

    private void loadReviews() {
        try {
            reviewListModel.clear();
            List<Review> reviews = reviewDAO.findByProduct(product.getId());
            if (reviews.isEmpty()) {
                reviewListModel.addElement("Belum ada ulasan untuk produk ini.");
            }
            for (Review r : reviews) {
                reviewListModel.addElement(
                        "★".repeat(r.getRating()) + " - " + (r.getKomentar() == null ? "" : r.getKomentar()));
            }
        } catch (SQLException e) {
            reviewListModel.addElement("Gagal memuat ulasan: " + e.getMessage());
        }
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));

        JPanel cartRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, product.getStok()), 1));
        JButton addToCartButton = new JButton("Tambah ke Keranjang");
        addToCartButton.setEnabled(product.getStok() > 0);
        addToCartButton.addActionListener(e -> {
            int qty = (Integer) qtySpinner.getValue();
            cartModel.addItem(new CartItem(
                    product.getId(), product.getNama(), product.getHarga(), qty,
                    product.getMerchantId(), product.getNamaToko(), product.getStok()));
            JOptionPane.showMessageDialog(this, "Ditambahkan ke keranjang.");
        });
        cartRow.add(new JLabel("Jumlah:"));
        cartRow.add(qtySpinner);
        cartRow.add(addToCartButton);

        JButton rateButton = new JButton("Beri Rating & Komentar");
        rateButton.addActionListener(e -> openRatingForm());

        panel.add(cartRow, BorderLayout.NORTH);
        panel.add(rateButton, BorderLayout.SOUTH);
        return panel;
    }

    private void openRatingForm() {
        try {
            List<Integer> eligibleOrders = orderDAO.findCompletedOrderIdsForUserProduct(currentUser.getId(), product.getId());
            eligibleOrders.removeIf(orderId -> {
                try {
                    return reviewDAO.hasReviewed(currentUser.getId(), orderId, product.getId());
                } catch (SQLException ex) {
                    return true; // aman: kalau gagal cek, jangan tampilkan
                }
            });

            if (eligibleOrders.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Kamu hanya bisa kasih rating untuk produk yang sudah kamu beli dan pesanannya berstatus 'selesai'.");
                return;
            }

            int orderId = eligibleOrders.get(0); // ambil order tertua yang belum di-review

            // ---- Rating pakai radio button (cuma boleh pilih 1 dari 5) ----
            JRadioButton[] ratingRadios = new JRadioButton[5];
            ButtonGroup ratingGroup = new ButtonGroup();
            JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ratingRow.add(new JLabel("Rating:"));
            for (int i = 0; i < 5; i++) {
                int starValue = i + 1;
                ratingRadios[i] = new JRadioButton("★".repeat(starValue));
                ratingGroup.add(ratingRadios[i]);
                ratingRow.add(ratingRadios[i]);
            }
            ratingRadios[4].setSelected(true); // default 5 bintang

            JTextArea komentarArea = new JTextArea(4, 20);
            JPanel form = new JPanel(new BorderLayout(4, 4));
            form.add(ratingRow, BorderLayout.NORTH);
            form.add(new JScrollPane(komentarArea), BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(this, form, "Beri Rating untuk " + product.getNama(),
                    JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            int selectedRating = 5;
            for (int i = 0; i < ratingRadios.length; i++) {
                if (ratingRadios[i].isSelected()) selectedRating = i + 1;
            }

            Review review = new Review();
            review.setProductId(product.getId());
            review.setUserId(currentUser.getId());
            review.setOrderId(orderId);
            review.setRating(selectedRating);
            review.setKomentar(komentarArea.getText().trim());
            reviewDAO.create(review);

            JOptionPane.showMessageDialog(this, "Terima kasih atas ulasannya!");
            loadReviews();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memproses rating: " + e.getMessage());
        }
    }
}
