package com.tema.common.exception;

import java.sql.SQLException;

/**
 * Dilempar kalau saldo TeMa Pay tidak cukup untuk checkout/transfer.
 * Extends SQLException (bukan RuntimeException) supaya kompatibel dengan
 * semua method DAO/service yang sudah menyatakan "throws SQLException" —
 * tidak perlu ubah signature di mana-mana, tapi kode pemanggil yang mau
 * pesan lebih spesifik bisa catch InsufficientBalanceException duluan.
 */
public class InsufficientBalanceException extends SQLException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
