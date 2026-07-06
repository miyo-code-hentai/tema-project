package com.tema.common.model;

public class Biller {
    private int id;
    private String kategori;
    private String nama;

    public Biller() {}

    public Biller(int id, String kategori, String nama) {
        this.id = id;
        this.kategori = kategori;
        this.nama = nama;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    @Override
    public String toString() { return kategori + " - " + nama; } // biar enak dipakai di JComboBox
}
