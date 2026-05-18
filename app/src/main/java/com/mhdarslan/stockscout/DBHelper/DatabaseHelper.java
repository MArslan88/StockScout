package com.mhdarslan.stockscout.DBHelper;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.mhdarslan.stockscout.DAO.DaoHelper;
import com.mhdarslan.stockscout.Models.PickModel;
import com.mhdarslan.stockscout.Models.Products;
@Database(entities = {Products.class, PickModel.class}, exportSchema = false, version = 1)
@TypeConverters({Converters.class})
public abstract class DatabaseHelper extends RoomDatabase {

    public abstract DaoHelper daoHelper();

    private static final String DB_NAME = "stockscoutdb";

    // volatile ensures visibility across threads
    private static volatile DatabaseHelper INSTANCE;

    public static DatabaseHelper getDb(Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseHelper.class) {
                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(), // IMPORTANT
                                    DatabaseHelper.class,
                                    DB_NAME
                            )
                            .fallbackToDestructiveMigration()
                            .build(); // avoid allowMainThreadQueries in production

                }
            }
        }
        return INSTANCE;
    }
}
