package com.tema.common.exception;

import java.sql.SQLException;

/** Dilempar kalau merchant mencoba berjualan padahal status toko belum di-approve admin. */
public class MerchantNotApprovedException extends SQLException {
    public MerchantNotApprovedException(String message) {
        super(message);
    }
}
