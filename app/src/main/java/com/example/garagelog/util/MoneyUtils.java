package com.example.garagelog.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class MoneyUtils {
    private MoneyUtils() { }

    // 123456 -> "1,234.56"
    public static String format(long cents) {
        long abs = Math.abs(cents);
        String s = String.format(Locale.getDefault(), "%,d.%02d", abs / 100, abs % 100);
        return cents < 0 ? "-" + s : s;
    }

    // "1,234.5" -> 123450. Throws NumberFormatException for invalid or negative input.
    public static long parseToCents(String input) {
        if (input == null) throw new NumberFormatException("empty");
        String clean = input.trim().replace(",", "");
        if (clean.isEmpty()) throw new NumberFormatException("empty");
        BigDecimal value = new BigDecimal(clean);
        if (value.signum() < 0) throw new NumberFormatException("negative");
        return value.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}