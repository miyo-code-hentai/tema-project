package com.tema.merchant.ui;

import com.tema.common.dao.ReportDAO;
import com.tema.common.model.Merchant;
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

    private final Merchant merchant;
    private final ReportDAO reportDAO = new ReportDAO();
    private final JLabel totalSalesLabel = new JLabel();
    private final JPanel chartContainer = new JPanel(new BorderLayout());

    public DashboardPanel(Merchant merchant) {
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        totalSalesLabel.setFont(totalSalesLabel.getFont().deriveFont(Font.BOLD, 20f));

        JButton refreshButton = new JButton("Refresh Dashboard");
        refreshButton.addActionListener(e -> loadData());

        JPanel top = new JPanel(new BorderLayout());
        top.add(totalSalesLabel, BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(chartContainer, BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            BigDecimal total = reportDAO.merchantTotalSales(merchant.getId());
            totalSalesLabel.setText("Total Penjualan: " + BrowseHelper.formatRupiah(total));

            Map<String, Integer> topProducts = reportDAO.merchantTopProducts(merchant.getId(), 10);
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            for (Map.Entry<String, Integer> entry : topProducts.entrySet()) {
                dataset.addValue(entry.getValue(), "Qty Terjual", entry.getKey());
            }

            JFreeChart chart = ChartFactory.createBarChart(
                    "Produk Terlaris", "Produk", "Jumlah Terjual",
                    dataset, PlotOrientation.VERTICAL, false, true, false);

            chartContainer.removeAll();
            chartContainer.add(new ChartPanel(chart), BorderLayout.CENTER);
            chartContainer.revalidate();
            chartContainer.repaint();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        }
    }
}
