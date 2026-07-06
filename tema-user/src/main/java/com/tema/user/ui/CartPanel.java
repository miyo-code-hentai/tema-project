package com.tema.user.ui;

import com.tema.common.model.CartItem;
import com.tema.common.model.Order;
import com.tema.common.model.User;
import com.tema.common.service.TransactionService;
import com.tema.user.cart.CartModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class CartPanel extends JPanel {

    private final User currentUser;
    private final CartModel cartModel;
    private final TransactionService transactionService = new TransactionService();
    private final Runnable onCheckoutSuccess;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Produk", "Toko", "Harga", "Qty", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return col == 3; } // qty bisa diedit
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel totalLabel = new JLabel();

    public CartPanel(User currentUser, CartModel cartModel, Runnable onCheckoutSuccess) {
        this.currentUser = currentUser;
        this.cartModel = cartModel;
        this.onCheckoutSuccess = onCheckoutSuccess;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton removeButton = new JButton("Hapus Item Terpilih");
        removeButton.addActionListener(e -> removeSelected());
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.addActionListener(e -> checkout());
        buttonRow.add(removeButton);
        buttonRow.add(checkoutButton);

        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(buttonRow, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        table.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 3) applyQtyEditsFromTable();
        });

        cartModel.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (CartItem item : cartModel.getItems()) {
            tableModel.addRow(new Object[]{
                    item.getNamaProduk(), item.getNamaToko(),
                    BrowseProductPanel.formatRupiah(item.getHarga()),
                    item.getQty(),
                    BrowseProductPanel.formatRupiah(item.getSubtotal())
            });
        }
        totalLabel.setText("Total: " + BrowseProductPanel.formatRupiah(cartModel.getTotal()));
    }

    private void applyQtyEditsFromTable() {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            try {
                int qty = Integer.parseInt(tableModel.getValueAt(row, 3).toString());
                if (qty < 1) qty = 1;
                CartItem item = cartModel.getItems().get(row);
                if (qty > item.getStokTersedia()) qty = item.getStokTersedia();
                cartModel.updateQty(item.getProductId(), qty);
            } catch (NumberFormatException ignored) {
                // biarkan, refresh() akan kembalikan nilai valid terakhir
            }
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        CartItem item = cartModel.getItems().get(row);
        cartModel.removeItem(item.getProductId());
    }

    private void checkout() {
        if (cartModel.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
            return;
        }

        JPasswordField pinField = new JPasswordField(6);
        JPanel form = new JPanel(new BorderLayout(4, 4));
        form.add(new JLabel("Bayar " + BrowseProductPanel.formatRupiah(cartModel.getTotal())
                + " pakai saldo TeMa Pay. Masukkan PIN:"), BorderLayout.NORTH);
        form.add(pinField, BorderLayout.CENTER);

        int confirm = JOptionPane.showConfirmDialog(this, form, "Konfirmasi Checkout", JOptionPane.OK_CANCEL_OPTION);
        if (confirm != JOptionPane.OK_OPTION) return;
        String pin = new String(pinField.getPassword());

        try {
            Order order = transactionService.checkout(currentUser.getId(), cartModel.getItems(), pin);
            cartModel.clear();
            JOptionPane.showMessageDialog(this, "Checkout berhasil! Order #" + order.getId());
            if (onCheckoutSuccess != null) onCheckoutSuccess.run();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Checkout gagal: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
