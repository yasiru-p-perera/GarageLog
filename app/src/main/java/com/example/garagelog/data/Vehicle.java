package com.example.garagelog.data;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.LocalDate;

@Entity(tableName = "vehicle")
public class Vehicle {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String nickname;
    public String type;          // Car, Motorbike, Three-wheeler, Van, Other
    public String make;
    public String model;
    public int year;
    public int currentMileage;   // km

    @Nullable public LocalDate insuranceExpiry;
    @Nullable public LocalDate licenceExpiry;

    public Vehicle() { }
}