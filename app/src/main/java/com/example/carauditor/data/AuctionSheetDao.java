package com.example.carauditor.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.carauditor.models.AuctionSheet;

@Dao
public interface AuctionSheetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AuctionSheet auctionSheet);

    @Update
    void update(AuctionSheet auctionSheet);

    @Query("SELECT * FROM auction_sheets WHERE carId = :carId")
    AuctionSheet getAuctionSheetByCarId(int carId);
}
