package com.example.sedeco.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.sedeco.model.Category;
import com.example.sedeco.model.Order;
import com.example.sedeco.model.Product;
import com.example.sedeco.model.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main Room database class for the application.
 */
@Database(entities = {Product.class, Category.class, Order.class, User.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProductDao productDao();
    public abstract CategoryDao categoryDao();
    public abstract OrderDao orderDao();
    public abstract UserDao userDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "sedeco_database")
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries()
                            .build();
                    seedUsersIfMissing(INSTANCE);
                    seedCategoriesIfMissing(INSTANCE);
                }
            }
        }
        return INSTANCE;
    }


    /** Makes sure default categories exist (runs every app start). */
    private static void seedCategoriesIfMissing(AppDatabase db) {
        try {
            CategoryDao catDao = db.categoryDao();
            if (catDao.countCategories() == 0) {
                catDao.insert(new Category("Electrical"));
                catDao.insert(new Category("Cables"));
                catDao.insert(new Category("Tools"));
                catDao.insert(new Category("Safety"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /** Makes sure the default accounts exist (runs every app start, synchronously). */
    private static void seedUsersIfMissing(AppDatabase db) {
        try {
            UserDao userDao = db.userDao();
            if (userDao.login("mohamed", "admin123") == null) {
                userDao.insert(new User("Mohamed Ashraf", "mohamed", "admin123", "admin"));
            }
            if (userDao.login("ahmed", "worker123") == null) {
                userDao.insert(new User("Ahmed Ali", "ahmed", "worker123", "worker"));
            }
            if (userDao.login("mhasan", "worker456") == null) {
                userDao.insert(new User("Mohamed Hassan", "mhasan", "worker456", "worker"));
            }
            if (userDao.login("omar", "worker789") == null) {
                userDao.insert(new User("Omar Khaled", "omar", "worker789", "worker"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                CategoryDao catDao = INSTANCE.categoryDao();
                catDao.insert(new Category("Electrical"));
                catDao.insert(new Category("Cables"));
                catDao.insert(new Category("Tools"));
                catDao.insert(new Category("Safety"));
            });
        }
    };
}