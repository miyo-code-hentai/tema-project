package com.tema.merchant.ui;

import com.tema.common.dao.ReportDAO;
import com.tema.common.model.Merchant;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(DashboardPanel.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final Merchant merchant;
    private final ReportDAO reportDAO = new ReportDAO();
    private final JLabel totalSalesLabel = new JLabel();
    private final JPanel chartContainer = new JPanel(new BorderLayout());

    // ---- Laporan per periode ----
    private final JTextField startDateField = new JTextField(10);
    private final JTextField endDateField = new JTextField(10);
    private final JLabel periodResultLabel = new JLabel(" ");
    private List<Object[]> lastPeriodDetail;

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
        add(buildPeriodReportPanel(), BorderLayout.SOUTH);

        loadData();
    }

    private JPanel buildPeriodReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Laporan Penjualan per Periode"));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Dari (yyyy-MM-dd):"));
        form.add(startDateField);
        form.add(new JLabel("Sampai:"));
        form.add(endDateField);
        JButton generateButton = new JButton("Generate Laporan");
        generateButton.addActionListener(e -> generateReport());
        JButton exportButton = new JButton("Export CSV");
        exportButton.addActionListener(e -> exportReport());
        form.add(generateButton);
        form.add(exportButton);

        panel.add(form, BorderLayout.NORTH);
        panel.add(periodResultLabel, BorderLayout.CENTER);
        return panel;
    }

    private void generateReport() {
        try {
            LocalDate startDate = LocalDate.parse(startDateField.getText().trim(), DATE_FORMAT);
            LocalDate endDate = LocalDate.parse(endDateField.getText().trim(), DATE_FORMAT);
            Timestamp start = Timestamp.valueOf(startDate.atStartOfDay());
            Timestamp end = Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()); // inklusif sampai akhir hari endDate

            BigDecimal total = reportDAO.merchantSalesInPeriod(merchant.getId(), start, end);
            lastPeriodDetail = reportDAO.merchantSalesDetailInPeriod(merchant.getId(), start, end);

            periodResultLabel.setText("Total penjualan " + startDate + " s/d " + endDate + ": "
                    + BrowseHelper.formatRupiah(total) + " (" + lastPeriodDetail.size() + " item terjual)");
        } catch (DateTimeParseException dtpe) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah, pakai yyyy-MM-dd (contoh: 2026-07-01).");
        } catch (SQLException e) {
            log.error("Gagal generate laporan periode merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal generate laporan: " + e.getMessage());
        }
    }

    private void exportReport() {
        if (lastPeriodDetail == null || lastPeriodDetail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Generate laporan dulu sebelum export.");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("laporan_penjualan.csv"));
        int choice = fileChooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Tanggal,Produk,Qty,Subtotal");
            for (Object[] row : lastPeriodDetail) {
                writer.println(row[0] + "," + csvEscape(row[1].toString()) + "," + row[2] + "," + row[3]);
            }
            JOptionPane.showMessageDialog(this, "Berhasil export ke " + file.getAbsolutePath());
        } catch (IOException e) {
            log.error("Gagal export laporan ke {}", file, e);
            JOptionPane.showMessageDialog(this, "Gagal export CSV: " + e.getMessage());
        }
    }

    private String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private void loadData() {
        try {
            BigDecimal total = reportDAO.merchantTotalSales(merchant.getId());
            totalSalesLabel.setText("Total Penjualan (Sepanjang Waktu): " + BrowseHelper.formatRupiah(total));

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
            log.error("Gagal memuat dashboard merchant id={}", merchant.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        }
    }
}
