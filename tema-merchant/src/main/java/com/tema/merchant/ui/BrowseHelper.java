package com.tema.merchant.ui;

import java.math.BigDecimal;

public class BrowseHelper {
    public static String formatRupiah(BigDecimal value) {
        return "Rp " + String.format("%,.0f", value).replace(',', '.');
    }
}
