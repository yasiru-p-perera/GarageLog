package com.example.garagelog.ui;

import androidx.annotation.Nullable;

import com.example.garagelog.util.DocStatus;

import java.time.LocalDate;

public class DueItem {
    public final String title;
    public final String subtitle;
    public final DocStatus status;
    public final int statusLabelRes;
    @Nullable public final LocalDate date;

    public DueItem(String title, String subtitle, DocStatus status, int statusLabelRes, @Nullable LocalDate date) {
        this.title = title;
        this.subtitle = subtitle;
        this.status = status;
        this.statusLabelRes = statusLabelRes;
        this.date = date;
    }
}