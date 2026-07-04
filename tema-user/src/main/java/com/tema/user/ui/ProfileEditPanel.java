package com.tema.user.ui;

import com.tema.common.dao.UserDAO;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ProfileEditPanel extends JPanel {

    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();

    private final JTextField usernameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField noHpField = new JTextField(20);
    private final JTextArea alamatField = new JTextArea(3, 20);
    private final JTextField fotoProfilField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");

    public ProfileEditPanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        int row = 0;

        gbc.gridy = row; form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1; form.add(usernameField, gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Email"), gbc);
        gbc.gridx = 1; form.add(emailField, gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("No. HP"), gbc);
        gbc.gridx = 1; form.add(noHpField, gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Alamat"), gbc);
        alamatField.setLineWrap(true);
        gbc.gridx = 1; form.add(new JScrollPane(alamatField), gbc); gbc.gridx = 0; row++;

        gbc.gridy = row; form.add(new JLabel("Path Foto Profil"), gbc);
        gbc.gridx = 1; form.add(fotoProfilField, gbc); gbc.gridx = 0; row++;

        JButton saveButton = new JButton("Simpan Perubahan");
        saveButton.addActionListener(e -> saveProfile());
        gbc.gridy = row; gbc.gridwidth = 2; form.add(saveButton, gbc); row++;

        JButton changePasswordButton = new JButton("Ganti Password");
        changePasswordButton.addActionListener(e -> changePassword());
        gbc.gridy = row; form.add(changePasswordButton, gbc); row++;

        statusLabel.setForeground(Color.RED);
        gbc.gridy = row; form.add(statusLabel, gbc);

        add(form, BorderLayout.NORTH);
        loadCurrentValues();
    }

    private void loadCurrentValues() {
        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        noHpField.setText(currentUser.getNoHp());
        alamatField.setText(currentUser.getAlamat());
        fotoProfilField.setText(currentUser.getFotoProfil());
    }

    private void saveProfile() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        if (!ValidationUtil.isValidUsername(username)) {
            statusLabel.setText("Username tidak valid.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            statusLabel.setText("Email tidak valid.");
            return;
        }

        try {
            currentUser.setUsername(username);
            currentUser.setEmail(email);
            currentUser.setNoHp(noHpField.getText().trim());
            currentUser.setAlamat(alamatField.getText().trim());
            currentUser.setFotoProfil(fotoProfilField.getText().trim());
            userDAO.updateProfile(currentUser);

            statusLabel.setForeground(new Color(0, 140, 0));
            statusLabel.setText("Profil berhasil disimpan.");
        } catch (SQLException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirmPass = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Password lama:"));
        panel.add(oldPass);
        panel.add(new JLabel("Password baru:"));
        panel.add(newPass);
        panel.add(new JLabel("Konfirmasi password baru:"));
        panel.add(confirmPass);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ganti Password", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String oldPwd = new String(oldPass.getPassword());
        String newPwd = new String(newPass.getPassword());
        String confirmPwd = new String(confirmPass.getPassword());

        if (!PasswordUtil.verify(oldPwd, currentUser.getPasswordHash())) {
            JOptionPane.showMessageDialog(this, "Password lama salah.");
            return;
        }
        if (!ValidationUtil.isValidPassword(newPwd)) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter.");
            return;
        }
        if (!newPwd.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok.");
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
