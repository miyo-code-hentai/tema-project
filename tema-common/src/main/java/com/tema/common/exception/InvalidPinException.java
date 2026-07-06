package com.tema.common.exception;

import java.sql.SQLException;

/** Dilempar kalau PIN TeMa Pay salah, atau user belum daftar TeMa Pay sama sekali. */
public class InvalidPinException extends SQLException {
    public InvalidPinException(String message) {
        super(message);
    }
}
