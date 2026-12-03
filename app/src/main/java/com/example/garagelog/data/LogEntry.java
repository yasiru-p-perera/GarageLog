package com.example.garagelog.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.LocalDate;

@Entity(
        tableName = "log_entry",
        foreignKeys = @ForeignKey(
                entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId"), @Index("date")}
)
public class LogEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long vehicleId;

    @NonNull public String type = LogType.SERVICE;
    @NonNull public LocalDate date = LocalDate.now();
    public int mileage;                      // km at the time of the entry
    public long costCents;                   // money is stored as whole cents

    @Nullable public String title;
    @Nullable public String notes;
    @Nullable public String workshop;        // Service and Repair

    @Nullable public LocalDate nextDueDate;  // Service only
    public int nextDueMileage;               // Service only, 0 = not set

    public LogEntry() { }
}