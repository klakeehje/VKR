package com.example.carauditor.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.carauditor.models.Car;
import java.util.List;

@Dao
public interface CarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Car car);

    @Update
    void update(Car car);

    @Delete
    void delete(Car car);

    @Query("SELECT * FROM cars ORDER BY inspectionDate DESC")
    List<Car> getAllCars();

    @Query("SELECT * FROM cars WHERE id = :id")
    Car getCarById(int id);
}
