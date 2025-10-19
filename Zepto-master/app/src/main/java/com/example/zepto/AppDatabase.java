package com.example.zepto;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Product.class, Order.class, Address.class, CartItem.class}, version = 3, exportSchema = false) // Incremented version
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProductDao productDao();
    public abstract OrderDao orderDao();
    public abstract AddressDao addressDao();
    public abstract CartDao cartDao();

    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "zepto_database")
                            .addCallback(sRoomDatabaseCallback) // Use the new, robust callback
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // --- THIS IS THE FINAL, ROBUST CALLBACK LOGIC ---
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        /**
         * Called when the database is opened. This is better than onCreate because it
         * can fix an empty database even after a migration.
         */
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            databaseWriteExecutor.execute(() -> {
                ProductDao dao = INSTANCE.productDao();

                // Check if the product table is empty.
                if (dao.getProductCount() == 0) {
                    // If it is empty, add the sample products.
                    Product p1 = new Product("Amul Butter", 52.00, "₹55", "100g", "Amul's classic salted butter.", R.drawable.amul_butter);
                    Product p2 = new Product("Amul Taaza Milk", 28.00, "₹30", "500ml", "Amul Taaza Homogenised Toned Milk.", R.drawable.amul_milk);
                    Product p3 = new Product("Brown Bread", 40.00, "₹45", "400g", "Whole wheat brown bread.", R.drawable.bread);
                    Product p4 = new Product("Fortune Oil", 125.00, "₹140", "1L", "Fortune Refined Soyabean Oil.", R.drawable.fortune);
                    Product p5 = new Product("Dry Fruits Mix", 250.00, "₹300", "200g", "A healthy mix of almonds, cashews, and raisins.", R.drawable.dryfruit);
                    Product p6 = new Product("Coriander", 10.00, "₹15", "100g", "Fresh coriander leaves.", R.drawable.corianderc);

                    dao.insert(p1);
                    dao.insert(p2);
                    dao.insert(p3);
                    dao.insert(p4);
                    dao.insert(p5);
                    dao.insert(p6);
                }
            });
        }
    };
}
