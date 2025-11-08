package com.example.profpay;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton addClassBtn;
    private sqlitehelper db;
    private List<classes> classList;
    private ClassAdapter adapter;
    private LinearLayout  btnStats, btnSettings;
    private LinearLayout emptyStateClasses;


    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        recyclerView = findViewById(R.id.classesRecycler);
        addClassBtn = findViewById(R.id.addClassBtn);
        btnStats = findViewById(R.id.btnStats);
        btnSettings = findViewById(R.id.btnSettings);
        emptyStateClasses = findViewById(R.id.emptyStateClasses);
        db = new sqlitehelper(this);
        classList = db.getAllClasses();

        adapter = new ClassAdapter(this,classList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Show/hide empty state
        updateEmptyState();

        addClassBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, add_classActivity.class);
            startActivity(intent);
        });
        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Stats_Activity.class);
            startActivity(intent);
        });
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list when coming back from add_classActivity
        classList.clear();
        classList.addAll(db.getAllClasses());
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (classList == null || classList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateClasses.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateClasses.setVisibility(View.GONE);
        }
    }
}
