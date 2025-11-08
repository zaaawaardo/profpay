package com.example.profpay;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Stats_Activity extends AppCompatActivity {

    LinearLayout btnhome, btnStats, btnSettings;
    private sqlitehelper db;

    private float monthly;
    private int total_students;
    private int unpaid_students;
    private float percentage;

    private TextView txtTotalStudents, txtUnpaidStudents, txtMonthlyRevenue, txtPercent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        // 🔹 Initialize database helper
        db = new sqlitehelper(this);

        // 🔹 Initialize UI elements
        btnhome = findViewById(R.id.btnClasses);
        btnStats = findViewById(R.id.btnStats);
        btnSettings = findViewById(R.id.btnSettings);
        txtTotalStudents = findViewById(R.id.txt_total_students);
        txtUnpaidStudents = findViewById(R.id.txt_unpaid_students);
        txtMonthlyRevenue = findViewById(R.id.txt_monthly_revenue);
        txtPercent = findViewById(R.id.percent);

        // 🔹 Get data from database
        total_students = db.totalStudents();
        unpaid_students = db.getUnpaidStudentsCount();
        monthly = db.getMonthlyRevenue();

        // Avoid division by zero
        if (total_students > 0) {
            percentage = ((float)(total_students - unpaid_students) / total_students) * 100f;
        } else {
            percentage = 0;
        }

        // 🔹 Update UI with data
        txtTotalStudents.setText(String.valueOf(total_students));
        txtUnpaidStudents.setText(String.valueOf(unpaid_students));
        txtMonthlyRevenue.setText(String.format("%.2f DZD", monthly));
        txtPercent.setText(String.format("%.1f%%", percentage));

        // 🔹 Bottom navigation
        btnhome.setOnClickListener(v -> {
            Intent intent = new Intent(Stats_Activity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(Stats_Activity.this, SettingsActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
