package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Announcement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {

    public Announcement create(String judul, String isi) throws SQLException {
        String sql = "INSERT INTO announcements (judul, isi) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, judul);
            ps.setString(2, isi);
            ps.executeUpdate();
            Announcement a = new Announcement();
            a.setJudul(judul);
            a.setIsi(isi);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getInt(1));
            }
            return a;
        }
    }

    public List<Announcement> findAll() throws SQLException {
        String sql = "SELECT * FROM announcements ORDER BY created_at DESC";
        List<Announcement> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Announcement(rs.getInt("id"), rs.getString("judul"),
                        rs.getString("isi"), rs.getTimestamp("created_at")));
            }
        }
        return list;
    }
}
