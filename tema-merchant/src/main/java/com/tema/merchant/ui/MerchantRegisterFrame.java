package com.tema.merchant.ui;

import com.tema.common.dao.MerchantDAO;
import com.tema.common.dao.TemaPayWalletDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class MerchantRegisterFrame extends JFrame {

    private final User currentUser;
    private final MerchantDAO merchantDAO = new MerchantDAO();
    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();

    private final JTextField namaTokoField = new JTextField(20);
    private final JTextArea deskripsiField = new JTextArea(3, 20);
    private final JTextArea alamatField = new JTextArea(3, 20);
    private final JTextField logoField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");

    public MerchantRegisterFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle("Daftar Jadi Merchant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Lengkapi Profil Toko");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        int row = 0;

        gbc.gridy = row++; form.add(new JLabel("Nama Toko"), gbc);
        gbc.gridy = row++; form.add(namaTokoField, gbc);

        gbc.gridy = row++; form.add(new JLabel("Deskripsi Toko"), gbc);
        deskripsiField.setLineWrap(true);
        gbc.gridy = row++; form.add(new JScrollPane(deskripsiField), gbc);

        gbc.gridy = row++; form.add(new JLabel("Alamat Toko"), gbc);
        alamatField.setLineWrap(true);
        gbc.gridy = row++; form.add(new JScrollPane(alamatField), gbc);

        gbc.gridy = row++; form.add(new JLabel("Path Logo Toko"), gbc);
        gbc.gridy = row++; form.add(logoField, gbc);

        statusLabel.setForeground(Color.RED);
        gbc.gridy = row++; form.add(statusLabel, gbc);

        JButton submitButton = new JButton("Daftar Jadi Merchant");
        submitButton.addActionListener(e -> submit());
        gbc.gridy = row; form.add(submitButton, gbc);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void submit() {
        String namaToko = namaTokoField.getText().trim();
        if (namaToko.isEmpty()) {
            statusLabel.setText("Nama toko wajib diisi.");
            return;
        }

        try {
            if (merchantDAO.findByNamaToko(namaToko) != null) {
                statusLabel.setText("Nama toko sudah dipakai, pilih nama lain.");
                return;
            }

            Merchant merchant = new Merchant();
            merchant.setUserId(currentUser.getId());
            merchant.setNamaToko(namaToko);
            merchant.setDeskripsiToko(deskripsiField.getText().trim());
            merchant.setAlamatToko(alamatField.getText().trim());
            merchant.setLogoToko(logoField.getText().trim());

            Merchant saved = merchantDAO.register(merchant);

            // Merchant baru otomatis dapat wallet TeMa Pay toko, saldo 0
            walletDAO.createWallet(OwnerType.MERCHANT, saved.getId());

            JOptionPane.showMessageDialog(this,
                    "Pendaftaran toko berhasil dikirim! Toko kamu berstatus 'pending' sampai " +
                            "disetujui admin. Silakan login lagi nanti setelah di-approve.");
            new LoginFrame().setVisible(true);
            dispose();

        } catch (SQLException e) {
            statusLabel.setText("Gagal menyimpan: " + e.getMessage());
        }
    }
}
