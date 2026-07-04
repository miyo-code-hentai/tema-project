package com.tema.merchant.ui;

import com.tema.common.dao.MerchantDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ProfileEditPanel extends JPanel {

    private final User currentUser;
    private final Merchant merchant;
    private final MerchantDAO merchantDAO = new MerchantDAO();
    private final UserDAO userDAO = new UserDAO();

    private final JTextField namaTokoField = new JTextField(20);
    private final JTextArea deskripsiTokoField = new JTextArea(3, 20);
    private final JTextArea alamatTokoField = new JTextArea(3, 20);
    private final JTextField logoField = new JTextField(20);

    private final JTextField emailField = new JTextField(20);
    private final JTextField noHpField = new JTextField(20);

    private final JLabel statusLabel = new JLabel(" ");

    public ProfileEditPanel(User currentUser, Merchant merchant) {
        this.currentUser = currentUser;
        this.merchant = merchant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        int row = 0;

        JLabel tokoTitle = new JLabel("Profil Toko");
        tokoTitle.setFont(tokoTitle.getFont().deriveFont(Font.BOLD, 14f));
        gbc.gridy = row++; gbc.gridwidth = 2; form.add(tokoTitle, gbc); gbc.gridwidth = 1;

        gbc.gridy = row; form.add(new JLabel("Nama Toko"), gbc);
        gbc.gridx = 1; form.add(namaTokoField, gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Deskripsi Toko"), gbc);
        deskripsiTokoField.setLineWrap(true);
        gbc.gridx = 1; form.add(new JScrollPane(deskripsiTokoField), gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Alamat Toko"), gbc);
        alamatTokoField.setLineWrap(true);
        gbc.gridx = 1; form.add(new JScrollPane(alamatTokoField), gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Path Logo Toko"), gbc);
        gbc.gridx = 1; form.add(logoField, gbc); gbc.gridx = 0; row++;

        JButton saveTokoButton = new JButton("Simpan Profil Toko");
        saveTokoButton.addActionListener(e -> saveToko());
        gbc.gridy = row; gbc.gridwidth = 2; form.add(saveTokoButton, gbc); gbc.gridwidth = 1; row++;

        JLabel pribadiTitle = new JLabel("Profil Pribadi (akun TeMa)");
        pribadiTitle.setFont(pribadiTitle.getFont().deriveFont(Font.BOLD, 14f));
        gbc.gridy = row++; gbc.gridwidth = 2; form.add(pribadiTitle, gbc); gbc.gridwidth = 1;

        gbc.gridy = row; form.add(new JLabel("Email"), gbc);
        gbc.gridx = 1; form.add(emailField, gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("No. HP"), gbc);
        gbc.gridx = 1; form.add(noHpField, gbc); gbc.gridx = 0; row++;

        JButton savePribadiButton = new JButton("Simpan Profil Pribadi");
        savePribadiButton.addActionListener(e -> savePribadi());
        gbc.gridy = row; gbc.gridwidth = 2; form.add(savePribadiButton, gbc); gbc.gridwidth = 1; row++;

        JButton changePasswordButton = new JButton("Ganti Password");
        changePasswordButton.addActionListener(e -> changePassword());
        gbc.gridy = row++; form.add(changePasswordButton, gbc);

        statusLabel.setForeground(Color.RED);
        gbc.gridy = row; form.add(statusLabel, gbc);

        add(form, BorderLayout.NORTH);
        loadValues();
    }

    private void loadValues() {
        namaTokoField.setText(merchant.getNamaToko());
        deskripsiTokoField.setText(merchant.getDeskripsiToko());
        alamatTokoField.setText(merchant.getAlamatToko());
        logoField.setText(merchant.getLogoToko());
        emailField.setText(currentUser.getEmail());
        noHpField.setText(currentUser.getNoHp());
    }

    private void saveToko() {
        try {
            merchant.setNamaToko(namaTokoField.getText().trim());
            merchant.setDeskripsiToko(deskripsiTokoField.getText().trim());
            merchant.setAlamatToko(alamatTokoField.getText().trim());
            merchant.setLogoToko(logoField.getText().trim());
            merchantDAO.updateProfile(merchant);
            statusLabel.setForeground(new Color(0, 140, 0));
            statusLabel.setText("Profil toko berhasil disimpan.");
        } catch (SQLException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Gagal menyimpan profil toko: " + e.getMessage());
        }
    }

    private void savePribadi() {
        String email = emailField.getText().trim();
        if (!ValidationUtil.isValidEmail(email)) {
            statusLabel.setText("Email tidak valid.");
            return;
        }
        try {
            currentUser.setEmail(email);
            currentUser.setNoHp(noHpField.getText().trim());
            userDAO.updateProfile(currentUser);
            statusLabel.setForeground(new Color(0, 140, 0));
            statusLabel.setText("Profil pribadi berhasil disimpan.");
        } catch (SQLException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Gagal menyimpan profil pribadi: " + e.getMessage());
        }
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirmPass = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Password lama:")); panel.add(oldPass);
        panel.add(new JLabel("Password baru:")); panel.add(newPass);
        panel.add(new JLabel("Konfirmasi password baru:")); panel.add(confirmPass);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ganti Password", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String oldPwd = new String(oldPass.getPassword());
        String newPwd = new String(newPass.getPassword());
        String confirmPwd = new String(confirmPass.getPassword());

        if (!PasswordUtil.verify(oldPwd, currentUser.getPasswordHash())) {
            JOptionPane.showMessageDialog(this, "Password lama salah.");
            return;
        }
        if (!ValidationUtil.isValidPassword(newPwd) || !newPwd.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "Password baru tidak valid atau konfirmasi tidak cocok.");
            return;
        }
        try {
            String newHash = PasswordUtil.hash(newPwd);
            userDAO.updatePassword(currentUser.getId(), newHash);
            currentUser.setPasswordHash(newHash);
            JOptionPane.showMessageDialog(this, "Password berhasil diganti.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal ganti password: " + e.getMessage());
        }
    }
}
