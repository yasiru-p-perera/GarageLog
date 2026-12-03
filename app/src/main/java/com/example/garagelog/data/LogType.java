package com.example.garagelog.data;

public final class LogType {
    public static final String SERVICE = "SERVICE";
    public static final String REPAIR = "REPAIR";
    public static final String FUEL = "FUEL";
    public static final String INSURANCE = "INSURANCE";
    public static final String PARTS = "PARTS";
    public static final String OTHER = "OTHER";

    public static final String[] ALL = {SERVICE, REPAIR, FUEL, INSURANCE, PARTS, OTHER};

    private LogType() { }
}