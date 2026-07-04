package com.tema.common.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    private PasswordUtil() {}

    /** Hash password mentah sebelum disimpan ke database. */
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /** Cek password mentah (dari form login) terhadap hash yang tersimpan di DB. */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) return false;
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            // hash tidak valid / rusak
            return false;
        }
    }

    /**
     * Jalankan class ini langsung untuk generate hash password admin,
     * lalu copy hasilnya ke query INSERT admins di schema.sql.
     * Contoh run: java -cp ... com.tema.common.util.PasswordUtil admin123
     */
    public static void main(String[] args) {
        String pwd = args.length > 0 ? args[0] : "admin123";
        System.out.println("Password : " + pwd);
        System.out.println("Hash BCrypt : " + hash(pwd));
    }
}
