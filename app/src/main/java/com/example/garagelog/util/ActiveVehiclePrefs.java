package com.example.garagelog.util;

import android.content.Context;
import android.content.SharedPreferences;

public class ActiveVehiclePrefs {
    private static final String FILE = "garagelog_prefs";
    private static final String KEY = "active_vehicle_id";

    private final SharedPreferences prefs;

    public ActiveVehiclePrefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public long get() { return prefs.getLong(KEY, -1); }

    public void set(long id) { prefs.edit().putLong(KEY, id).apply(); }
}