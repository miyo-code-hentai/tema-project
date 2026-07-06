package com.tema.user.ui;

import com.tema.common.dao.TemaPayWalletDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ValidationUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(RegisterFrame.class);

    private final JTextField usernameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmPasswordField = new JPasswordField(18);
    private final JTextField noHpField = new JTextField(18);
    private final JTextArea alamatField = new JTextArea(3, 18);
    private final JLabel statusLabel = new JLabel(" ");

    private final UserDAO userDAO = new UserDAO();
    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();

    public RegisterFrame() {
        setTitle("TeMa - Daftar Akun");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(440, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Daftar Akun TeMa");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        int row = 0;

        gbc.gridy = row++; form.add(new JLabel("Username"), gbc);
        gbc.gridy = row++; form.add(usernameField, gbc);

        gbc.gridy = row++; form.add(new JLabel("Email"), gbc);
        gbc.gridy = row++; form.add(emailField, gbc);

        gbc.gridy = row++; form.add(new JLabel("Password (min. 6 karakter)"), gbc);
        gbc.gridy = row++; form.add(passwordField, gbc);

        gbc.gridy = row++; form.add(new JLabel("Konfirmasi Password"), gbc);
        gbc.gridy = row++; form.add(confirmPasswordField, gbc);

        gbc.gridy = row++; form.add(new JLabel("No. HP"), gbc);
        gbc.gridy = row++; form.add(noHpField, gbc);

        gbc.gridy = row++; form.add(new JLabel("Alamat"), gbc);
        alamatField.setLineWrap(true);
        alamatField.setWrapStyleWord(true);
        gbc.gridy = row++; form.add(new JScrollPane(alamatField), gbc);

        statusLabel.setForeground(Color.RED);
        gbc.gridy = row++; form.add(statusLabel, gbc);

        JButton registerButton = new JButton("Daftar");
        registerButton.addActionListener(e -> doRegister());
        gbc.gridy = row++; form.add(registerButton, gbc);

        JButton backToLogin = new JButton("Sudah punya akun? Login");
        backToLogin.setBorderPainted(false);
        backToLogin.setContentAreaFilled(false);
        backToLogin.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        gbc.gridy = row++; form.add(backToLogin, gbc);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String noHp = noHpField.getText().trim();
        String alamat = alamatField.getText().trim();

        // ---- Validasi input ----
        if (!ValidationUtil.isValidUsername(username)) {
            statusLabel.setText("Username 3-20 karakter, hanya huruf/angka/underscore.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            statusLabel.setText("Format email tidak valid.");
            return;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            statusLabel.setText("Password minimal 6 karakter.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            statusLabel.setText("Konfirmasi password tidak cocok.");
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                statusLabel.setText("Username sudah dipakai.");
                return;
            }
            if (userDAO.emailExists(email)) {
                statusLabel.setText("Email sudah terdaftar.");
                return;
            }

            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPasswordHash(PasswordUtil.hash(password));
            newUser.setNoHp(noHp);
            newUser.setAlamat(alamat);

            User saved = userDAO.register(newUser);

            // Setiap user baru otomatis dapat wallet TeMa Pay dengan saldo 0
            walletDAO.createWallet(OwnerType.USER, saved.getId());

            JOptionPane.showMessageDialog(this,
                    "Registrasi berhasil! Silakan login.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

            new LoginFrame().setVisible(true);
            dispose();

        } catch (SQLException ex) {
            statusLabel.setText("Gagal konek ke database.");
            log.error("Gagal konek ke database", ex);
        }
    }
}
