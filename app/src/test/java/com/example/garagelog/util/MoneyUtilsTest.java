package com.example.garagelog.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MoneyUtilsTest {
    @Test public void parsesWholeAndDecimal() {
        assertEquals(150000L, MoneyUtils.parseToCents("1500"));
        assertEquals(123450L, MoneyUtils.parseToCents("1,234.5"));
        assertEquals(5L, MoneyUtils.parseToCents("0.05"));
    }

    @Test(expected = NumberFormatException.class)
    public void rejectsNegative() { MoneyUtils.parseToCents("-5"); }

    @Test(expected = NumberFormatException.class)
    public void rejectsText() { MoneyUtils.parseToCents("abc"); }

    @Test(expected = NumberFormatException.class)
    public void rejectsEmpty() { MoneyUtils.parseToCents("  "); }
}