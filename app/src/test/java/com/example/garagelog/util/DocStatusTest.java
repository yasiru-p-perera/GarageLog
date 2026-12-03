package com.example.garagelog.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.LocalDate;

public class DocStatusTest {
    private final LocalDate today = LocalDate.of(2026, 12, 1);

    @Test public void nullIsNotSet() { assertEquals(DocStatus.NOT_SET, DocStatus.of(null, today)); }
    @Test public void yesterdayIsExpired() { assertEquals(DocStatus.EXPIRED, DocStatus.of(today.minusDays(1), today)); }
    @Test public void todayIsExpiring() { assertEquals(DocStatus.EXPIRING, DocStatus.of(today, today)); }
    @Test public void day30IsExpiring() { assertEquals(DocStatus.EXPIRING, DocStatus.of(today.plusDays(30), today)); }
    @Test public void day31IsValid() { assertEquals(DocStatus.VALID, DocStatus.of(today.plusDays(31), today)); }
}