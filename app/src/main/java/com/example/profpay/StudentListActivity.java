package com.example.profpay;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class StudentListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView classTitle;
    private sqlitehelper db;
    private FloatingActionButton fabAddStudent;
    private int classId;
    private String className;
    private int class_number;
    private StudentAdapter studentAdapter; // ← keep reference for filtering
    private LinearLayout emptyStateStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        classTitle = findViewById(R.id.classTitle);
        recyclerView = findViewById(R.id.recyclerViewStudents);
        fabAddStudent = findViewById(R.id.fabAddStudent);
        emptyStateStudents = findViewById(R.id.emptyStateStudents);
        EditText searchStudent = findViewById(R.id.searchStudent);
        Button btnUnpaid = findViewById(R.id.btnUnpaid);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = new sqlitehelper(this);

        // Get class info from intent
        classId = getIntent().getIntExtra("class_id", -1);
        class_number = getIntent().getIntExtra("class_number", -1);
        className = getIntent().getStringExtra("class_name");
        if (className == null) className = "Unknown Class";
        if (classId == -1) {
            classTitle.setText("Invalid Class");
            return;
        }
        classTitle.setText("Students in: " + className);

        // Load students initially
        loadStudents();

        // 🔍 Search listener
        searchStudent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (studentAdapter != null) {
                    studentAdapter.getFilter().filter(s);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });


        btnUnpaid.setOnClickListener(v -> {
            if (studentAdapter == null) return;
            boolean showingUnpaid = "Unpaid".equals(btnUnpaid.getText().toString());
            if (showingUnpaid) {
                studentAdapter.showOnlyUnpaid(true);
                btnUnpaid.setText("All");
                btnUnpaid.setBackgroundTintList(ColorStateList.valueOf(0xFF4CAF50)); // green
            } else {
                studentAdapter.showOnlyUnpaid(false);
                btnUnpaid.setText("Unpaid");
                btnUnpaid.setBackgroundTintList(ColorStateList.valueOf(0xFFF44336)); // red
            }
        });

        //Open Add Student Activity
        fabAddStudent.setOnClickListener(v -> {
            Intent intent = new Intent(StudentListActivity.this, add_studentActivity.class);
            intent.putExtra("class_id", classId);
            startActivity(intent);
        });
    }

    // Refresh list when coming back from AddStudentActivity
    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    // Helper method to load students
    private void loadStudents() {
        List<students> studentList = db.getStudentsByClassId(classId);
        studentAdapter = new StudentAdapter(this, studentList, class_number);
        recyclerView.setAdapter(studentAdapter);
        updateEmptyState(studentList);
    }

    private void updateEmptyState(List<students> studentList) {
        if (studentList == null || studentList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateStudents.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateStudents.setVisibility(View.GONE);
        }
    }
}

