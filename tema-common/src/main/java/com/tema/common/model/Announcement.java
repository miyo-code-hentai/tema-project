package com.tema.common.model;

import java.sql.Timestamp;

public class Announcement {
    private int id;
    private String judul;
    private String isi;
    private Timestamp createdAt;

    public Announcement() {}

    public Announcement(int id, String judul, String isi, Timestamp createdAt) {
        this.id = id;
        this.judul = judul;
        this.isi = isi;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getIsi() { return isi; }
    public void setIsi(String isi) { this.isi = isi; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
