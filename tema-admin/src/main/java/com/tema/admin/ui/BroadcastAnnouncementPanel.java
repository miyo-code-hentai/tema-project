package com.tema.admin.ui;

import com.tema.common.dao.AnnouncementDAO;
import com.tema.common.dao.AuditLogDAO;
import com.tema.common.dao.NotificationDAO;
import com.tema.common.dao.UserDAO;
import com.tema.common.model.Admin;
import com.tema.common.model.Announcement;
import com.tema.common.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Broadcast pengumuman ke semua user. Selain disimpan di tabel `announcements`
 * (bisa dilihat riwayatnya), setiap broadcast juga membuat 1 baris notifikasi
 * untuk tiap user aktif, supaya langsung muncul di tab Notifikasi TeMa (user).
 */
public class BroadcastAnnouncementPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(BroadcastAnnouncementPanel.class);

    private final Admin admin;
    private final AnnouncementDAO announcementDAO = new AnnouncementDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private final JTextField judulField = new JTextField(30);
    private final JTextArea isiField = new JTextArea(5, 30);
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    public BroadcastAnnouncementPanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new BorderLayout(4, 4));
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(new JLabel("Judul Pengumuman:"));
        fields.add(judulField);
        fields.add(Box.createVerticalStrut(6));
        fields.add(new JLabel("Isi:"));
        isiField.setLineWrap(true);
        isiField.setWrapStyleWord(true);
        fields.add(new JScrollPane(isiField));

        JButton sendButton = new JButton("Kirim ke Semua User");
        sendButton.addActionListener(e -> broadcast());

        form.add(fields, BorderLayout.CENTER);
        form.add(sendButton, BorderLayout.SOUTH);
        form.setBorder(BorderFactory.createTitledBorder("Buat Pengumuman Baru"));

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Riwayat Pengumuman"));
        historyPanel.add(new JScrollPane(new JList<>(historyModel)), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(historyPanel, BorderLayout.CENTER);

        loadHistory();
    }

    private void loadHistory() {
        try {
            historyModel.clear();
            for (Announcement a : announcementDAO.findAll()) {
                historyModel.addElement("[" + a.getCreatedAt() + "] " + a.getJudul() + " — " + a.getIsi());
            }
        } catch (SQLException e) {
            log.error("Gagal memuat riwayat pengumuman", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat: " + e.getMessage());
        }
    }

    private void broadcast() {
        String judul = judulField.getText().trim();
        String isi = isiField.getText().trim();
        if (judul.isEmpty() || isi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul dan isi wajib diisi.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Kirim pengumuman ini ke SEMUA user terdaftar?", "Konfirmasi Broadcast", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            announcementDAO.create(judul, isi);

            List<User> allUsers = userDAO.findAll();
            for (User u : allUsers) {
                notificationDAO.create(u.getId(), "[Pengumuman] " + judul, isi);
            }

            auditLogDAO.log(admin.getId(), "BROADCAST_ANNOUNCEMENT",
                    "Judul: " + judul + " | Dikirim ke " + allUsers.size() + " user");

            JOptionPane.showMessageDialog(this, "Pengumuman terkirim ke " + allUsers.size() + " user.");
            judulField.setText("");
            isiField.setText("");
            loadHistory();
        } catch (SQLException e) {
            log.error("Gagal broadcast pengumuman", e);
            JOptionPane.showMessageDialog(this, "Gagal mengirim pengumuman: " + e.getMessage());
        }
    }
}
