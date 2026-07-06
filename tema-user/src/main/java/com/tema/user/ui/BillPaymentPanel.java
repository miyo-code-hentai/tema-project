package com.tema.user.ui;

import com.tema.common.dao.BillPaymentDAO;
import com.tema.common.dao.BillerDAO;
import com.tema.common.model.BillPayment;
import com.tema.common.model.Biller;
import com.tema.common.model.User;
import com.tema.common.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Simulasi PPOB (Payment Point Online Bank) seperti fitur bayar tagihan di
 * GoPay/OVO — bayar listrik, air, pulsa, dst lewat saldo TeMa Pay. Uangnya
 * masuk ke wallet platform milik admin (owner_type=ADMIN), seolah-olah TeMa
 * juga berperan sebagai penyedia layanan tagihan, bukan cuma marketplace.
 */
public class BillPaymentPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(BillPaymentPanel.class);

    private final User currentUser;
    private final BillerDAO billerDAO = new BillerDAO();
    private final BillPaymentDAO billPaymentDAO = new BillPaymentDAO();
    private final TransactionService transactionService = new TransactionService();

    private final JComboBox<Biller> billerCombo = new JComboBox<>();
    private final JTextField nomorPelangganField = new JTextField(18);
    private final JTextField jumlahField = new JTextField(18);

    private final DefaultTableModel historyModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Biller", "Nomor Pelanggan", "Jumlah"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    private Map<Integer, Biller> billerById;

    public BillPaymentPanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildHistoryPanel(), BorderLayout.CENTER);

        loadBillers();
        loadHistory();
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Bayar Tagihan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        panel.add(new JLabel("Pilih Layanan:"), gbc);
        gbc.gridx = 1;
        panel.add(billerCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Nomor Pelanggan/HP:"), gbc);
        gbc.gridx = 1;
        panel.add(nomorPelangganField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Jumlah Tagihan (Rp):"), gbc);
        gbc.gridx = 1;
        panel.add(jumlahField, gbc);

        JButton payButton = new JButton("Bayar Sekarang");
        payButton.addActionListener(e -> payBill());
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(payButton, gbc);

        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Riwayat Bayar Tagihan"));
        panel.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);
        return panel;
    }

    private void loadBillers() {
        try {
            billerCombo.removeAllItems();
            List<Biller> billers = billerDAO.findAll();
            billerById = new java.util.HashMap<>();
            for (Biller b : billers) {
                billerCombo.addItem(b);
                billerById.put(b.getId(), b);
            }
        } catch (SQLException e) {
            log.error("Gagal memuat daftar biller", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar layanan: " + e.getMessage());
        }
    }

    private void loadHistory() {
        try {
            historyModel.setRowCount(0);
            List<BillPayment> payments = billPaymentDAO.findByUser(currentUser.getId());
            for (BillPayment p : payments) {
                Biller biller = billerById != null ? billerById.get(p.getBillerId()) : null;
                historyModel.addRow(new Object[]{
                        p.getCreatedAt(), biller == null ? ("ID " + p.getBillerId()) : biller.toString(),
                        p.getNomorPelanggan(), BrowseProductPanel.formatRupiah(p.getJumlah())
                });
            }
        } catch (SQLException e) {
            log.error("Gagal memuat riwayat bayar tagihan userId={}", currentUser.getId(), e);
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat: " + e.getMessage());
        }
    }

    private void payBill() {
        Biller selected = (Biller) billerCombo.getSelectedItem();
        String nomorPelanggan = nomorPelangganField.getText().trim();
        String jumlahText = jumlahField.getText().trim();

        if (selected == null || nomorPelanggan.isEmpty() || jumlahText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi.");
            return;
        }

        BigDecimal jumlah;
        try {
            jumlah = new BigDecimal(jumlahText);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Jumlah tagihan harus berupa angka.");
            return;
        }

        JPasswordField pinField = new JPasswordField(6);
        JPanel form = new JPanel(new BorderLayout(4, 4));
        form.add(new JLabel("Bayar " + selected + " sebesar " + BrowseProductPanel.formatRupiah(jumlah)
                + ". Masukkan PIN TeMa Pay:"), BorderLayout.NORTH);
        form.add(pinField, BorderLayout.CENTER);

        int confirm = JOptionPane.showConfirmDialog(this, form, "Konfirmasi Pembayaran", JOptionPane.OK_CANCEL_OPTION);
        if (confirm != JOptionPane.OK_OPTION) return;
        String pin = new String(pinField.getPassword());

        try {
            transactionService.payBill(currentUser.getId(), selected.getId(), nomorPelanggan, jumlah, pin);
            JOptionPane.showMessageDialog(this, "Pembayaran berhasil!");
            nomorPelangganField.setText("");
            jumlahField.setText("");
            loadHistory();
        } catch (SQLException e) {
            log.error("Gagal bayar tagihan billerId={} userId={}", selected.getId(), currentUser.getId(), e);
            JOptionPane.showMessageDialog(this, "Pembayaran gagal: " + e.getMessage());
        }
    }
}
