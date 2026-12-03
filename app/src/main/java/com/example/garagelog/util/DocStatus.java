package com.example.garagelog.util;

import androidx.annotation.Nullable;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum DocStatus {
    NOT_SET, VALID, EXPIRING, EXPIRED;

    public static final int EXPIRING_DAYS = 30;

    // Expired = before today. Expiring = today up to 30 days ahead. Valid = later than that.
    public static DocStatus of(@Nullable LocalDate expiry, LocalDate today) {
        if (expiry == null) return NOT_SET;
        if (expiry.isBefore(today)) return EXPIRED;
        long days = ChronoUnit.DAYS.between(today, expiry);
        return days <= EXPIRING_DAYS ? EXPIRING : VALID;
    }
}