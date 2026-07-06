package com.tema.user.ui;

import com.tema.common.dao.PasswordResetOtpDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.PasswordResetOtp;
import com.tema.common.model.User;
import com.tema.common.util.PasswordUtil;
import com.tema.common.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Simulasi alur lupa password pakai OTP 6 digit. Karena TeMa tidak
 * terhubung ke provider SMS/email sungguhan, OTP langsung ditampilkan
 * di dialog (mensimulasikan "OTP yang harusnya dikirim ke HP/email kamu").
 * Kalau nanti mau dihubungkan ke SMS/email asli, tinggal ganti bagian
 * showOtpToUser() di bawah ini dengan pemanggilan API pengirim pesan.
 */
public class ForgotPasswordDialog extends JDialog {

    private static final Logger log = LoggerFactory.getLogger(ForgotPasswordDialog.class);
    private static final int OTP_VALID_MINUTES = 10;

    private final UserDAO userDAO = new UserDAO();
    private final PasswordResetOtpDAO otpDAO = new PasswordResetOtpDAO();

    private User targetUser;

    private final JTextField usernameField = new JTextField(18);
    private final JTextField otpField = new JTextField(18);
    private final JPasswordField newPasswordField = new JPasswordField(18);
    private final JPasswordField confirmPasswordField = new JPasswordField(18);
    private final JLabel statusLabel = new JLabel(" ");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    public ForgotPasswordDialog(Frame owner) {
        super(owner, "Lupa Password", true);
        setSize(420, 320);
        setLocationRelativeTo(owner);

        cardPanel.add(buildStep1Panel(), "step1");
        cardPanel.add(buildStep2Panel(), "step2");
        setContentPane(cardPanel);
    }

    private JPanel buildStep1Panel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Masukkan username akun kamu");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Username:"));
        form.add(usernameField);

        JButton sendOtpButton = new JButton("Kirim Kode OTP");
        sendOtpButton.addActionListener(e -> sendOtp());

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(sendOtpButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStep2Panel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Masukkan kode OTP & password baru");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Kode OTP (6 digit):"));
        form.add(otpField);
        form.add(new JLabel("Password baru:"));
        form.add(newPasswordField);
        form.add(new JLabel("Konfirmasi password baru:"));
        form.add(confirmPasswordField);

        statusLabel.setForeground(Color.RED);
        form.add(statusLabel);

        JButton resetButton = new JButton("Reset Password");
        resetButton.addActionListener(e -> resetPassword());

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(resetButton, BorderLayout.SOUTH);
        return panel;
    }

    private void sendOtp() {
        String username = usernameField.getText().trim();
        if (!ValidationUtil.isNotEmpty(username)) {
            JOptionPane.showMessageDialog(this, "Username wajib diisi.");
            return;
        }
        try {
            targetUser = userDAO.findByUsername(username);
            if (targetUser == null) {
                JOptionPane.showMessageDialog(this, "Username tidak ditemukan.");
                return;
            }

            String otpCode = generateOtpCode();
            otpDAO.create(targetUser.getId(), otpCode, OTP_VALID_MINUTES);
            showOtpToUser(otpCode);

            cardLayout.show(cardPanel, "step2");
        } catch (SQLException e) {
            log.error("Gagal membuat OTP reset password untuk username={}", username, e);
            JOptionPane.showMessageDialog(this, "Gagal memproses permintaan: " + e.getMessage());
        }
    }

    /**
     * Simulasi pengiriman OTP: karena tidak ada integrasi SMS/email sungguhan,
     * kode OTP langsung ditampilkan di dialog. Di aplikasi produksi, baris ini
     * diganti pemanggilan API SMS gateway / email service.
     */
    private void showOtpToUser(String otpCode) {
        JOptionPane.showMessageDialog(this,
                "Kode OTP kamu: " + otpCode + "\n(berlaku " + OTP_VALID_MINUTES + " menit)\n\n" +
                        "Catatan: ini simulasi — di aplikasi asli, kode ini dikirim lewat SMS/email.",
                "Kode OTP", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetPassword() {
        String otpCode = otpField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!ValidationUtil.isValidPassword(newPassword)) {
            statusLabel.setText("Password baru minimal 6 karakter.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            statusLabel.setText("Konfirmasi password tidak cocok.");
            return;
        }

        try {
            PasswordResetOtp otp = otpDAO.findValid(targetUser.getId(), otpCode);
            if (otp == null) {
                statusLabel.setText("Kode OTP salah atau sudah kedaluwarsa.");
                return;
            }

            userDAO.updatePassword(targetUser.getId(), PasswordUtil.hash(newPassword));
            otpDAO.markUsed(otp.getId());

            JOptionPane.showMessageDialog(this, "Password berhasil direset. Silakan login dengan password baru.");
            dispose();
        } catch (SQLException e) {
            log.error("Gagal reset password untuk userId={}", targetUser.getId(), e);
            statusLabel.setText("Gagal reset password: " + e.getMessage());
        }
    }

    private String generateOtpCode() {
        SecureRandom random = new SecureRandom();
        return String.format("%06d", random.nextInt(1_000_000));
    }
}
