package com.tema.admin.ui;

import com.tema.common.dao.ReportDAO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(DashboardPanel.class);

    private final ReportDAO reportDAO = new ReportDAO();
    private final JPanel statsPanel = new JPanel(new GridLayout(1, 6, 8, 8));
    private final JTabbedPane chartTabs = new JTabbedPane();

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
        add(chartTabs, BorderLayout.SOUTH);
        chartTabs.setPreferredSize(new Dimension(0, 350));

        loadData();
    }

    private void loadData() {
        try {
            int totalUsers = reportDAO.adminTotalUsers();
            int totalMerchants = reportDAO.adminTotalMerchants();
            int totalTransaksi = reportDAO.adminTotalTransactions();
            BigDecimal totalRevenue = reportDAO.adminTotalRevenue();
            double avgRating = reportDAO.adminAverageRating();
            BigDecimal billRevenue = reportDAO.adminBillRevenue();

            statsPanel.removeAll();
            statsPanel.add(statCard("Total User", String.valueOf(totalUsers)));
            statsPanel.add(statCard("Total Merchant", String.valueOf(totalMerchants)));
            statsPanel.add(statCard("Total Transaksi", String.valueOf(totalTransaksi)));
            statsPanel.add(statCard("Total Revenue", "Rp " + String.format("%,.0f", totalRevenue).replace(',', '.')));
            statsPanel.add(statCard("Rata-rata Rating", String.format("%.2f / 5", avgRating)));
            statsPanel.add(statCard("Revenue Tagihan (PPOB)", "Rp " + String.format("%,.0f", billRevenue).replace(',', '.')));
            statsPanel.revalidate();
            statsPanel.repaint();

            chartTabs.removeAll();
            chartTabs.addTab("Tren Revenue Bulanan", buildLineChart(
                    "Tren Revenue Bulanan", "Bulan", "Revenue (Rp)", toBigDecimalMap(reportDAO.monthlyRevenue())));
            chartTabs.addTab("Top Merchant", buildBarChart(
                    "Top 10 Merchant berdasarkan Revenue", "Toko", "Revenue (Rp)", reportDAO.topMerchantsByRevenue(10)));
            chartTabs.addTab("Pertumbuhan User", buildBarChartInt(
                    "User Baru per Bulan", "Bulan", "Jumlah User Baru", reportDAO.userGrowthByMonth()));

        } catch (SQLException e) {
            log.error("Gagal memuat dashboard admin", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        }
    }

    private Map<String, BigDecimal> toBigDecimalMap(Map<String, BigDecimal> input) { return input; }

    private ChartPanel buildLineChart(String title, String xLabel, String yLabel, Map<String, BigDecimal> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, BigDecimal> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), yLabel, entry.getKey());
        }
        JFreeChart chart = ChartFactory.createLineChart(title, xLabel, yLabel, dataset,
                PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(chart);
    }

    private ChartPanel buildBarChart(String title, String xLabel, String yLabel, Map<String, BigDecimal> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, BigDecimal> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), yLabel, entry.getKey());
        }
        JFreeChart chart = ChartFactory.createBarChart(title, xLabel, yLabel, dataset,
                PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(chart);
    }

    private ChartPanel buildBarChartInt(String title, String xLabel, String yLabel, Map<String, Integer> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), yLabel, entry.getKey());
        }
        JFreeChart chart = ChartFactory.createBarChart(title, xLabel, yLabel, dataset,
                PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(chart);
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
