package com.example.garagelog.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.garagelog.data.GarageRepository;
import com.example.garagelog.data.Vehicle;

import java.util.List;

public class VehicleViewModel extends AndroidViewModel {

    private final GarageRepository repo;
    private final LiveData<List<Vehicle>> vehicles;

    public VehicleViewModel(@NonNull Application app) {
        super(app);
        repo = new GarageRepository(app);
        vehicles = repo.getVehicles();
    }

    public LiveData<List<Vehicle>> getVehicles() { return vehicles; }

    public LiveData<Vehicle> getVehicle(long id) { return repo.getVehicle(id); }

    public void insert(Vehicle v) { repo.insertVehicle(v, null); }

    public void update(Vehicle v) { repo.updateVehicle(v); }

    public void delete(Vehicle v) { repo.deleteVehicle(v); }
}