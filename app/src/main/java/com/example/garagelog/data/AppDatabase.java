package com.example.garagelog.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Vehicle.class, LogEntry.class},
        version = 1,
        exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract VehicleDao vehicleDao();
    public abstract LogEntryDao logEntryDao();

    private static volatile AppDatabase INSTANCE;

    // All writes run here, never on the main thread
    public static final ExecutorService WRITE_EXECUTOR = Executors.newFixedThreadPool(2);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "garagelog.db")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}