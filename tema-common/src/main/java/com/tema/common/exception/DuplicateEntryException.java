package com.tema.common.exception;

import java.sql.SQLException;

/** Dilempar kalau data yang harus unik (username, email, nama toko, dll) sudah dipakai. */
public class DuplicateEntryException extends SQLException {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
