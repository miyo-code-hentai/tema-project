package com.tema.common.ui;

import com.tema.common.dao.TemaPayTransactionDAO;
import com.tema.common.dao.TemaPayWalletDAO;
import com.tema.common.model.TemaPayTransaction;
import com.tema.common.model.TemaPayWallet;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Panel saldo + riwayat transaksi + transfer TeMa Pay, dipakai ulang oleh
 * TeMa (user) dan TeMa Merchant supaya tidak duplikasi logic wallet.
 * allowTopup=false untuk merchant (merchant tidak top up manual, saldo
 * masuk lewat penjualan produk).
 */
public class TemaPayPanel extends JPanel {

    private final OwnerType ownerType;
    private final int ownerId;
    private final boolean allowTopup;

    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();
    private final TemaPayTransactionDAO txDAO = new TemaPayTransactionDAO();
    private final TransactionService transactionService = new TransactionService();

    private final JLabel saldoLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Tipe", "Jumlah", "Keterangan"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    public TemaPayPanel(OwnerType ownerType, int ownerId, boolean allowTopup) {
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.allowTopup = allowTopup;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        saldoLabel.setFont(saldoLabel.getFont().deriveFont(Font.BOLD, 20f));

        JPanel top = new JPanel(new BorderLayout());
        top.add(saldoLabel, BorderLayout.WEST);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (allowTopup) {
            JButton topupButton = new JButton("Top Up");
            topupButton.addActionListener(e -> doTopup());
            buttonRow.add(topupButton);
        }
        JButton transferButton = new JButton("Transfer Saldo");
        transferButton.addActionListener(e -> doTransfer());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());
        buttonRow.add(transferButton);
        buttonRow.add(refreshButton);
        top.add(buttonRow, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        refresh();
    }

    private TemaPayWallet getWallet() throws SQLException {
        return walletDAO.findByOwner(ownerType, ownerId);
    }

    public void refresh() {
        try {
            TemaPayWallet wallet = getWallet();
            if (wallet == null) {
                saldoLabel.setText("Wallet tidak ditemukan.");
                return;
            }
            saldoLabel.setText("Saldo TeMa Pay: " + rupiah(wallet.getSaldo()));

            tableModel.setRowCount(0);
            for (TemaPayTransaction tx : txDAO.findByWallet(wallet.getId())) {
                String tanda = (tx.getTipe() == TemaPayTransaction.Tipe.TOPUP
                        || tx.getTipe() == TemaPayTransaction.Tipe.TRANSFER_IN
                        || tx.getTipe() == TemaPayTransaction.Tipe.RECEIVE_PAYMENT) ? "+" : "-";
                tableModel.addRow(new Object[]{
                        tx.getCreatedAt(), tx.getTipe().name(),
                        tanda + rupiah(tx.getJumlah()), tx.getKeterangan()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data TeMa Pay: " + e.getMessage());
        }
    }

    private void doTopup() {
        String input = JOptionPane.showInputDialog(this, "Nominal top up (Rp):");
        if (input == null || input.trim().isEmpty()) return;
        try {
            BigDecimal jumlah = new BigDecimal(input.trim());
            transactionService.topup(ownerType, ownerId, jumlah);
            refresh();
            JOptionPane.showMessageDialog(this, "Top up berhasil.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Nominal tidak valid.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Top up gagal: " + e.getMessage());
        }
    }

    private void doTransfer() {
        JComboBox<OwnerType> targetTypeCombo = new JComboBox<>(OwnerType.values());
        JTextField targetIdField = new JTextField(15);
        JTextField jumlahField = new JTextField(15);
        JTextField keteranganField = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
        form.add(new JLabel("Transfer ke:"));
        form.add(targetTypeCombo);
        form.add(new JLabel("Username (User) / Nama Toko (Merchant):"));
        form.add(targetIdField);
        form.add(new JLabel("Jumlah (Rp):"));
        form.add(jumlahField);
        form.add(new JLabel("Keterangan:"));
        form.add(keteranganField);

        int result = JOptionPane.showConfirmDialog(this, form, "Transfer Saldo TeMa Pay", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            TemaPayWallet fromWallet = getWallet();
            BigDecimal jumlah = new BigDecimal(jumlahField.getText().trim());
            transactionService.transfer(fromWallet, (OwnerType) targetTypeCombo.getSelectedItem(),
                    targetIdField.getText().trim(), jumlah, keteranganField.getText().trim());
            refresh();
            JOptionPane.showMessageDialog(this, "Transfer berhasil.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Nominal tidak valid.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Transfer gagal: " + e.getMessage());
        }
    }

    private String rupiah(BigDecimal value) {
        return "Rp " + String.format("%,.0f", value).replace(',', '.');
    }
}
