package com.example.garagelog.data;

import android.app.Application;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

public class GarageRepository {

    private final AppDatabase db;
    private final VehicleDao vehicleDao;
    private final LogEntryDao logEntryDao;
    private final ExecutorService io = AppDatabase.WRITE_EXECUTOR;

    public GarageRepository(Application app) {
        db = AppDatabase.getInstance(app);
        vehicleDao = db.vehicleDao();
        logEntryDao = db.logEntryDao();
    }

    // ---- Vehicles ----
    public LiveData<List<Vehicle>> getVehicles() { return vehicleDao.getAll(); }

    public LiveData<Vehicle> getVehicle(long id) { return vehicleDao.getById(id); }

    // onInserted runs on a background thread with the new row id (may be null)
    public void insertVehicle(Vehicle v, @Nullable Consumer<Long> onInserted) {
        io.execute(() -> {
            long id = vehicleDao.insert(v);
            if (onInserted != null) onInserted.accept(id);
        });
    }

    public void updateVehicle(Vehicle v) { io.execute(() -> vehicleDao.update(v)); }

    public void deleteVehicle(Vehicle v) { io.execute(() -> vehicleDao.delete(v)); }

    // ---- Log entries (type == null means all types) ----
    public LiveData<List<LogEntry>> getEntries(long vehicleId, @Nullable String type) {
        return type == null
                ? logEntryDao.getByVehicle(vehicleId)
                : logEntryDao.getByVehicleAndType(vehicleId, type);
    }

    public LiveData<Long> getTotal(long vehicleId, @Nullable String type) {
        return type == null
                ? logEntryDao.totalCost(vehicleId)
                : logEntryDao.totalCostByType(vehicleId, type);
    }

    public LiveData<LogEntry> getEntry(long id) { return logEntryDao.getById(id); }

    public LiveData<List<LogEntry>> getDueBy(long vehicleId, LocalDate until) {
        return logEntryDao.dueBy(vehicleId, until);
    }

    public LiveData<LogEntry> getLatestServiceDue(long vehicleId) {
        return logEntryDao.latestServiceDue(vehicleId);
    }

    public void insertEntry(LogEntry e) { io.execute(() -> logEntryDao.insert(e)); }

    public void updateEntry(LogEntry e) { io.execute(() -> logEntryDao.update(e)); }

    public void deleteEntry(LogEntry e) { io.execute(() -> logEntryDao.delete(e)); }

    // Call from a background thread
    public int maxMileage(long vehicleId) { return logEntryDao.maxMileage(vehicleId); }

    public void deleteAllData() { io.execute(db::clearAllTables); }
}