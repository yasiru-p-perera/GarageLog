
package com.example.garagelog.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.garagelog.data.GarageRepository;
import com.example.garagelog.data.LogEntry;
import com.example.garagelog.util.ActiveVehiclePrefs;

import java.util.List;

public class LogViewModel extends AndroidViewModel {

    private final GarageRepository repo;
    private final long vehicleId;

    private final MutableLiveData<String> typeFilter =
            new MutableLiveData<>(null);

    private final LiveData<List<LogEntry>> entries;
    private final LiveData<Long> total;

    public LogViewModel(@NonNull Application app) {
        super(app);

        repo = new GarageRepository(app);

        // Read the currently selected vehicle
        vehicleId = new ActiveVehiclePrefs(app).get();

        // Observe entries whenever the filter changes
        entries = Transformations.switchMap(
                typeFilter,
                type -> repo.getEntries(vehicleId, type)
        );

        // Observe total expenditure whenever the filter changes
        total = Transformations.switchMap(
                typeFilter,
                type -> repo.getTotal(vehicleId, type)
        );
    }

    public LiveData<List<LogEntry>> getEntries() {
        return entries;
    }

    public LiveData<Long> getTotal() {
        return total;
    }

    public void setTypeFilter(String type) {
        typeFilter.setValue(type);
    }

    public LiveData<String> getTypeFilter() {
        return typeFilter;
    }
}
