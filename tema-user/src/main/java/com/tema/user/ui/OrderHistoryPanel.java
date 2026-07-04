package com.tema.user.ui;

import com.tema.common.dao.OrderDAO;
import com.tema.common.dao.OrderItemDAO;
import com.tema.common.model.Order;
import com.tema.common.model.OrderItem;
import com.tema.common.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class OrderHistoryPanel extends JPanel {

    private final User currentUser;
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"No. Order", "Total", "Status", "Tanggal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<Order> currentOrders;

    public OrderHistoryPanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton detailButton = new JButton("Lihat Detail Item");
        detailButton.addActionListener(e -> showDetail());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(refreshButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(detailButton, BorderLayout.SOUTH);

        loadOrders();
    }

    public void loadOrders() {
        try {
            currentOrders = orderDAO.findByUser(currentUser.getId());
            tableModel.setRowCount(0);
            for (Order o : currentOrders) {
                tableModel.addRow(new Object[]{
                        "#" + o.getId(),
                        BrowseProductPanel.formatRupiah(o.getTotalHarga()),
                        o.getStatus().name(),
                        o.getCreatedAt()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat pesanan: " + e.getMessage());
        }
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan dulu.");
            return;
        }
        Order order = currentOrders.get(row);
        try {
            List<OrderItem> items = orderItemDAO.findByOrder(order.getId());
            StringBuilder sb = new StringBuilder("Detail Order #" + order.getId() + "\n\n");
            for (OrderItem item : items) {
                sb.append("Product ID ").append(item.getProductId())
                        .append(" x").append(item.getQty())
                        .append(" @ ").append(BrowseProductPanel.formatRupiah(item.getHargaSaatBeli()))
                        .append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Detail Pesanan", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail: " + e.getMessage());
        }
    }
}
