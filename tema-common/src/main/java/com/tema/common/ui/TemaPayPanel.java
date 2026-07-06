package com.tema.common.ui;

import com.tema.common.dao.TemaPayAccountDAO;
import com.tema.common.dao.TemaPayTransactionDAO;
import com.tema.common.dao.TemaPayWalletDAO;
import com.tema.common.model.TemaPayTransaction;
import com.tema.common.model.TemaPayWallet;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel saldo + riwayat transaksi + transfer TeMa Pay, dipakai ulang oleh
 * TeMa (user) dan TeMa Merchant supaya tidak duplikasi logic wallet.
 *
 * - allowTopup=false untuk merchant (merchant tidak top up manual, saldo masuk lewat penjualan).
 * - registrationUserId: user_id yang PIN TeMa Pay-nya berlaku untuk wallet ini.
 *   Untuk wallet USER, sama dengan ownerId. Untuk wallet MERCHANT, ini adalah
 *   user_id pemilik toko (PIN yang sama dengan akun TeMa pribadinya) -- jadi
 *   merchant TIDAK perlu daftar TeMa Pay terpisah. Untuk wallet ADMIN
 *   (platform), isi null -- tidak ada PIN yang berlaku, tidak perlu registrasi.
 */
public class TemaPayPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(TemaPayPanel.class);

    private final OwnerType ownerType;
    private final int ownerId;
    private final boolean allowTopup;
    private final Integer registrationUserId;

    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();
    private final TemaPayTransactionDAO txDAO = new TemaPayTransactionDAO();
    private final TemaPayAccountDAO accountDAO = new TemaPayAccountDAO();
    private final TransactionService transactionService = new TransactionService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardHost = new JPanel(cardLayout);

    private final JLabel saldoLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Tipe", "Jumlah", "Keterangan"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private List<TemaPayTransaction> currentTransactions;

    public TemaPayPanel(OwnerType ownerType, int ownerId, boolean allowTopup, Integer registrationUserId) {
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.allowTopup = allowTopup;
        this.registrationUserId = registrationUserId;

        setLayout(new BorderLayout());
        cardHost.add(buildWalletPanel(), "wallet");
        cardHost.add(buildRegisterPromptPanel(), "register");
        add(cardHost, BorderLayout.CENTER);

        refreshOrPromptRegistration();
    }

    private void refreshOrPromptRegistration() {
        try {
            boolean needsRegistration = registrationUserId != null && !accountDAO.isRegistered(registrationUserId);
            cardLayout.show(cardHost, needsRegistration ? "register" : "wallet");
            if (!needsRegistration) refresh();
        } catch (SQLException e) {
            log.error("Gagal cek status registrasi TeMa Pay untuk userId={}", registrationUserId, e);
            JOptionPane.showMessageDialog(this, "Gagal cek status TeMa Pay: " + e.getMessage());
        }
    }

    private JPanel buildRegisterPromptPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Kamu belum daftar TeMa Pay");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel desc = new JLabel("Daftar sekali di sini, otomatis berlaku untuk semua wallet TeMa kamu.");
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton = new JButton("Daftar TeMa Pay Sekarang");
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.addActionListener(e -> openRegisterDialog());

        inner.add(title);
        inner.add(Box.createVerticalStrut(8));
        inner.add(desc);
        inner.add(Box.createVerticalStrut(16));
        inner.add(registerButton);
        panel.add(inner);
        return panel;
    }

    private void openRegisterDialog() {
        JPasswordField pinField = new JPasswordField(6);
        JPasswordField confirmField = new JPasswordField(6);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Buat PIN TeMa Pay (6 digit):"));
        form.add(pinField);
        form.add(new JLabel("Konfirmasi PIN:"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(this, form, "Daftar TeMa Pay", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String pin = new String(pinField.getPassword());
        String confirm = new String(confirmField.getPassword());
        if (!pin.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi PIN tidak cocok.");
            return;
        }
        try {
            transactionService.registerTemaPay(registrationUserId, pin);
            JOptionPane.showMessageDialog(this, "Berhasil daftar TeMa Pay!");
            refreshOrPromptRegistration();
        } catch (SQLException e) {
            log.error("Gagal daftar TeMa Pay userId={}", registrationUserId, e);
            JOptionPane.showMessageDialog(this, "Gagal daftar TeMa Pay: " + e.getMessage());
        }
    }

    private JPanel buildWalletPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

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
        JButton exportButton = new JButton("Export CSV");
        exportButton.addActionListener(e -> exportToCsv());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());
        buttonRow.add(transferButton);
        buttonRow.add(exportButton);
        buttonRow.add(refreshButton);
        top.add(buttonRow, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        return panel;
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

            currentTransactions = txDAO.findByWallet(wallet.getId());
            tableModel.setRowCount(0);
            for (TemaPayTransaction tx : currentTransactions) {
                String tanda = isCredit(tx) ? "+" : "-";
                tableModel.addRow(new Object[]{
                        tx.getCreatedAt(), tx.getTipe().name(),
                        tanda + rupiah(tx.getJumlah()), tx.getKeterangan()
                });
            }
        } catch (SQLException e) {
            log.error("Gagal memuat data TeMa Pay untuk {} id={}", ownerType, ownerId, e);
            JOptionPane.showMessageDialog(this, "Gagal memuat data TeMa Pay: " + e.getMessage());
        }
    }

    private boolean isCredit(TemaPayTransaction tx) {
        return tx.getTipe() == TemaPayTransaction.Tipe.TOPUP
                || tx.getTipe() == TemaPayTransaction.Tipe.TRANSFER_IN
                || tx.getTipe() == TemaPayTransaction.Tipe.RECEIVE_PAYMENT
                || tx.getTipe() == TemaPayTransaction.Tipe.BILL_REVENUE;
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
            log.error("Top up gagal untuk {} id={}", ownerType, ownerId, e);
            JOptionPane.showMessageDialog(this, "Top up gagal: " + e.getMessage());
        }
    }

    private void doTransfer() {
        JComboBox<OwnerType> targetTypeCombo = new JComboBox<>(new OwnerType[]{OwnerType.USER, OwnerType.MERCHANT});
        JTextField targetIdField = new JTextField(15);
        JTextField jumlahField = new JTextField(15);
        JTextField keteranganField = new JTextField(15);
        JPasswordField pinField = new JPasswordField(6);

        JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
        form.add(new JLabel("Transfer ke:"));
        form.add(targetTypeCombo);
        form.add(new JLabel("Username (User) / Nama Toko (Merchant):"));
        form.add(targetIdField);
        form.add(new JLabel("Jumlah (Rp):"));
        form.add(jumlahField);
        form.add(new JLabel("Keterangan:"));
        form.add(keteranganField);
        form.add(new JLabel("PIN TeMa Pay:"));
        form.add(pinField);

        int result = JOptionPane.showConfirmDialog(this, form, "Transfer Saldo TeMa Pay", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            TemaPayWallet fromWallet = getWallet();
            BigDecimal jumlah = new BigDecimal(jumlahField.getText().trim());
            String pin = new String(pinField.getPassword());
            transactionService.transfer(fromWallet, (OwnerType) targetTypeCombo.getSelectedItem(),
                    targetIdField.getText().trim(), jumlah, keteranganField.getText().trim(), pin);
            refresh();
            JOptionPane.showMessageDialog(this, "Transfer berhasil.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Nominal tidak valid.");
        } catch (SQLException e) {
            log.error("Transfer gagal dari {} id={}", ownerType, ownerId, e);
            JOptionPane.showMessageDialog(this, "Transfer gagal: " + e.getMessage());
        }
    }

    private void exportToCsv() {
        if (currentTransactions == null || currentTransactions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada transaksi untuk di-export.");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("riwayat_temapay.csv"));
        int choice = fileChooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Tanggal,Tipe,Jumlah,Keterangan");
            for (TemaPayTransaction tx : currentTransactions) {
                String tanda = isCredit(tx) ? "+" : "-";
                writer.println(String.join(",",
                        csvEscape(String.valueOf(tx.getCreatedAt())),
                        csvEscape(tx.getTipe().name()),
                        csvEscape(tanda + tx.getJumlah()),
                        csvEscape(tx.getKeterangan() == null ? "" : tx.getKeterangan())
                ));
            }
            JOptionPane.showMessageDialog(this, "Berhasil export ke " + file.getAbsolutePath());
        } catch (IOException e) {
            log.error("Gagal export CSV ke {}", file, e);
            JOptionPane.showMessageDialog(this, "Gagal export CSV: " + e.getMessage());
        }
    }

    private String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String rupiah(BigDecimal value) {
        return "Rp " + String.format("%,.0f", value).replace(',', '.');
    }
}
