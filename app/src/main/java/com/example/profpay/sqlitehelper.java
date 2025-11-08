package com.example.profpay; // ← change this to your actual package name

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class sqlitehelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "profpay.db";
    private static final int DATABASE_VERSION = 3;

    public sqlitehelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Students table
        db.execSQL("CREATE TABLE students (" +
                "id_s INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "f_name TEXT, " +
                "s_name TEXT, " +
                "phone INTEGER)");

        // Classes table
        db.execSQL("CREATE TABLE classes (" +
                "id_c INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "price REAL, " +
                "mounthly INTEGER, " +
                "classes_n INTEGER" +
                ");");


        // Payment table
        db.execSQL("CREATE TABLE payment (" +
                "id_p INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_s INTEGER, " +
                "id_c INTEGER, " +
                "classesTaken INTEGER, " +
                "lastpay TEXT, " +
                "FOREIGN KEY(id_s) REFERENCES students(id_s), " +
                "FOREIGN KEY(id_c) REFERENCES classes(id_c))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS payment");
        db.execSQL("DROP TABLE IF EXISTS classes");
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

// Insert a new student and link them to a class
    public void insertStudent(String f_name, String s_name, String phone, int classId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        //  Add the student to "students" table
        cv.put("f_name", f_name);
        cv.put("s_name", s_name);
        cv.put("phone", phone);

        long studentId = db.insert("students", null, cv);

        // If successful, insert relation into "payment" table
        if (studentId != -1) {
            ContentValues paymentValues = new ContentValues();
            paymentValues.put("id_s", studentId);
            paymentValues.put("id_c", classId);
            paymentValues.put("classesTaken", 0);
            paymentValues.putNull("lastpay"); // no payment yet

            db.insert("payment", null, paymentValues);
        }

        db.close();
    }


    // ─────────────────────────────────────────────────────────────
    //Insert class
    public boolean insertClass(String name, double price, int classes_n, boolean monthly) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("name", name);
        cv.put("price", price);
        cv.put("classes_n", classes_n);
        cv.put("mounthly", monthly ? 1 : 0);


        db.insert("classes", null, cv);
        db.close();
        return true;
    }


    // ─────────────────────────────────────────────────────────────
    // insert payment when click from pey btn
    public void insertPayment(int id_s, int id_c, int classesTaken, String lastpay) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if a payment record already exists for this student & class
        Cursor cursor = db.rawQuery(
                "SELECT id_p FROM payment WHERE id_s = ? AND id_c = ?",
                new String[]{String.valueOf(id_s), String.valueOf(id_c)}
        );

        ContentValues cv = new ContentValues();
        cv.put("classesTaken", 0); // reset attendance when payment is made
        cv.put("lastpay", lastpay);

        if (cursor.moveToFirst()) {
            // Update existing payment
            db.update(
                    "payment",
                    cv,
                    "id_s = ? AND id_c = ?",
                    new String[]{String.valueOf(id_s), String.valueOf(id_c)}
            );
        } else {
            // Create new one if not found
            cv.put("id_s", id_s);
            cv.put("id_c", id_c);
            db.insert("payment", null, cv);
        }

        cursor.close();
        db.close();
    }

    public List<students> getStudentsByClassId(int classId) {
        List<students> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Join 3 tables: students + payment + classes
        String query = "SELECT s.id_s, s.f_name, s.s_name, s.phone, " +
                "p.id_c, p.classesTaken, p.lastpay, " +
                "c.mounthly, c.classes_n " +
                "FROM students s " +
                "JOIN payment p ON s.id_s = p.id_s " +
                "JOIN classes c ON p.id_c = c.id_c " +
                "WHERE p.id_c = ? " +
                "ORDER BY s.f_name ASC, s.s_name ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(classId)});

        if (cursor.moveToFirst()) {
            do {
                int id_s = cursor.getInt(cursor.getColumnIndexOrThrow("id_s"));
                String f_name = cursor.getString(cursor.getColumnIndexOrThrow("f_name"));
                String s_name = cursor.getString(cursor.getColumnIndexOrThrow("s_name"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                int id_c = cursor.getInt(cursor.getColumnIndexOrThrow("id_c"));
                int classesTaken = cursor.getInt(cursor.getColumnIndexOrThrow("classesTaken"));
                String lastPay = cursor.getString(cursor.getColumnIndexOrThrow("lastpay"));
                int monthlyInt = cursor.getInt(cursor.getColumnIndexOrThrow("mounthly"));
                int totalClasses = cursor.getInt(cursor.getColumnIndexOrThrow("classes_n"));

                boolean isMonthly = (monthlyInt == 1);
                boolean isPaid = false;

                // Check payment logic
                if (isMonthly) {
                    // --- MONTHLY PAYMENT CHECK ---
                    if (lastPay != null && !lastPay.isEmpty()) {
                        try {
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                            java.util.Date lastPayDate = sdf.parse(lastPay);
                            long diff = System.currentTimeMillis() - lastPayDate.getTime();
                            long days = diff / (1000L * 60 * 60 * 24);
                            isPaid = days <= 30; // Paid if within last 30 days
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    // --- ATTENDANCE PAYMENT CHECK ---
                    // if student took equal or more classes than allowed, he must pay again
                    isPaid = classesTaken < totalClasses;
                }

                // Add to list
                students s = new students(id_s, id_c, f_name, s_name, phone, isPaid, lastPay, classesTaken);
                list.add(s);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }
    public List<classes> getAllClasses() {
        List<classes> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM classes ORDER BY name ASC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_c"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                boolean monthly = cursor.getInt(cursor.getColumnIndexOrThrow("mounthly")) == 1;
                int classes_n = cursor.getInt(cursor.getColumnIndexOrThrow("classes_n"));


                classes c = new classes(id, name, price, monthly, classes_n);
                list.add(c);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }
    public void markAttendance(int id_s, int id_c) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT classesTaken FROM payment WHERE id_s = ? AND id_c = ?",
                new String[]{String.valueOf(id_s), String.valueOf(id_c)}
        );

        if (cursor.moveToFirst()) {
            int currentTaken = cursor.getInt(cursor.getColumnIndexOrThrow("classesTaken"));
            cursor.close();

            ContentValues cv = new ContentValues();
            cv.put("classesTaken", currentTaken + 1);

            db.update(
                    "payment",
                    cv,
                    "id_s = ? AND id_c = ?",
                    new String[]{String.valueOf(id_s), String.valueOf(id_c)}
            );
        } else {
            cursor.close();
        }

        db.close();
    }
    public int totalStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM students", null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }
    public float getMonthlyRevenue() {
        float totalRevenue = 0f;
        SQLiteDatabase db = this.getReadableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -30);
        String thirtyDaysAgo = sdf.format(cal.getTime());
        String query = "SELECT c.price " +
                "FROM payment p " +
                "JOIN classes c ON p.id_c = c.id_c " +
                "WHERE p.lastpay IS NOT NULL AND p.lastpay >= ? AND p.lastpay <= ?";

        Cursor cursor = db.rawQuery(query, new String[]{thirtyDaysAgo, today});

        if (cursor.moveToFirst()) {
            do {
                float price = cursor.getFloat(cursor.getColumnIndexOrThrow("price"));
                totalRevenue += price;
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return totalRevenue;
    }

    public int getUnpaidStudentsCount() {
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();

        // نحضر كل الطلاب مع معلومات الدفع والحصص
        String query = "SELECT s.id_s, p.lastpay, p.classesTaken, c.mounthly, c.classes_n " +
                "FROM students s " +
                "JOIN payment p ON s.id_s = p.id_s " +
                "JOIN classes c ON p.id_c = c.id_c";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            do {
                String lastPay = cursor.getString(cursor.getColumnIndexOrThrow("lastpay"));
                int isMonthly = cursor.getInt(cursor.getColumnIndexOrThrow("mounthly"));
                int classesTaken = cursor.getInt(cursor.getColumnIndexOrThrow("classesTaken"));
                int totalClasses = cursor.getInt(cursor.getColumnIndexOrThrow("classes_n"));

                boolean isPaid = false;

                if (isMonthly == 1) {
                    if (lastPay != null && !lastPay.isEmpty()) {
                        try {
                            Date lastPayDate = sdf.parse(lastPay);
                            long diff = System.currentTimeMillis() - lastPayDate.getTime();
                            long days = diff / (1000L * 60 * 60 * 24);
                            isPaid = days <= 30;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    isPaid = classesTaken < totalClasses;
                }

                if (!isPaid) count++;

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return count;
    }






}
