package com.tema.admin.ui;

import com.tema.common.dao.ReportDAO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();
    private final JPanel statsPanel = new JPanel(new GridLayout(1, 5, 8, 8));
    private final JPanel chartContainer = new JPanel(new BorderLayout());

    public DashboardPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton refreshButton = new JButton("Refresh Dashboard");
        refreshButton.addActionListener(e -> loadData());

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Ringkasan Platform"), BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(chartContainer, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        try {
            int totalUsers = reportDAO.adminTotalUsers();
            int totalMerchants = reportDAO.adminTotalMerchants();
            int totalTransaksi = reportDAO.adminTotalTransactions();
            BigDecimal totalRevenue = reportDAO.adminTotalRevenue();
            double avgRating = reportDAO.adminAverageRating();

            statsPanel.removeAll();
            statsPanel.add(statCard("Total User", String.valueOf(totalUsers)));
            statsPanel.add(statCard("Total Merchant", String.valueOf(totalMerchants)));
            statsPanel.add(statCard("Total Transaksi", String.valueOf(totalTransaksi)));
            statsPanel.add(statCard("Total Revenue", "Rp " + String.format("%,.0f", totalRevenue).replace(',', '.')));
            statsPanel.add(statCard("Rata-rata Rating", String.format("%.2f / 5", avgRating)));
            statsPanel.revalidate();
            statsPanel.repaint();

            Map<String, BigDecimal> monthly = reportDAO.monthlyRevenue();
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            for (Map.Entry<String, BigDecimal> entry : monthly.entrySet()) {
                dataset.addValue(entry.getValue(), "Revenue", entry.getKey());
            }
            JFreeChart chart = ChartFactory.createLineChart(
                    "Tren Revenue Bulanan", "Bulan", "Revenue (Rp)",
                    dataset, PlotOrientation.VERTICAL, false, true, false);

            chartContainer.removeAll();
            chartContainer.add(new ChartPanel(chart), BorderLayout.CENTER);
            chartContainer.setPreferredSize(new Dimension(0, 350));
            chartContainer.revalidate();
            chartContainer.repaint();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        }
    }

    private JPanel statCard(String label, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 18f));
        JLabel titleLabel = new JLabel(label);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLabel);
        card.add(titleLabel);
        return card;
    }
}
