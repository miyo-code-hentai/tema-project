package com.tema.merchant.ui;

import com.tema.common.dao.MerchantDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.Merchant;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ThemeManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Login TeMa Merchant memakai kredensial akun TeMa (users) yang sama.
 * Kalau user belum punya profil toko (belum ada row di merchants),
 * diarahkan ke MerchantRegisterFrame untuk daftar jadi merchant dulu.
 */
public class LoginFrame extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(LoginFrame.class);

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel statusLabel = new JLabel(" ");

    private final UserDAO userDAO = new UserDAO();
    private final MerchantDAO merchantDAO = new MerchantDAO();

    public LoginFrame() {
        setTitle("TeMa Merchant - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Masuk ke TeMa Merchant");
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

        gbc.gridy = 0; form.add(new JLabel("Username akun TeMa"), gbc);
        gbc.gridy = 1; form.add(usernameField, gbc);
        gbc.gridy = 2; form.add(new JLabel("Password"), gbc);
        gbc.gridy = 3; form.add(passwordField, gbc);

        statusLabel.setForeground(Color.RED);
        gbc.gridy = 4; form.add(statusLabel, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);
        gbc.gridy = 5; form.add(loginButton, gbc);

        JLabel note = new JLabel("<html><i>Belum punya akun TeMa? Daftar dulu lewat aplikasi TeMa (user).</i></html>");
        gbc.gridy = 6; form.add(note, gbc);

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

            Merchant merchant = merchantDAO.findByUserId(user.getId());
            if (merchant == null) {
                new MerchantRegisterFrame(user).setVisible(true);
                dispose();
                return;
            }

            switch (merchant.getStatus()) {
                case pending -> statusLabel.setText("Toko kamu masih menunggu approval admin. Coba lagi nanti.");
                case rejected -> statusLabel.setText("Pendaftaran toko kamu ditolak admin. Hubungi admin untuk info lebih lanjut.");
                case approved -> {
                    new MainFrame(user, merchant).setVisible(true);
                    dispose();
                }
            }

        } catch (SQLException ex) {
            statusLabel.setText("Gagal konek ke database.");
            log.error("Gagal konek ke database", ex);
        }
    }
}
