package com.example.foodordaring.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.foodordaring.models.CartItem;
import com.example.foodordaring.models.Food;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "food_delivery.db";
    private static final int DATABASE_VERSION = 7; // Updated version for all foods in all restaurants

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";

    // Foods Table
    private static final String TABLE_FOODS = "foods";
    private static final String COL_FOOD_ID = "id";
    private static final String COL_FOOD_NAME = "name";
    private static final String COL_CATEGORY = "category";
    private static final String COL_PRICE = "price";
    private static final String COL_RESTAURANT_ID = "restaurant_id";

    // Cart Table
    private static final String TABLE_CART = "cart";
    private static final String COL_CART_ID = "id";
    private static final String COL_CART_FOOD_ID = "food_id";
    private static final String COL_QUANTITY = "quantity";

    // Orders Table
    private static final String TABLE_ORDERS = "orders";
    private static final String COL_ORDER_ID = "id";
    private static final String COL_TOTAL = "total";
    private static final String COL_ADDRESS = "address";
    private static final String COL_PAYMENT = "payment_method";
    private static final String COL_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_FOODS + " (" +
                COL_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FOOD_NAME + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_PRICE + " REAL, " +
                COL_RESTAURANT_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_CART + " (" +
                COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CART_FOOD_ID + " INTEGER, " +
                COL_QUANTITY + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TOTAL + " REAL, " +
                COL_ADDRESS + " TEXT, " +
                COL_PAYMENT + " TEXT, " +
                COL_DATE + " TEXT)");

        // Sample Food Data
        insertSampleFoods(db);
    }

    private void insertSampleFoods(SQLiteDatabase db) {
        // Adding all foods to each of the 3 restaurants
        for (int resId = 1; resId <= 3; resId++) {
            insertFood(db, "Chicken Burger", "Fast Food", 150, resId);
            insertFood(db, "Beef Burger 1", "Fast Food", 180, resId);
            insertFood(db, "Cheese Burger 2", "Fast Food", 200, resId);
            insertFood(db, "Mini Burger 3", "Fast Food", 110, resId);
            insertFood(db, "Crispy Pakora", "Snacks", 60, resId);

            insertFood(db, "Chicken Pizza", "Main", 450, resId);
            insertFood(db, "Vegetable Pizza 1", "Main", 380, resId);
            insertFood(db, "Beef Pizza 2", "Main", 550, resId);
            insertFood(db, "Cheese Pizza 3", "Main", 400, resId);
            insertFood(db, "Masala Noodles", "Main", 120, resId);

            insertFood(db, "Chicken Biryani", "Main", 220, resId);
            insertFood(db, "Beef Biryani 1", "Main", 250, resId);
            insertFood(db, "Mutton Biryani 2", "Main", 300, resId);
            
            insertFood(db, "Special Semai", "Dessert", 80, resId);
            insertFood(db, "Milk Semai 1", "Dessert", 90, resId);
            insertFood(db, "Sweet Semai 2", "Dessert", 100, resId);
            insertFood(db, "Laccha Semai 3", "Dessert", 110, resId);
            insertFood(db, "Delicious Payesh", "Dessert", 120, resId);
        }
    }

    private void insertFood(SQLiteDatabase db, String name, String category,
                            double price, int restaurantId) {
        ContentValues values = new ContentValues();
        values.put(COL_FOOD_NAME, name);
        values.put(COL_CATEGORY, category);
        values.put(COL_PRICE, price);
        values.put(COL_RESTAURANT_ID, restaurantId);
        db.insert(TABLE_FOODS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        onCreate(db);
    }

    // ================= USER =================
    public boolean registerUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE email=? AND password=?",
                new String[]{email, password});
        boolean success = cursor.getCount() > 0;
        cursor.close();
        return success;
    }

    // ================= FOOD =================
    public List<Food> getFoodsByRestaurant(int restaurantId) {
        List<Food> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_FOODS +
                        " WHERE restaurant_id=?",
                new String[]{String.valueOf(restaurantId)});

        if (cursor.moveToFirst()) {
            do {
                list.add(new Food(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ================= CART =================
    public void addToCart(int foodId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_CART +
                        " WHERE " + COL_CART_FOOD_ID + "=?",
                new String[]{String.valueOf(foodId)});

        if (cursor.moveToFirst()) {
            int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUANTITY)) + 1;
            ContentValues values = new ContentValues();
            values.put(COL_QUANTITY, quantity);
            db.update(TABLE_CART, values, COL_CART_FOOD_ID + "=?",
                    new String[]{String.valueOf(foodId)});
        } else {
            ContentValues values = new ContentValues();
            values.put(COL_CART_FOOD_ID, foodId);
            values.put(COL_QUANTITY, 1);
            db.insert(TABLE_CART, null, values);
        }
        cursor.close();
    }

    public List<CartItem> getCartItems() {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + TABLE_CART + "." + COL_CART_ID + ", " +
                        TABLE_FOODS + "." + COL_FOOD_NAME + ", " +
                        TABLE_FOODS + "." + COL_PRICE + ", " +
                        TABLE_CART + "." + COL_QUANTITY + " " +
                        "FROM " + TABLE_CART + " JOIN " + TABLE_FOODS +
                        " ON " + TABLE_CART + "." + COL_CART_FOOD_ID + " = " + TABLE_FOODS + "." + COL_FOOD_ID,
                null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new CartItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getInt(3)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public double getCartTotal() {
        double total = 0;
        for (CartItem item : getCartItems()) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public void clearCart() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART, null, null);
    }

    // ================= ORDER =================
    public boolean insertOrder(double total, String address, String payment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TOTAL, total);
        values.put(COL_ADDRESS, address);
        values.put(COL_PAYMENT, payment);
        values.put(COL_DATE, String.valueOf(System.currentTimeMillis()));
        long result = db.insert(TABLE_ORDERS, null, values);
        return result != -1;
    }

    public Cursor getOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_ORDERS +
                        " ORDER BY id DESC", null);
    }
}
