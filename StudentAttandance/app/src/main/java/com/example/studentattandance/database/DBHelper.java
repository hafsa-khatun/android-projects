package com.example.studentattandance.database;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "attendance_v3.db";
    private static final int DATABASE_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE classes(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, department TEXT)");
        db.execSQL("CREATE TABLE students(id INTEGER PRIMARY KEY AUTOINCREMENT, rollId TEXT, name TEXT, session TEXT, gender TEXT, address TEXT, classId INTEGER)");
        db.execSQL("CREATE TABLE attendance(id INTEGER PRIMARY KEY AUTOINCREMENT, studentId INTEGER, date TEXT, status TEXT)");
        db.execSQL("CREATE TABLE users(username TEXT PRIMARY KEY, password TEXT)");
        
        // Add a default user
        ContentValues cv = new ContentValues();
        cv.put("username", "admin");
        cv.put("password", "admin");
        db.insert("users", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS classes");
        db.execSQL("DROP TABLE IF EXISTS students");
        db.execSQL("DROP TABLE IF EXISTS attendance");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // --- Dashboard Stats ---
    public int getTotalClassesCount() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM classes", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getTotalStudentsCount() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM students", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getOverallAttendanceCount(String status, String date) {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM attendance WHERE status=? AND date=?", new String[]{status, date});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // --- User Operations ---
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username=? AND password=?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // --- Class Operations ---
    public void addClass(String name, String department) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("department", department);
        getWritableDatabase().insert("classes", null, cv);
    }

    public void updateClass(int id, String name, String department) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("department", department);
        getWritableDatabase().update("classes", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteClass(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("classes", "id=?", new String[]{String.valueOf(id)});
        // Also delete related students and attendance
        db.delete("students", "classId=?", new String[]{String.valueOf(id)});
    }

    public Cursor getClasses() {
        return getReadableDatabase().rawQuery("SELECT * FROM classes ORDER BY id DESC", null);
    }

    // --- Student Operations ---
    public void addStudent(String rollId, String name, String session, String gender, String address, int classId) {
        ContentValues cv = new ContentValues();
        cv.put("rollId", rollId);
        cv.put("name", name);
        cv.put("session", session);
        cv.put("gender", gender);
        cv.put("address", address);
        cv.put("classId", classId);
        getWritableDatabase().insert("students", null, cv);
    }

    public void updateStudent(int id, String rollId, String name, String session, String gender, String address) {
        ContentValues cv = new ContentValues();
        cv.put("rollId", rollId);
        cv.put("name", name);
        cv.put("session", session);
        cv.put("gender", gender);
        cv.put("address", address);
        getWritableDatabase().update("students", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteStudent(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("students", "id=?", new String[]{String.valueOf(id)});
        db.delete("attendance", "studentId=?", new String[]{String.valueOf(id)});
    }

    public Cursor getStudents(int classId) {
        return getReadableDatabase().rawQuery("SELECT * FROM students WHERE classId=? ORDER BY CAST(rollId AS INTEGER) ASC", new String[]{String.valueOf(classId)});
    }

    public Cursor getStudentsWithAttendance(int classId, String date) {
        String query = "SELECT s.*, a.status FROM students s " +
                "LEFT JOIN attendance a ON s.id = a.studentId AND a.date = ? " +
                "WHERE s.classId = ? ORDER BY CAST(s.rollId AS INTEGER) ASC";
        return getReadableDatabase().rawQuery(query, new String[]{date, String.valueOf(classId)});
    }

    // --- Attendance Operations ---
    public void markAttendance(int studentId, String date, String status) {
        getWritableDatabase().delete("attendance", "studentId=? AND date=?", new String[]{String.valueOf(studentId), date});
        ContentValues cv = new ContentValues();
        cv.put("studentId", studentId);
        cv.put("date", date);
        cv.put("status", status);
        getWritableDatabase().insert("attendance", null, cv);
    }

    public int getAttendanceCount(int classId, String status, String date) {
        String query = "SELECT COUNT(*) FROM attendance a " +
                "JOIN students s ON a.studentId = s.id " +
                "WHERE s.classId = ? AND a.status = ? AND a.date = ?";
        Cursor cursor = getReadableDatabase().rawQuery(query, new String[]{String.valueOf(classId), status, date});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // --- Monthly Report ---
    public Cursor getMonthlyReport(int classId, String monthYear) {
        // monthYear format: "yyyy-MM"
        String query = "SELECT s.rollId, s.name, " +
                "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) as presents, " +
                "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) as absents " +
                "FROM students s " +
                "LEFT JOIN attendance a ON s.id = a.studentId AND a.date LIKE ? " +
                "WHERE s.classId = ? " +
                "GROUP BY s.id ORDER BY CAST(s.rollId AS INTEGER) ASC";
        return getReadableDatabase().rawQuery(query, new String[]{monthYear + "%", String.valueOf(classId)});
    }
}
