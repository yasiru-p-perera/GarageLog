package com.example.garagelog.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface VehicleDao {
    @Insert
    long insert(Vehicle vehicle);

    @Update
    void update(Vehicle vehicle);

    @Delete
    void delete(Vehicle vehicle);

    @Query("SELECT * FROM vehicle ORDER BY nickname COLLATE NOCASE")
    LiveData<List<Vehicle>> getAll();

    @Query("SELECT * FROM vehicle WHERE id = :id")
    LiveData<Vehicle> getById(long id);
}