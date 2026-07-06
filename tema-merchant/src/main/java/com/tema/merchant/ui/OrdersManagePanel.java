package com.tema.merchant.ui;

import com.tema.common.dao.NotificationDAO;
import com.tema.common.dao.OrderDAO;
import com.tema.common.dao.OrderItemDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.Order;
import com.tema.common.model.Order.Status;
import com.tema.common.model.OrderItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class OrdersManagePanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(OrdersManagePanel.class);

    private final Merchant merchant;
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"No. Order", "Total Keseluruhan", "Status", "Tanggal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<Order> currentOrders;

    public OrdersManagePanel(Merchant merchant) {
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton detailButton = new JButton("Lihat Item Toko Saya");
        detailButton.addActionListener(e -> showDetail());
        JButton updateStatusButton = new JButton("Update Status Pesanan");
        updateStatusButton.addActionListener(e -> updateStatus());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        buttonRow.add(detailButton);
        buttonRow.add(updateStatusButton);
        buttonRow.add(refreshButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel(
                "<html><i>Catatan: status pesanan berlaku untuk keseluruhan order (bisa berisi produk toko lain juga).</i></html>");
        add(note, BorderLayout.SOUTH);

        loadOrders();
    }

    public void loadOrders() {
        try {
            currentOrders = orderDAO.findByMerchant(merchant.getId());
            tableModel.setRowCount(0);
            for (Order o : currentOrders) {
                tableModel.addRow(new Object[]{
                        "#" + o.getId(), BrowseHelper.formatRupiah(o.getTotalHarga()),
                        o.getStatus().name(), o.getCreatedAt()
                });
            }
        } catch (SQLException e) {
            log.error("Gagal memuat pesanan merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal memuat pesanan: " + e.getMessage());
        }
    }

    private void showDetail() {
        Order order = getSelectedOrder();
        if (order == null) return;
        try {
            List<OrderItem> items = orderItemDAO.findByOrderAndMerchant(order.getId(), merchant.getId());
            StringBuilder sb = new StringBuilder("Item milik toko Anda di Order #" + order.getId() + "\n\n");
            for (OrderItem item : items) {
                sb.append("Product ID ").append(item.getProductId())
                        .append(" x").append(item.getQty())
                        .append(" @ ").append(BrowseHelper.formatRupiah(item.getHargaSaatBeli()))
                        .append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail: " + e.getMessage());
        }
    }

    private void updateStatus() {
        Order order = getSelectedOrder();
        if (order == null) return;

        Status newStatus = (Status) JOptionPane.showInputDialog(this, "Status baru:",
                "Update Status", JOptionPane.PLAIN_MESSAGE, null, Status.values(), order.getStatus());
        if (newStatus == null) return;

        try {
            orderDAO.updateStatus(order.getId(), newStatus);
            notificationDAO.create(order.getUserId(), "Update Pesanan #" + order.getId(),
                    "Status pesanan kamu di toko " + merchant.getNamaToko() + " sekarang: " + newStatus.name());
            loadOrders();
        } catch (SQLException e) {
            log.error("Gagal update status order id={}", order.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal update status: " + e.getMessage());
        }
    }

    private Order getSelectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan dulu.");
            return null;
        }
        return currentOrders.get(row);
    }
}
