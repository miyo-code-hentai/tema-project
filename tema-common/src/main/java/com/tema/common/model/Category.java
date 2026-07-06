package com.tema.common.model;

public class Category {
    private int id;
    private String namaKategori;

    public Category() {}

    public Category(int id, String namaKategori) {
        this.id = id;
        this.namaKategori = namaKategori;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    @Override
    public String toString() { return namaKategori; } // biar enak dipakai di JComboBox
}
