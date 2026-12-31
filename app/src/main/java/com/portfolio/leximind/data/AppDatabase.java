package com.portfolio.leximind.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.portfolio.leximind.data.dao.WordDao;
import com.portfolio.leximind.data.entity.ReviewRecord;
import com.portfolio.leximind.data.entity.User;
import com.portfolio.leximind.data.entity.Word;

@Database(entities = {Word.class, User.class, ReviewRecord.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract WordDao wordDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "leximind_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
