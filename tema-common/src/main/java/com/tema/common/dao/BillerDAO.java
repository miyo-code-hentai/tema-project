package com.tema.common.dao;

import com.tema.common.db.DatabaseConnection;
import com.tema.common.model.Biller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillerDAO {

    public List<Biller> findAll() throws SQLException {
        String sql = "SELECT * FROM billers ORDER BY kategori, nama";
        List<Biller> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Biller(rs.getInt("id"), rs.getString("kategori"), rs.getString("nama")));
            }
        }
        return list;
    }

    public Biller findById(int id) throws SQLException {
        String sql = "SELECT * FROM billers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Biller(rs.getInt("id"), rs.getString("kategori"), rs.getString("nama")) : null;
            }
        }
    }
}
