package com.tema.user.ui;

import com.tema.common.dao.UserAddressDAO;
import com.tema.common.model.UserAddress;
import com.tema.common.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AddressManagePanel extends JPanel {

    private static final Logger log = LoggerFactory.getLogger(AddressManagePanel.class);

    private final User currentUser;
    private final UserAddressDAO addressDAO = new UserAddressDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Label", "Alamat Lengkap", "Utama?"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private List<UserAddress> currentAddresses;

    public AddressManagePanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Tambah Alamat");
        addButton.addActionListener(e -> addAddress());
        JButton setDefaultButton = new JButton("Jadikan Alamat Utama");
        setDefaultButton.addActionListener(e -> setDefault());
        JButton deleteButton = new JButton("Hapus Alamat");
        deleteButton.addActionListener(e -> deleteAddress());
        buttonRow.add(addButton);
        buttonRow.add(setDefaultButton);
        buttonRow.add(deleteButton);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadAddresses();
    }

    private void loadAddresses() {
        try {
            currentAddresses = addressDAO.findByUser(currentUser.getId());
            tableModel.setRowCount(0);
            for (UserAddress a : currentAddresses) {
                tableModel.addRow(new Object[]{a.getLabel(), a.getAlamatLengkap(), a.isDefault() ? "Ya" : ""});
            }
        } catch (SQLException e) {
            log.error("Gagal memuat alamat", e);
            JOptionPane.showMessageDialog(this, "Gagal memuat alamat: " + e.getMessage());
        }
    }

    private void addAddress() {
        JTextField labelField = new JTextField(20);
        JTextArea alamatField = new JTextArea(3, 20);
        JCheckBox defaultCheck = new JCheckBox("Jadikan alamat utama");

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Label (contoh: Rumah, Kantor):"));
        form.add(labelField);
        form.add(new JLabel("Alamat Lengkap:"));
        form.add(new JScrollPane(alamatField));
        form.add(defaultCheck);

        int result = JOptionPane.showConfirmDialog(this, form, "Tambah Alamat", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        if (labelField.getText().trim().isEmpty() || alamatField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Label dan alamat wajib diisi.");
            return;
        }

        try {
            UserAddress address = new UserAddress();
            address.setUserId(currentUser.getId());
            address.setLabel(labelField.getText().trim());
            address.setAlamatLengkap(alamatField.getText().trim());
            address.setDefault(defaultCheck.isSelected());
            addressDAO.create(address);
            loadAddresses();
        } catch (SQLException e) {
            log.error("Gagal menambah alamat", e);
            JOptionPane.showMessageDialog(this, "Gagal menambah alamat: " + e.getMessage());
        }
    }

    private void setDefault() {
        UserAddress selected = getSelected();
        if (selected == null) return;
        try {
            addressDAO.setAsDefault(currentUser.getId(), selected.getId());
            loadAddresses();
        } catch (SQLException e) {
            log.error("Gagal set alamat utama", e);
            JOptionPane.showMessageDialog(this, "Gagal menjadikan alamat utama: " + e.getMessage());
        }
    }

    private void deleteAddress() {
        UserAddress selected = getSelected();
        if (selected == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus alamat '" + selected.getLabel() + "'?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            addressDAO.delete(selected.getId(), currentUser.getId());
            loadAddresses();
        } catch (SQLException e) {
            log.error("Gagal menghapus alamat", e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus alamat: " + e.getMessage());
        }
    }

    private UserAddress getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih alamat dulu.");
            return null;
        }
        return currentAddresses.get(row);
    }
}
