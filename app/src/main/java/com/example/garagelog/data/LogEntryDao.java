package com.example.garagelog.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.time.LocalDate;
import java.util.List;

@Dao
public interface LogEntryDao {
    @Insert
    long insert(LogEntry entry);

    @Update
    void update(LogEntry entry);

    @Delete
    void delete(LogEntry entry);

    @Query("SELECT * FROM log_entry WHERE id = :id")
    LiveData<LogEntry> getById(long id);

    @Query("SELECT * FROM log_entry WHERE vehicleId = :vehicleId ORDER BY date DESC, id DESC")
    LiveData<List<LogEntry>> getByVehicle(long vehicleId);

    @Query("SELECT * FROM log_entry WHERE vehicleId = :vehicleId AND type = :type ORDER BY date DESC, id DESC")
    LiveData<List<LogEntry>> getByVehicleAndType(long vehicleId, String type);

    @Query("SELECT COALESCE(SUM(costCents), 0) FROM log_entry WHERE vehicleId = :vehicleId")
    LiveData<Long> totalCost(long vehicleId);

    @Query("SELECT COALESCE(SUM(costCents), 0) FROM log_entry WHERE vehicleId = :vehicleId AND type = :type")
    LiveData<Long> totalCostByType(long vehicleId, String type);

    @Query("SELECT * FROM log_entry WHERE vehicleId = :vehicleId AND nextDueDate IS NOT NULL "
            + "AND nextDueDate <= :until ORDER BY nextDueDate")
    LiveData<List<LogEntry>> dueBy(long vehicleId, LocalDate until);

    // Not LiveData: call from a background thread
    @Query("SELECT COALESCE(MAX(mileage), 0) FROM log_entry WHERE vehicleId = :vehicleId")
    int maxMileage(long vehicleId);

    @Query("SELECT * FROM log_entry WHERE vehicleId = :vehicleId AND type = 'SERVICE' "
            + "AND nextDueDate IS NOT NULL ORDER BY date DESC, id DESC LIMIT 1")
    LiveData<LogEntry> latestServiceDue(long vehicleId);

}