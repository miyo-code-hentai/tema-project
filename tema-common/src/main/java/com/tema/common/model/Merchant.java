package com.tema.common.model;

import java.sql.Timestamp;

public class Merchant {
    private int id;
    private int userId;
    private String namaToko;
    private String deskripsiToko;
    private String alamatToko;
    private String logoToko;
    private Timestamp createdAt;

    public Merchant() {}

    public Merchant(int id, int userId, String namaToko, String deskripsiToko,
                     String alamatToko, String logoToko, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.namaToko = namaToko;
        this.deskripsiToko = deskripsiToko;
        this.alamatToko = alamatToko;
        this.logoToko = logoToko;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getNamaToko() { return namaToko; }
    public void setNamaToko(String namaToko) { this.namaToko = namaToko; }

    public String getDeskripsiToko() { return deskripsiToko; }
    public void setDeskripsiToko(String deskripsiToko) { this.deskripsiToko = deskripsiToko; }

    public String getAlamatToko() { return alamatToko; }
    public void setAlamatToko(String alamatToko) { this.alamatToko = alamatToko; }

    public String getLogoToko() { return logoToko; }
    public void setLogoToko(String logoToko) { this.logoToko = logoToko; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
