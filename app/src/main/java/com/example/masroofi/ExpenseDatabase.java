package com.example.masroofi;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Category.class, Expense.class}, version = 1, exportSchema = false)
public abstract class ExpenseDatabase extends RoomDatabase {

    public abstract CategoryDao categoryDao();
    public abstract ExpenseDao expenseDao();

    private static volatile ExpenseDatabase INSTANCE;

    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public static ExpenseDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ExpenseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            ExpenseDatabase.class,
                            "expenses.db"
                    )
                    .addCallback(sRoomDatabaseCallback)
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                CategoryDao categoryDao = INSTANCE.categoryDao();
                ExpenseDao expenseDao = INSTANCE.expenseDao();

                long cat1Id = categoryDao.insert(new Category("مواصلات", 100.0));
                expenseDao.insert(new Expense((int) cat1Id, "تاكسي", 30.0, System.currentTimeMillis()));
                expenseDao.insert(new Expense((int) cat1Id, "بنزين", 40.0, System.currentTimeMillis()));
                expenseDao.insert(new Expense((int) cat1Id, "صيانة السيارة", 50.0, System.currentTimeMillis()));

                long cat2Id = categoryDao.insert(new Category("طعام", 200.0));
                expenseDao.insert(new Expense((int) cat2Id, "سوبرماركت", 40.0, System.currentTimeMillis()));
                expenseDao.insert(new Expense((int) cat2Id, "مطعم", 50.0, System.currentTimeMillis()));
                expenseDao.insert(new Expense((int) cat2Id, "خضار وفواكه", 30.0, System.currentTimeMillis()));
            });
        }
    };
}
