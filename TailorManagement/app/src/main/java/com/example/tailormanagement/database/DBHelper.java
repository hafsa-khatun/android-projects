package com.example.tailormanagement.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import com.example.tailormanagement.models.Employee;
import com.example.tailormanagement.models.Customer;
import com.example.tailormanagement.models.Order;
import com.example.tailormanagement.models.Payment;
import com.example.tailormanagement.models.Measurement;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TailorDB";
    private static final int DATABASE_VERSION = 2;

    // Tables
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CUSTOMERS = "customers";
    public static final String TABLE_EMPLOYEES = "employees";
    public static final String TABLE_MEASUREMENTS = "measurements";
    public static final String TABLE_ORDERS = "orders";
    public static final String TABLE_PAYMENTS = "payments";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, password TEXT)");
        db.execSQL("INSERT INTO " + TABLE_USERS + " (email, password) VALUES ('admin@gmail.com','123456')");

        db.execSQL("CREATE TABLE " + TABLE_CUSTOMERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, phone TEXT, address TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_EMPLOYEES + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, role TEXT, salary REAL)");
        db.execSQL("CREATE TABLE " + TABLE_MEASUREMENTS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER, chest REAL, length REAL, sleeve REAL, waist REAL)");
        
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER, order_date TEXT, delivery_date TEXT, status TEXT)");
        
        db.execSQL("CREATE TABLE " + TABLE_PAYMENTS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, total REAL, paid REAL, due REAL, status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEASUREMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        onCreate(db);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Customer Methods
    public long insertCustomer(String name, String phone, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("phone", phone); v.put("address", address);
        return db.insert(TABLE_CUSTOMERS, null, v);
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_CUSTOMERS, null);
        if (c.moveToFirst()) {
            do { list.add(new Customer(c.getInt(0), c.getString(1), c.getString(2), c.getString(3))); } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public Customer getCustomerById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_CUSTOMERS + " WHERE id = ?", new String[]{String.valueOf(id)});
        Customer cust = null;
        if (c.moveToFirst()) {
            cust = new Customer(c.getInt(0), c.getString(1), c.getString(2), c.getString(3));
        }
        c.close();
        return cust;
    }

    // Employee Methods
    public long insertEmployee(String name, String role, double salary) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("role", role);
        v.put("salary", salary);
        return db.insert(TABLE_EMPLOYEES, null, v);
    }

    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EMPLOYEES, null);
        if (c.moveToFirst()) {
            do {
                list.add(new Employee(c.getInt(0), c.getString(1), c.getString(2), c.getDouble(3)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void deleteEmployee(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EMPLOYEES, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Order Methods
    public long insertOrder(int customerId, String orderDate, String deliveryDate, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("customer_id", customerId);
        v.put("order_date", orderDate);
        v.put("delivery_date", deliveryDate);
        v.put("status", status);
        return db.insert(TABLE_ORDERS, null, v);
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String query = "SELECT orders.*, customers.name FROM orders INNER JOIN customers ON orders.customer_id = customers.id ORDER BY orders.id DESC";
        Cursor c = this.getReadableDatabase().rawQuery(query, null);
        if (c.moveToFirst()) {
            do {
                list.add(new Order(
                    c.getInt(0),
                    c.getInt(1),
                    c.getString(5),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4)
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // Payment Methods
    public long insertPayment(int orderId, double total, double paid, double due, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("order_id", orderId);
        v.put("total", total);
        v.put("paid", paid);
        v.put("due", due);
        v.put("status", status);
        return db.insert(TABLE_PAYMENTS, null, v);
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_PAYMENTS + " ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Payment(
                    c.getInt(0),
                    c.getInt(1),
                    c.getDouble(2),
                    c.getDouble(3),
                    c.getDouble(4),
                    c.getString(5)
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // Measurement Methods
    public long saveOrUpdateMeasurement(int customerId, double chest, double length, double sleeve, double waist) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("customer_id", customerId);
        v.put("chest", chest);
        v.put("length", length);
        v.put("sleeve", sleeve);
        v.put("waist", waist);

        Measurement existing = getMeasurementByCustomerId(customerId);
        if (existing == null) {
            return db.insert(TABLE_MEASUREMENTS, null, v);
        } else {
            return db.update(TABLE_MEASUREMENTS, v, "customer_id=?", new String[]{String.valueOf(customerId)});
        }
    }

    public Measurement getMeasurementByCustomerId(int customerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_MEASUREMENTS + " WHERE customer_id = ?", new String[]{String.valueOf(customerId)});
        Measurement m = null;
        if (c.moveToFirst()) {
            m = new Measurement(c.getInt(0), c.getInt(1), c.getDouble(2), c.getDouble(3), c.getDouble(4), c.getDouble(5));
        }
        c.close();
        return m;
    }
}
