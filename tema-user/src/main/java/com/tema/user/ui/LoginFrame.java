package com.tema.user.ui;

import com.tema.common.dao.UserDAO;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ThemeManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(LoginFrame.class);

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel statusLabel = new JLabel(" ");

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("TeMa - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 460);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // ---- Header + toggle theme ----
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Masuk ke TeMa");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JToggleButton themeToggle = new JToggleButton("\uD83C\uDF19"); // ikon bulan
        themeToggle.setToolTipText("Ganti tema Light/Dark");
        themeToggle.addActionListener(e -> ThemeManager.toggle());
        header.add(title, BorderLayout.WEST);
        header.add(themeToggle, BorderLayout.EAST);

        // ---- Form ----
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridy = 1;
        form.add(usernameField, gbc);

        gbc.gridy = 2;
        form.add(new JLabel("Password"), gbc);
        gbc.gridy = 3;
        form.add(passwordField, gbc);

        gbc.gridy = 4;
        statusLabel.setForeground(Color.RED);
        form.add(statusLabel, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);

        gbc.gridy = 5;
        form.add(loginButton, gbc);

        JButton registerLink = new JButton("Belum punya akun? Daftar di sini");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        gbc.gridy = 6;
        form.add(registerLink, gbc);

        JButton forgotPasswordLink = new JButton("Lupa password?");
        forgotPasswordLink.setBorderPainted(false);
        forgotPasswordLink.setContentAreaFilled(false);
        forgotPasswordLink.addActionListener(e -> new ForgotPasswordDialog(this).setVisible(true));
        gbc.gridy = 7;
        form.add(forgotPasswordLink, gbc);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Username dan password wajib diisi.");
            return;
        }

        try {
            User user = userDAO.findByUsername(username);
            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                statusLabel.setText("Username atau password salah.");
                return;
            }
            if (!user.isActive()) {
                statusLabel.setText("Akun kamu dinonaktifkan. Hubungi admin.");
                return;
            }

            statusLabel.setForeground(new Color(0, 140, 0));
            statusLabel.setText("Login berhasil!");

            new MainFrame(user).setVisible(true);
            dispose();

        } catch (SQLException ex) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Gagal konek ke database.");
            log.error("Gagal konek ke database", ex);
        }
    }
}
