package com.example.profpay;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

public class SettingsActivity extends AppCompatActivity {

    LinearLayout btnClasses, btnStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize navigation buttons
        btnClasses = findViewById(R.id.btnClasses);
        btnStats = findViewById(R.id.btnStats);

        // Navigation listeners
        btnClasses.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, Stats_Activity.class);
            startActivity(intent);
            finish();
        });
    }
}

