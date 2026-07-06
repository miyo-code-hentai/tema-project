package com.tema.admin.ui;

import com.tema.common.dao.AdminDAO;
import com.tema.common.model.Admin;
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
    private final AdminDAO adminDAO = new AdminDAO();

    public LoginFrame() {
        setTitle("TeMa Admin - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 340);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("TeMa Admin");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JToggleButton themeToggle = new JToggleButton("\uD83C\uDF19");
        themeToggle.addActionListener(e -> ThemeManager.toggle());
        header.add(title, BorderLayout.WEST);
        header.add(themeToggle, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0; form.add(new JLabel("Username Admin"), gbc);
        gbc.gridy = 1; form.add(usernameField, gbc);
        gbc.gridy = 2; form.add(new JLabel("Password"), gbc);
        gbc.gridy = 3; form.add(passwordField, gbc);

        statusLabel.setForeground(Color.RED);
        gbc.gridy = 4; form.add(statusLabel, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);
        gbc.gridy = 5; form.add(loginButton, gbc);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            Admin admin = adminDAO.findByUsername(username);
            if (admin == null || !PasswordUtil.verify(password, admin.getPasswordHash())) {
                statusLabel.setText("Username atau password salah.");
                return;
            }
            new MainFrame(admin).setVisible(true);
            dispose();
        } catch (SQLException e) {
            statusLabel.setText("Gagal konek ke database.");
            log.error("Gagal konek ke database", e);
        }
    }
}
