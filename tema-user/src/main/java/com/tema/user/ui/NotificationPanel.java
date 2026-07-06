package com.tema.user.ui;

import com.tema.common.dao.NotificationDAO;
import com.tema.common.model.Notification;
import com.tema.common.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class NotificationPanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(NotificationPanel.class);

    private final User currentUser;
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final Runnable onRead; // dipanggil setelah markAllRead, buat update badge di tab

    public NotificationPanel(User currentUser, Runnable onRead) {
        this.currentUser = currentUser;
        this.onRead = onRead;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadNotifications());
        JButton markReadButton = new JButton("Tandai Semua Sudah Dibaca");
        markReadButton.addActionListener(e -> markAllRead());
        buttonRow.add(refreshButton);
        buttonRow.add(markReadButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(listModel)), BorderLayout.CENTER);

        loadNotifications();
    }

    public void loadNotifications() {
        try {
            listModel.clear();
            var notifications = notificationDAO.findByUser(currentUser.getId());
            if (notifications.isEmpty()) {
                listModel.addElement("Belum ada notifikasi.");
            }
            for (Notification n : notifications) {
                String prefix = n.isRead() ? "" : "[BARU] ";
                listModel.addElement(prefix + n.getJudul() + " — " + n.getPesan() + " (" + n.getCreatedAt() + ")");
            }
        } catch (SQLException e) {
            log.error("Gagal memuat notifikasi", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat notifikasi: " + e.getMessage());
        }
    }

    private void markAllRead() {
        try {
            notificationDAO.markAllRead(currentUser.getId());
            loadNotifications();
            if (onRead != null) onRead.run();
        } catch (SQLException e) {
            log.error("Gagal menandai notifikasi terbaca", e);
            JOptionPane.showMessageDialog(this, "Gagal menandai notifikasi: " + e.getMessage());
        }
    }
}
