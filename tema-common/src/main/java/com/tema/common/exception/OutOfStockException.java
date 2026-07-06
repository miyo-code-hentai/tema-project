package com.tema.common.exception;

import java.sql.SQLException;

/** Dilempar kalau stok produk tidak cukup saat checkout. */
public class OutOfStockException extends SQLException {
    public OutOfStockException(String message) {
        super(message);
    }
}
