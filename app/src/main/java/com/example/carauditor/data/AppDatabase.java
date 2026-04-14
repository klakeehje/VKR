package com.example.carauditor.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.carauditor.models.AuctionSheet;
import com.example.carauditor.models.Car;

@Database(entities = {Car.class, AuctionSheet.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract CarDao carDao();
    public abstract AuctionSheetDao auctionSheetDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "car_auditor_db")
                            .allowMainThreadQueries() // Для дипломной работы упростим, но в реале нужны потоки
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
