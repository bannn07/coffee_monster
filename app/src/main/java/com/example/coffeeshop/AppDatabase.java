package com.example.coffeeshop;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.coffeeshop.CartDao;
import com.example.coffeeshop.ProductDao;
import com.example.coffeeshop.UserDao;
import com.example.coffeeshop.CartItem;
import com.example.coffeeshop.Product;
import com.example.coffeeshop.User;
import com.example.coffeeshop.Voucher;
import com.example.coffeeshop.VoucherDao;
import com.example.coffeeshop.Order;
import com.example.coffeeshop.OrderDao;

@Database(
        entities = {Product.class, CartItem.class, User.class, Voucher.class, Order.class},
        version = 14,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProductDao productDao();
    public abstract CartDao cartDao();
    public abstract UserDao userDao();
    public abstract VoucherDao voucherDao();
    public abstract OrderDao orderDao();

    private static AppDatabase instance;

    public static final Migration MIGRATION_10_11 = new Migration(10, 11) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE orders ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_11_12 = new Migration(11, 12) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE vouchers ADD COLUMN minOrders INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_12_13 = new Migration(12, 13) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE orders ADD COLUMN discountedTotal INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE orders ADD COLUMN voucherCode TEXT");
        }
    };

    public static final Migration MIGRATION_13_14 = new Migration(13, 14) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE vouchers ADD COLUMN userLimit INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE vouchers ADD COLUMN usedCount INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "coffee_db")
                .addMigrations(MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14)
                .allowMainThreadQueries()
                .build();
        }
        return instance;
    }
}
